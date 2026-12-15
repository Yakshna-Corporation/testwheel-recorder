package org.testwheel.recorder.cli;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import org.testwheel.recorder.engine.*;
import org.testwheel.recorder.exporter.*;
import org.testwheel.recorder.security.SensitiveDataMasker;

public final class RecordCommand {
	@FunctionalInterface
	interface RecordingRunner {
		void record(String url, boolean captureText, RecordingSession session, AtomicBoolean stop) throws IOException;
	}

	private final RecordingRunner runner;

	public RecordCommand() {
		this(new RecorderEngine()::record);
	}

	RecordCommand(RecordingRunner runner) {
		this.runner = runner;
	}

	public int execute(String[] args) throws IOException {
		Map<String, String> options = new HashMap<>();
		boolean captureText = false;
		boolean strictPrivacy = false;
		for (int i = 0; i < args.length; i++) {
			String key = args[i];
			if (key.equals("--strict-privacy")) {
				strictPrivacy = true;
				continue;
			}
			if (key.equals("--capture-text")) {
				captureText = true;
				continue;
			}
			if (!Set.of("--url", "--output", "--format", "--browser").contains(key) || i + 1 >= args.length
					|| args[i + 1].startsWith("--"))
				throw new IllegalArgumentException("Unknown option or missing value: " + key);
			if (options.putIfAbsent(key, args[++i]) != null)
				throw new IllegalArgumentException("Duplicate option: " + key);
		}
		if (captureText && strictPrivacy)
			throw new IllegalArgumentException("Conflicting privacy options");
		String url = options.get("--url");
		if (url == null)
			throw new IllegalArgumentException("--url is required");
		SensitiveDataMasker.validateUrl(url);
		String format = options.getOrDefault("--format", "both");
		if (!Set.of("java", "json", "both").contains(format))
			throw new IllegalArgumentException("Format must be java, json or both");
		if (!"chromium".equals(options.getOrDefault("--browser", "chromium")))
			throw new IllegalArgumentException("Only chromium is supported");
		Path directory = Path.of(options.getOrDefault("--output", "output"));
		org.testwheel.recorder.security.PrivateOutput.prepare(directory);
		Path java = directory.resolve("RecordedTest.java"), json = directory.resolve("recording.json");
		if ((!format.equals("json") && Files.exists(java)) || (!format.equals("java") && Files.exists(json)))
			throw new IllegalArgumentException("Output already exists; select a new directory");
		AtomicBoolean stop = new AtomicBoolean();
		RecordingSession session = new RecordingSession(captureText, strictPrivacy);
		Thread input = new Thread(() -> {
			try {
				if (new BufferedReader(new InputStreamReader(System.in)).readLine() != null)
					stop.set(true);
			} catch (IOException ignored) {
			}
		}, "recorder-stop");
		input.setDaemon(true);
		input.start();
		int status = 0;
		try {
			runner.record(url, captureText, session, stop);
		} catch (RuntimeException | IOException ex) {
			System.err.println(
					"Recording interrupted. Check browser installation and target availability. Saving partial steps if available.");
			status = 1;
		}
		if (session.full()) {
			status = 1;
			System.err.println("Recording reached a safety limit; exporting partial steps.");
		}
		var actions = session.snapshot();
		if (actions.isEmpty())
			return 1;
		if (!format.equals("json"))
			new JavaCodeExporter().write(java, actions);
		if (!format.equals("java"))
			new JsonExporter().write(json, actions);
		System.out.printf("%s: %d steps exported to %s%n", status == 0 ? "Completed" : "Partial recording",
				actions.size(), directory.toAbsolutePath());
		System.out.println("Explore TestWheel: https://testwheel.com");
		return status;
	}
}
