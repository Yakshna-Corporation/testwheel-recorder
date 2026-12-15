package org.testwheel.recorder.engine;

import java.util.*;
import org.testwheel.recorder.model.*;
import org.testwheel.recorder.security.SensitiveDataMasker;

/** All mutation is on the Playwright owner thread. */
public final class RecordingSession {
	private static final int MAX_STEPS = 10000;
	private final List<RecordedAction> actions = new ArrayList<>();
	private final ActionProcessor processor;
	private final boolean strictPrivacy;
	private final java.util.function.LongSupplier clock;
	private final long started;
	private long window;
	private int events;
	private long dataSize;
	private boolean limited;
	private static final long MAX_DATA = 20L * 1024 * 1024;
	private static final long MAX_DURATION = java.time.Duration.ofHours(2).toNanos();

	public RecordingSession(boolean captureText) {
		this(captureText, false);
	}

	public RecordingSession(boolean captureText, boolean strictPrivacy) {
		this(captureText, strictPrivacy, System::nanoTime);
	}

	RecordingSession(boolean captureText, boolean strictPrivacy, java.util.function.LongSupplier clock) {
		this.clock = clock;
		started = window = clock.getAsLong();
		this.strictPrivacy = strictPrivacy;
		processor = new ActionProcessor(captureText && !strictPrivacy);
	}

	public boolean strictPrivacy() {
		return strictPrivacy;
	}

	public void navigate(String url) {
		SensitiveDataMasker.validateUrl(url);
		if (full())
			return;
		actions.add(new RecordedAction(actions.size() + 1L, ActionType.NAVIGATE, null, null, null, true, true));
		System.out.println("[001] NAVIGATE (URL omitted from console)");
	}

	public void accept(Map<?, ?> event) {
		if (full())
			return;
		long now = clock.getAsLong();
		if (now - window >= 1_000_000_000L) {
			window = now;
			events = 0;
		}
		if (++events > 100) {
			limited = true;
			System.err.println("Recording stopped: event rate limit exceeded.");
			return;
		}
		RecordedAction next = processor.map(actions.size() + 1L, event);
		if (next == null
				|| (strictPrivacy && !org.testwheel.recorder.locator.LocatorGenerator.strictSelector(next.locator())))
			return;
		dataSize += 2L * (next.locator().length() + (next.value() == null ? 0 : next.value().length())) + 128;
		if (dataSize > MAX_DATA) {
			limited = true;
			System.err.println("Recording stopped: data limit exceeded.");
			return;
		}
		int size = actions.size();
		if (size > 0 && next.action() == ActionType.FILL) {
			RecordedAction last = actions.get(size - 1);
			if (last.action() == ActionType.FILL && Objects.equals(last.locator(), next.locator())) {
				actions.set(size - 1, resequence(next, size));
				return;
			}
		}
		if (next.action() == ActionType.DOUBLE_CLICK && size >= 2) {
			RecordedAction a = actions.get(size - 2), b = actions.get(size - 1);
			if (a.action() == ActionType.CLICK && b.action() == ActionType.CLICK
					&& Objects.equals(a.locator(), next.locator()) && Objects.equals(b.locator(), next.locator())) {
				actions.remove(size - 1);
				actions.set(size - 2, resequence(next, size - 1));
				System.out.println("[INFO] Previous clicks consolidated into DOUBLE_CLICK");
				return;
			}
		}
		if (size >= MAX_STEPS)
			return;
		actions.add(next);
		System.out.printf("[%03d] %s%s%n", next.sequence(), next.action(), next.sensitive() ? " [REDACTED]" : "");
	}

	private static RecordedAction resequence(RecordedAction a, long n) {
		return new RecordedAction(n, a.action(), a.locatorType(), a.locator(), a.value(), a.sensitive(),
				a.requiresReview());
	}

	public List<RecordedAction> snapshot() {
		return List.copyOf(actions);
	}

	public boolean full() {
		return limited || actions.size() >= MAX_STEPS || clock.getAsLong() - started >= MAX_DURATION;
	}
}
