package org.testwheel.recorder.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class RecordedActionTest {
	@Test
	void recordContract() {
		var a = new RecordedAction(1, ActionType.FILL, LocatorType.ID, "#a", null, true, true);
		var b = new RecordedAction(1, ActionType.FILL, LocatorType.ID, "#a", null, true, true);
		assertEquals(a, b);
		assertEquals(a.hashCode(), b.hashCode());
		assertEquals(1, a.sequence());
		assertEquals(ActionType.FILL, a.action());
		assertEquals(LocatorType.ID, a.locatorType());
		assertEquals("#a", a.locator());
		assertNull(a.value());
		assertTrue(a.sensitive());
		assertTrue(a.requiresReview());
		assertNotEquals(a, new RecordedAction(2, ActionType.FILL, LocatorType.ID, "#a", null, true, true));
		assertTrue(a.toString().contains("FILL"));
	}

	@Test
	void enums() {
		for (ActionType a : ActionType.values())
			assertSame(a, ActionType.valueOf(a.name()));
		for (LocatorType t : LocatorType.values())
			assertSame(t, LocatorType.valueOf(t.name()));
	}
}