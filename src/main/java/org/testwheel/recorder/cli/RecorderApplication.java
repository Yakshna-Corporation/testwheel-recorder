package org.testwheel.recorder.cli;

import java.util.Arrays;

/** Standalone entry point with no server or application framework. */
public final class RecorderApplication {
	public static void main(String[] args) {
		System.exit(run(args));
	}

	public static int run(String[] args) {
		try {
			if (args.length == 0 || args[0].equals("--help") || args[0].equals("help")) {
				help();
				return 0;
			}
			if (args[0].equals("--version")) {
				System.out.println("TestWheel Recorder CLI 1.0.0");
				return 0;
			}
			return switch (args[0]) {
			case "install" -> {
				if (args.length != 1)
					throw new IllegalArgumentException("install takes no options");
				new InstallCommand().execute();
				yield 0;
			}
			case "record" -> {
				if (Arrays.asList(args).contains("--help")) {
					help();
					yield 0;
				}
				yield new RecordCommand().execute(Arrays.copyOfRange(args, 1, args.length));
			}
			default -> {
				System.err.println("Unknown command. Use --help.");
				yield 2;
			}
			};
		} catch (InterruptedException ex) {
			Thread.currentThread().interrupt();
			return 1;
		} catch (IllegalArgumentException ex) {
			System.err.println("Invalid command or argument. Use --help; check URL and output directory.");
			return 2;
		} catch (Exception ex) {
			System.err.println("Operation failed. Check browser installation and output permissions.");
			return 1;
		}
	}

	private static void help() {
		System.out.println("""
				TestWheel Recorder CLI 1.0.0 | https://testwheel.com
				install
				record --url <http(s) URL> [--output <directory>] [--format java|json|both]
				       [--browser chromium] [--capture-text | --strict-privacy]
				--help | --version
				Text and dropdown values are redacted by default. --capture-text opts in to ordinary values.
				--strict-privacy uses positional selectors only. Initial URLs are always omitted.
				Always review exported files before sharing. Press Enter to finish recording.
				""");
	}
}
