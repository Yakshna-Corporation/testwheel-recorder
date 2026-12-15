package org.testwheel.recorder.engine;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import com.microsoft.playwright.*;
import com.microsoft.playwright.options.WaitUntilState;
import org.testwheel.recorder.browser.BrowserManager;

/**
 * Adapted from the desktop recorder's binding, initialization and event loop.
 */
public final class RecorderEngine {
	public void record(String url, boolean captureText, RecordingSession session, AtomicBoolean stop)
			throws IOException {
		try (BrowserManager manager = new BrowserManager()) {
			recordBrowser(manager.browser(), url, captureText, session, stop);
		}
	}

	void recordBrowser(Browser browser, String url, boolean captureText, RecordingSession session, AtomicBoolean stop)
			throws IOException {
		try (BrowserContext context = browser.newContext(new Browser.NewContextOptions().setAcceptDownloads(false))) {
			Page page = context.newPage();
			context.exposeBinding("__twRecord", (source, args) -> {
				if (!stop.get() && source.page() == page && source.frame() == page.mainFrame() && args.length == 1
						&& args[0] instanceof Map<?, ?> event)
					session.accept(event);
				return null;
			});
			context.addInitScript("(() => { const captureText = " + captureText + "; const strictPrivacy = "
					+ session.strictPrivacy() + ";\n" + script() + "\n})();");
			session.navigate(url);
			page.navigate(url,
					new Page.NavigateOptions().setWaitUntil(WaitUntilState.DOMCONTENTLOADED).setTimeout(60000));
			System.out.println(
					"Recording started. Press Enter in this terminal or close the original browser tab to finish.");
			while (!stop.get() && !session.full() && browser.isConnected() && !page.isClosed()) {
				try {
					page.waitForTimeout(250);
				} catch (PlaywrightException e) {
					if (page.isClosed() || !browser.isConnected())
						break;
					throw e;
				}
			}
		}
	}

	static String script() throws IOException {
		try (InputStream in = RecorderEngine.class.getResourceAsStream("/recorder.js")) {
			if (in == null)
				throw new IOException("Recorder resource missing");
			return new String(in.readAllBytes(), StandardCharsets.UTF_8);
		}
	}
}
