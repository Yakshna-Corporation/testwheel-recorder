package org.testwheel.recorder.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;

import org.junit.jupiter.api.Test;
import org.testwheel.recorder.model.ActionType;

class RecordingSessionTest {
	private Map<String, String> event(String type, String loc) {
		return Map.of("eventType", type, "locator", loc);
	}

	@Test
	void navigationAndSnapshots() {
		var s = new RecordingSession(true);
		s.navigate("https://example.com/reset/private?q=x");
		assertNull(s.snapshot().getFirst().value());
		assertTrue(s.snapshot().getFirst().sensitive());
		assertThrows(UnsupportedOperationException.class, () -> s.snapshot().clear());
		assertThrows(IllegalArgumentException.class, () -> s.navigate("file:///a"));
		assertFalse(s.full());
	}

	@Test
	void consolidate() {
		var s = new RecordingSession(true);
		s.accept(Map.of("eventType", "INPUT", "locator", "#a", "value", "A"));
		s.accept(Map.of("eventType", "INPUT", "locator", "#a", "value", "AB"));
		assertEquals(1, s.snapshot().size());
		assertEquals("AB", s.snapshot().getFirst().value());
		s.accept(event("CLICK", "#b"));
		s.accept(event("CLICK", "#b"));
		s.accept(event("DOUBLE_CLICK", "#b"));
		assertEquals(2, s.snapshot().size());
		assertEquals(ActionType.DOUBLE_CLICK, s.snapshot().getLast().action());
		s.accept(event("DOUBLE_CLICK", "#c"));
		assertEquals(3, s.snapshot().size());
	}

	@Test
	void strictPrivacy() {
		var s = new RecordingSession(true, true);
		assertTrue(s.strictPrivacy());
		s.accept(event("CLICK", "#private"));
		assertTrue(s.snapshot().isEmpty());
		s.accept(Map.of("eventType", "INPUT", "locator", "input:nth-of-type(1)", "value", "secret"));
		assertNull(s.snapshot().getFirst().value());
	}

	@Test
	void invalidAndRateLimit() {
		var s = new RecordingSession(false, false, () -> 0L);
		for (int i = 0; i < 101; i++)
			s.accept(Map.of());
		assertTrue(s.full());
		s.accept(event("CLICK", "#a"));
		assertTrue(s.snapshot().isEmpty());
	}

	@Test
	void resourceExists() throws Exception {
		assertTrue(RecorderEngine.script().contains("__twRecord"));
	}

	@Test
	void durationAndRateWindow() {
		var clock = new java.util.concurrent.atomic.AtomicLong();
		var s = new RecordingSession(false, false, clock::get);
		for (int i = 0; i < 100; i++)
			s.accept(Map.of());
		clock.set(1_000_000_000L);
		s.accept(event("CLICK", "#a"));
		assertFalse(s.full());
		assertEquals(1, s.snapshot().size());
		clock.set(java.time.Duration.ofHours(2).toNanos());
		assertTrue(s.full());
	}

	@Test
	void dataLimit() {
		var clock = new java.util.concurrent.atomic.AtomicLong();
		var s = new RecordingSession(true, false, clock::get);
		for (int i = 0; i < 700 && !s.full(); i++) {
			clock.addAndGet(1_000_000_000L);
			s.accept(Map.of("eventType", "INPUT", "locator", "#a", "value", "x".repeat(16384)));
		}
		assertTrue(s.full());
	}
}