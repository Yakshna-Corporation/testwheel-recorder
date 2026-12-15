package org.testwheel.recorder.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

import org.junit.jupiter.api.Test;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Frame;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.BindingCallback;

class RecorderEngineTest {
	@Test
	void recordingLifecycleAndBinding() throws Exception {
		Browser browser = mock(Browser.class);
		BrowserContext context = mock(BrowserContext.class);
		Page page = mock(Page.class);
		Frame frame = mock(Frame.class);
		when(browser.newContext(any(Browser.NewContextOptions.class))).thenReturn(context);
		when(context.newPage()).thenReturn(page);
		when(page.mainFrame()).thenReturn(frame);
		when(browser.isConnected()).thenReturn(true);
		var stop = new AtomicBoolean();
		var session = new RecordingSession(false);
		var registered = new java.util.concurrent.atomic.AtomicReference<BindingCallback>();
		doAnswer(inv -> {
			registered.set(inv.getArgument(1));
			return null;
		}).when(context).exposeBinding(eq("__twRecord"), any(BindingCallback.class));
		doAnswer(inv -> {
			BindingCallback callback = registered.get();
			BindingCallback.Source source = mock(BindingCallback.Source.class);
			when(source.page()).thenReturn(page);
			when(source.frame()).thenReturn(frame);
			callback.call(source, Map.of("eventType", "CLICK", "locator", "#a"));
			callback.call(source, "malformed");
			when(source.frame()).thenReturn(mock(Frame.class));
			callback.call(source, Map.of("eventType", "CLICK", "locator", "#b"));
			return null;
		}).when(page).navigate(anyString(), any(Page.NavigateOptions.class));
		doAnswer(inv -> {
			stop.set(true);
			return null;
		}).when(page).waitForTimeout(250);
		new RecorderEngine().recordBrowser(browser, "https://example.com", false, session, stop);
		assertEquals(2, session.snapshot().size());
		verify(context).close();
		verify(context).addInitScript(contains("strictPrivacy = false"));
	}
}
