package org.testwheel.recorder.cli;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class RecordCommandTest {
	@TempDir
	Path temp;

	@BeforeEach
	void canonicalTemp() throws Exception {
		temp = temp.toRealPath();
	}

	@Test
	void invalidOptions() {
		var c = new RecordCommand();
		for (String[] a : List.of(new String[] {}, new String[] { "--unknown" }, new String[] { "--url" },
				new String[] { "--url", "--format" },
				new String[] { "--url", "https://example.com", "--url", "https://example.org" },
				new String[] { "--url", "https://example.com", "--format", "xml" },
				new String[] { "--url", "https://example.com", "--browser", "firefox" },
				new String[] { "--capture-text", "--strict-privacy" }))
			assertThrows(IllegalArgumentException.class, () -> c.execute(a));
	}

	@Test
	void existingOutput() throws Exception {
		Files.writeString(temp.resolve("RecordedTest.java"), "old");
		assertThrows(IllegalArgumentException.class, () -> new RecordCommand()
				.execute(new String[] { "--url", "https://example.com", "--output", temp.toString() }));
		assertEquals("old", Files.readString(temp.resolve("RecordedTest.java")));
	}

	@Test
	void exportsEachFormat() throws Exception {
		for (String format : List.of("java", "json", "both")) {
			Path dir = temp.resolve(format);
			var command = new RecordCommand((url, capture, session, stop) -> session.navigate(url));
			assertEquals(0, command.execute(new String[] { "--url", "https://example.com", "--output", dir.toString(),
					"--format", format, "--capture-text" }));
			assertEquals(!format.equals("json"), Files.exists(dir.resolve("RecordedTest.java")));
			assertEquals(!format.equals("java"), Files.exists(dir.resolve("recording.json")));
		}
	}

	@Test
	void partialAndEmpty() throws Exception {
		var partial = new RecordCommand((url, capture, session, stop) -> {
			session.navigate(url);
			throw new java.io.IOException();
		});
		assertEquals(1, partial.execute(
				new String[] { "--url", "https://example.com", "--output", temp.resolve("partial").toString() }));
		assertTrue(Files.exists(temp.resolve("partial/recording.json")));
		assertEquals(1, new RecordCommand((u, c, s, t) -> {
		}).execute(new String[] { "--url", "https://example.com", "--output", temp.resolve("empty").toString(),
				"--strict-privacy" }));
	}
}