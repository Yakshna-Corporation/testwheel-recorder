package org.testwheel.recorder.model;

/**
 * A local recording step. Sensitive values are represented by null, never a
 * secret.
 */
public record RecordedAction(long sequence, ActionType action, LocatorType locatorType, String locator, String value,
		boolean sensitive, boolean requiresReview) {
}
