package org.testwheel.recorder.cli;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class InstallCommandTest {
	@Test
	void delegates() throws Exception {
		var called = new java.util.concurrent.atomic.AtomicBoolean();
		new InstallCommand(args -> {
			assertArrayEquals(new String[] { "install", "chromium" }, args);
			called.set(true);
		}).execute();
		assertTrue(called.get());
	}

	@Test
	void propagatesFailure() {
		assertThrows(java.io.IOException.class, () -> new InstallCommand(args -> {
			throw new java.io.IOException();
		}).execute());
	}
}
