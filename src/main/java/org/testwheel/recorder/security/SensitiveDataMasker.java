package org.testwheel.recorder.security;

import java.net.URI;
import java.util.Locale;

/**
 * Conservative export policy; URLs can still contain sensitive path segments.
 */
public final class SensitiveDataMasker {
	private SensitiveDataMasker() {
	}

	public static boolean sensitiveLocator(String selector) {
		return selector != null && selector.toLowerCase(Locale.ROOT).matches(
				"(?s).*(password|passwd|passcode|secret|token|api.?key|otp|one-time-code|cc-|cvv|cvc|credit.?card|ssn|pin).*");
	}

	public static URI validateUrl(String value) {
		if (value == null || value.length() > 8192)
			throw new IllegalArgumentException("Invalid URL length");
		URI uri = URI.create(value);
		if (!("https".equalsIgnoreCase(uri.getScheme()) || "http".equalsIgnoreCase(uri.getScheme()))
				|| uri.getHost() == null || uri.getRawUserInfo() != null) {
			throw new IllegalArgumentException("Use an HTTP(S) URL without embedded credentials.");
		}
		return uri;
	}

	public static String safeUrl(String value) {
		URI u = validateUrl(value);
		return u.getScheme() + "://" + u.getRawAuthority() + (u.getRawPath() == null ? "" : u.getRawPath());
	}
}
