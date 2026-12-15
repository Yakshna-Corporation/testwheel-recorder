package org.testwheel.recorder.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.testwheel.recorder.model.ActionType;

class ActionProcessorTest {
	@Test
	void mapsAllActions() {
		var p = new ActionProcessor(true);
		Map<String, ActionType> types = Map.of("CLICK", ActionType.CLICK, "DOUBLE_CLICK", ActionType.DOUBLE_CLICK,
				"INPUT", ActionType.FILL, "CLEAR", ActionType.FILL, "SELECT", ActionType.SELECT_OPTION, "CHECK",
				ActionType.CHECK, "RADIO", ActionType.CHECK, "UNCHECK", ActionType.UNCHECK, "PRESS_KEY",
				ActionType.PRESS);
		types.forEach((k, v) -> {
			var a = p.map(7,
					Map.of("eventType", k, "locator", "#field", "value", k.equals("PRESS_KEY") ? "Enter" : "abc"));
			assertNotNull(a, k);
			assertEquals(v, a.action());
			assertEquals(7, a.sequence());
		});
		assertEquals("", p.map(1, Map.of("eventType", "CLEAR", "locator", "#field")).value());
	}

	@Test
	void privacy() {
		for (String type : List.of("INPUT", "SELECT")) {
			var e = Map.of("eventType", type, "locator", "#name", "value", "private");
			assertNull(new ActionProcessor(false).map(1, e).value());
			assertEquals("private", new ActionProcessor(true).map(1, e).value());
			for (String selector : List.of("#password", "#otp", "#credit_card", "#apiKey"))
				assertTrue(new ActionProcessor(true)
						.map(1, Map.of("eventType", type, "locator", selector, "value", "private")).sensitive());
			assertNull(new ActionProcessor(true)
					.map(1, Map.of("eventType", type, "locator", "#name", "sensitive", true, "value", "private"))
					.value());
		}
	}

	@Test
	void invalidSchema() {
		var p = new ActionProcessor(true);
		assertNull(p.map(1, null));
		for (Map<?, ?> e : List.<Map<?, ?>>of(Map.of(), Map.of("eventType", "UPLOAD", "locator", "#file"),
				Map.of("eventType", "CLICK", "locator", "#a", "unknown", 1),
				Map.of("eventType", "CLICK", "locator", List.of("a")),
				Map.of("eventType", "CLICK", "locator", "#a", "sensitive", "true"),
				Map.of("eventType", "CLICK", "locator", "#a", "value", "x".repeat(16385)),
				Map.of("eventType", "INPUT", "locator", "#a"),
				Map.of("eventType", "PRESS_KEY", "locator", "#a", "value", "A"),
				Map.of("eventType", "PRESS_KEY", "locator", "#a"), Map.of("eventType", "CLICK", "locator", "xpath=//a"),
				Map.of(1, "x")))
			assertNull(p.map(1, e), e.keySet().toString());
		assertTrue(p.map(1, Map.of("eventType", "CLICK", "locator", "html:nth-of-type(1)")).requiresReview());
	}
}