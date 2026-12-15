package org.testwheel.recorder.exporter;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import org.testwheel.recorder.model.RecordedAction;

public final class JsonExporter {
	public void write(Path path, List<RecordedAction> actions) throws IOException {
		String json = new ObjectMapper().writerWithDefaultPrettyPrinter()
				.writeValueAsString(Map.of("schemaVersion", 1, "actions", actions));
		org.testwheel.recorder.security.PrivateOutput.write(path, json);
	}
}
