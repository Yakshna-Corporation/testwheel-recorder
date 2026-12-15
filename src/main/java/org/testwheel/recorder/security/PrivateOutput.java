package org.testwheel.recorder.security;

import java.io.IOException;
import java.nio.file.*;
import java.nio.file.attribute.*;
import java.nio.charset.StandardCharsets;
import java.util.Set;

/** Exclusive creation with owner-only POSIX permissions where supported. */
public final class PrivateOutput {
	private PrivateOutput() {
	}

	public static void prepare(Path directory) throws IOException {
		Path absolute = directory.toAbsolutePath().normalize();
		for (Path part = absolute; part != null; part = part.getParent())
			if (Files.isSymbolicLink(part))
				throw new IOException("Symbolic link in output path");
		if (absolute.getFileSystem().supportedFileAttributeViews().contains("posix")) {
			Files.createDirectories(absolute,
					PosixFilePermissions.asFileAttribute(PosixFilePermissions.fromString("rwx------")));
		} else
			Files.createDirectories(absolute);
	}

	public static void write(Path path, String content) throws IOException {
		Path parent = path.toAbsolutePath().normalize().getParent();
		prepare(parent);
		Set<StandardOpenOption> options = Set.of(StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE);
		FileAttribute<?>[] attrs = path.getFileSystem().supportedFileAttributeViews().contains("posix")
				? new FileAttribute<?>[] {
						PosixFilePermissions.asFileAttribute(PosixFilePermissions.fromString("rw-------")) }
				: new FileAttribute<?>[0];
		try (var channel = Files.newByteChannel(path, options, attrs)) {
			var bytes = StandardCharsets.UTF_8.encode(content);
			while (bytes.hasRemaining())
				channel.write(bytes);
		}
	}
}
