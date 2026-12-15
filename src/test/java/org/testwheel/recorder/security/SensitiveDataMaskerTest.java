package org.testwheel.recorder.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

class SensitiveDataMaskerTest {
	@Test
	void hints() {
		for (String s : List.of("#PASSWORD", "#otp", "#credit-card", "#api_key", "#one-time-code", "#cc-number"))
			assertTrue(SensitiveDataMasker.sensitiveLocator(s));
		assertFalse(SensitiveDataMasker.sensitiveLocator(null));
		assertFalse(SensitiveDataMasker.sensitiveLocator("#name"));
	}

	@Test
	void urls() {
		assertEquals("https://example.com/path", SensitiveDataMasker.safeUrl("https://example.com/path?token=x#y"));
		assertEquals("http://localhost:8000", SensitiveDataMasker.safeUrl("http://localhost:8000"));
		assertThrows(IllegalArgumentException.class, () -> SensitiveDataMasker.validateUrl(null));
		for (String s : List.of("file:///a", "javascript:alert(1)", "https://user:pass@example.com", "https:///missing",
				"bad url", "https://example.com/" + "a".repeat(8192)))
			assertThrows(IllegalArgumentException.class, () -> SensitiveDataMasker.validateUrl(s));
	}
}