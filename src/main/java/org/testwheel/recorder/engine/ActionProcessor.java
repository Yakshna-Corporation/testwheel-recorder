package org.testwheel.recorder.engine;

import java.util.Map;
import java.util.Set;
import org.testwheel.recorder.model.*;
import org.testwheel.recorder.locator.LocatorGenerator;
import org.testwheel.recorder.security.SensitiveDataMasker;

/** Maps the reduced browser event schema; unknown events are ignored. */
public final class ActionProcessor {
	private static final Set<String> KEYS = Set.of("Enter", "Tab", "Escape", "ArrowUp", "ArrowDown", "ArrowLeft",
			"ArrowRight");
	private final boolean captureText;

	public ActionProcessor(boolean captureText) {
		this.captureText = captureText;
	}

	public RecordedAction map(long sequence, Map<?, ?> event) {
		if (event == null || event.size() > 4)
			return null;
		for (var entry : event.entrySet()) {
			if (!(entry.getKey() instanceof String key)
					|| !Set.of("eventType", "locator", "value", "sensitive").contains(key))
				return null;
			Object v = entry.getValue();
			if (key.equals("sensitive") ? !(v instanceof Boolean) : v != null && !(v instanceof String))
				return null;
			if (v instanceof String s && s.length() > 16384)
				return null;
		}
		String raw = string(event.get("eventType"));
		if (raw == null)
			return null;
		ActionType action = switch (raw) {
		case "CLICK" -> ActionType.CLICK;
		case "DOUBLE_CLICK" -> ActionType.DOUBLE_CLICK;
		case "INPUT", "CLEAR" -> ActionType.FILL;
		case "SELECT" -> ActionType.SELECT_OPTION;
		case "CHECK", "RADIO" -> ActionType.CHECK;
		case "UNCHECK" -> ActionType.UNCHECK;
		case "PRESS_KEY" -> ActionType.PRESS;
		default -> null;
		};
		if (action == null)
			return null;
		String locator = string(event.get("locator"));
		LocatorType type;
		try {
			type = LocatorGenerator.type(locator);
		} catch (IllegalArgumentException ex) {
			return null;
		}
		String value = string(event.get("value"));
		boolean input = action == ActionType.FILL || action == ActionType.SELECT_OPTION;
		boolean sensitive = input && (Boolean.TRUE.equals(event.get("sensitive"))
				|| SensitiveDataMasker.sensitiveLocator(locator) || !captureText);
		if (sensitive)
			value = null;
		else if (action == ActionType.FILL && raw.equals("CLEAR"))
			value = "";
		if (action == ActionType.PRESS && (value == null || !KEYS.contains(value)))
			return null;
		if (input && !sensitive && (value == null || value.length() > 16384))
			return null;
		if (!input && action != ActionType.PRESS)
			value = null;
		return new RecordedAction(sequence, action, type, locator, value, sensitive,
				sensitive || type == LocatorType.CSS || type == LocatorType.XPATH);
	}

	private static String string(Object o) {
		return o instanceof String s ? s : null;
	}
}
