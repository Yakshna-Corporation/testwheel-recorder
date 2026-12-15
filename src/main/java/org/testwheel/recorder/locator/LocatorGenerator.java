package org.testwheel.recorder.locator;

import java.util.regex.Pattern;
import org.testwheel.recorder.model.LocatorType;

/** Only the deliberately limited CSS grammar emitted by the public recorder. */
public final class LocatorGenerator {
	private static final Pattern ID = Pattern.compile("#[a-zA-Z_][a-zA-Z0-9_-]*");
	private static final Pattern NAME = Pattern.compile("[a-z][a-z0-9-]*\\[name=\"[a-zA-Z0-9_.:-]+\"\\]");
	private static final Pattern POSITION = Pattern.compile(
			"[a-z][a-z0-9-]*:nth-of-type\\([1-9][0-9]{0,5}\\)( > [a-z][a-z0-9-]*:nth-of-type\\([1-9][0-9]{0,5}\\))*");

	public static boolean strictSelector(String selector) {
		if (type(selector) != LocatorType.CSS)
			return false;
		for (String part : selector.split(" > ")) {
			String tag = part.substring(0, part.indexOf(':'));
			if (!tag.matches(
					"html|body|main|section|article|header|footer|nav|aside|div|span|p|form|fieldset|legend|label|input|button|a|textarea|select|option|ul|ol|li|table|thead|tbody|tfoot|tr|td|th|h[1-6]|details|summary|dialog|figure|figcaption|address|small|strong|em|b|i|svg|g|path"))
				return false;
		}
		return true;
	}

	private LocatorGenerator() {
	}

	public static LocatorType type(String selector) {
		if (selector == null || selector.length() > 2048 || selector.chars().filter(c -> c == '>').count() > 40)
			throw new IllegalArgumentException("Invalid selector");
		if (ID.matcher(selector).matches())
			return LocatorType.ID;
		if (NAME.matcher(selector).matches())
			return LocatorType.NAME;
		if (POSITION.matcher(selector).matches())
			return LocatorType.CSS;
		throw new IllegalArgumentException("Unsupported selector");
	}
}
