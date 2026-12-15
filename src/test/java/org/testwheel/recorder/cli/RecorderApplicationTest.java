package org.testwheel.recorder.cli;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import org.junit.jupiter.api.Test;

class RecorderApplicationTest {
	@Test
	void helpVersionAndErrors() {
		for (String[] a : List.of(new String[] {}, new String[] { "help" }, new String[] { "--help" },
				new String[] { "--version" }, new String[] { "record", "--help" }))
			assertEquals(0, RecorderApplication.run(a));
		for (String[] a : List.of(new String[] { "unknown" }, new String[] { "install", "extra" },
				new String[] { "record" }, new String[] { "record", "--url", "file:///a" }))
			assertEquals(2, RecorderApplication.run(a));
	}
}