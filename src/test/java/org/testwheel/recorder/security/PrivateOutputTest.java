package org.testwheel.recorder.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class PrivateOutputTest {
	@TempDir
	Path temp;

	@BeforeEach
	void canonicalTemp() throws Exception {
		temp = temp.toRealPath();
	}

	@Test
	void exclusiveAndPrivate() throws Exception {
		Path f = temp.resolve("nested/a.txt");
		PrivateOutput.write(f, "hello");
		assertEquals("hello", Files.readString(f));
		assertThrows(FileAlreadyExistsException.class, () -> PrivateOutput.write(f, "replace"));
		if (f.getFileSystem().supportedFileAttributeViews().contains("posix"))
			assertEquals("rw-------",
					java.nio.file.attribute.PosixFilePermissions.toString(Files.getPosixFilePermissions(f)));
	}

	@Test
	void symlinkRejected() throws Exception {
		Path link = temp.resolve("link");
		try {
			Files.createSymbolicLink(link, temp);
		} catch (UnsupportedOperationException | java.io.IOException | SecurityException ex) {
			Assumptions.assumeTrue(false, "Symlinks unavailable");
		}
		assertThrows(java.io.IOException.class, () -> PrivateOutput.prepare(link));
	}
}