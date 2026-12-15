package org.testwheel.recorder.locator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.testwheel.recorder.model.LocatorType;

class LocatorGeneratorTest {
	@Test
	void valid() {
		assertEquals(LocatorType.ID, LocatorGenerator.type("#a_1"));
		assertEquals(LocatorType.NAME, LocatorGenerator.type("input[name=\"user.name\"]"));
		assertEquals(LocatorType.CSS, LocatorGenerator.type("html:nth-of-type(1) > body:nth-of-type(1)"));
	}

	@Test
	void invalid() {
		assertThrows(IllegalArgumentException.class, () -> LocatorGenerator.type(null));
		for (String s : List.of("", "#", "#a >> text=secret", "xpath=//a", "div", "#" + "x".repeat(2048),
				"input:nth-of-type(0)"))
			assertThrows(IllegalArgumentException.class, () -> LocatorGenerator.type(s));
	}
}