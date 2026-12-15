package org.testwheel.recorder.browser;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Playwright;

class BrowserManagerTest {
	@Test
	void lifecycle() {
		Playwright runtime = mock(Playwright.class);
		BrowserType chromium = mock(BrowserType.class);
		Browser browser = mock(Browser.class);
		when(runtime.chromium()).thenReturn(chromium);
		when(chromium.launch(any(BrowserType.LaunchOptions.class))).thenReturn(browser);
		try (var manager = new BrowserManager(runtime)) {
			assertSame(browser, manager.browser());
		}
		verify(browser).close();
		verify(runtime).close();
	}

	@Test
	void launchFailure() {
		Playwright runtime = mock(Playwright.class);
		BrowserType chromium = mock(BrowserType.class);
		when(runtime.chromium()).thenReturn(chromium);
		when(chromium.launch(any(BrowserType.LaunchOptions.class))).thenThrow(new IllegalStateException());
		assertThrows(IllegalStateException.class, () -> new BrowserManager(runtime));
		verify(runtime).close();
	}
}
