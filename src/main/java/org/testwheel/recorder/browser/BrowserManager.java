package org.testwheel.recorder.browser;

import com.microsoft.playwright.*;

/** Owns the local Playwright runtime and visible Chromium browser. */
public final class BrowserManager implements AutoCloseable {
	private final Playwright playwright;
	private final Browser browser;

	public BrowserManager() {
		this(Playwright.create());
	}

	BrowserManager(Playwright runtime) {
		playwright = runtime;
		try {
			browser = playwright.chromium()
					.launch(new BrowserType.LaunchOptions().setHeadless(false).setChromiumSandbox(true));
		} catch (RuntimeException e) {
			playwright.close();
			throw e;
		}
	}

	public Browser browser() {
		return browser;
	}

	@Override
	public void close() {
		try {
			browser.close();
		} finally {
			playwright.close();
		}
	}
}
