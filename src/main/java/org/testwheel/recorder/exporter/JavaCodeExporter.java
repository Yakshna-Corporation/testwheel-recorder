package org.testwheel.recorder.exporter;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import org.testwheel.recorder.model.RecordedAction;

/** Produces a standalone Java main class; no enterprise runtime needed. */
public final class JavaCodeExporter {
	public void write(Path path, List<RecordedAction> actions) throws IOException {
		org.testwheel.recorder.security.PrivateOutput.write(path, generate(actions));
	}

	public String generate(List<RecordedAction> actions) {
		StringBuilder out = new StringBuilder(
				"import com.microsoft.playwright.*;\n\npublic class RecordedTest {\n    public static void main(String[] args) {\n        try (Playwright playwright = Playwright.create();\n             Browser browser = playwright.chromium().launch(new BrowserType.LaunchOptions().setHeadless(false).setChromiumSandbox(true));\n             BrowserContext context = browser.newContext(new Browser.NewContextOptions().setAcceptDownloads(false))) {\n            Page page = context.newPage();\n");
		for (RecordedAction a : actions) {
			if (a.requiresReview())
				out.append("            // REVIEW: confirm selector or provide omitted value.\n");
			String loc = "page.locator(" + literal(a.locator()) + ")";
			String value = a.action() == org.testwheel.recorder.model.ActionType.NAVIGATE
					? "requiredEnv(\"TW_TARGET_URL\")"
					: a.sensitive() ? "requiredEnv(\"TW_INPUT_" + a.sequence() + "\")" : literal(a.value());
			String statement = switch (a.action()) {
			case NAVIGATE -> "page.navigate(validatedUrl(" + value + "))";
			case CLICK -> loc + ".click()";
			case DOUBLE_CLICK -> loc + ".dblclick()";
			case FILL -> loc + ".fill(" + value + ")";
			case SELECT_OPTION -> loc + ".selectOption(" + value + ")";
			case CHECK -> loc + ".check()";
			case UNCHECK -> loc + ".uncheck()";
			case PRESS -> loc + ".press(" + value + ")";
			};
			out.append("            ").append(statement).append(";\n");
		}
		return out.append(
				"        }\n    }\n    private static String validatedUrl(String value) {\n        java.net.URI uri = java.net.URI.create(value);\n        if (value.length() > 8192 || uri.getHost() == null || uri.getRawUserInfo() != null || !(\"http\".equalsIgnoreCase(uri.getScheme()) || \"https\".equalsIgnoreCase(uri.getScheme()))) throw new IllegalArgumentException(\"Invalid HTTP(S) target URL\");\n        return value;\n    }\n    private static String requiredEnv(String key) {\n        String value = System.getenv(key);\n        if (value == null) throw new IllegalStateException(\"Missing environment variable: \" + key);\n        return value;\n    }\n}\n")
				.toString();
	}

	static String literal(String value) {
		if (value == null)
			return "null";
		StringBuilder out = new StringBuilder("\"");
		for (char c : value.toCharArray())
			switch (c) {
			case '\\' -> out.append("\\\\");
			case '"' -> out.append("\\\"");
			case '\n' -> out.append("\\n");
			case '\r' -> out.append("\\r");
			case '\t' -> out.append("\\t");
			default -> {
				if (c < 32 || c == 127)
					out.append(String.format("\\%03o", (int) c));
				else
					out.append(c);
			}
			}
		return out.append('"').toString();
	}
}
