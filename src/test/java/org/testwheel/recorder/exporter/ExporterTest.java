package org.testwheel.recorder.exporter;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;
import java.nio.file.*;
import org.junit.jupiter.api.io.TempDir;
import org.testwheel.recorder.model.*;

class ExporterTest {
	@TempDir
	Path temp;

	@BeforeEach
	void canonicalTemp() throws Exception {
		temp = temp.toRealPath();
	}

	@Test
	void allActionsAndEscaping() throws Exception {
		var list = new ArrayList<RecordedAction>();
		for (ActionType t : ActionType.values())
			list.add(
					new RecordedAction(list.size() + 1, t, LocatorType.ID, "#field", "a\"\\\n\r\t\u0001", false, true));
		list.add(new RecordedAction(9, ActionType.FILL, LocatorType.ID, "#password", null, true, true));
		var exporter = new JavaCodeExporter();
		String code = exporter.generate(list);
		for (String s : List.of("TW_TARGET_URL", ".click()", ".dblclick()", ".fill(", ".selectOption(", ".check()",
				".uncheck()", ".press(", "TW_INPUT_9", "setChromiumSandbox(true)", "setAcceptDownloads(false)"))
			assertTrue(code.contains(s), s);
		Path f = temp.resolve("RecordedTest.java");
		exporter.write(f, list);
		assertEquals(code, Files.readString(f));
		assertThrows(FileAlreadyExistsException.class, () -> exporter.write(f, list));
		assertEquals("null", JavaCodeExporter.literal(null));
	}

	@Test
	void json() throws Exception {
		var a = new RecordedAction(1, ActionType.FILL, LocatorType.ID, "#password", null, true, true);
		Path f = temp.resolve("recording.json");
		new JsonExporter().write(f, List.of(a));
		var root = new com.fasterxml.jackson.databind.ObjectMapper().readTree(f.toFile());
		assertEquals(1, root.path("schemaVersion").asInt());
		assertTrue(root.path("actions").get(0).path("value").isNull());
		assertTrue(root.path("actions").get(0).path("sensitive").asBoolean());
		assertThrows(FileAlreadyExistsException.class, () -> new JsonExporter().write(f, List.of(a)));
	}
}