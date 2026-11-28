package java.nio.file;

import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.util.Iterator;

/**
 * Browser implementation of {@code java.nio.file.Path}.
 *
 * <p>TeaVM 0.9.2 ships only the {@code java.nio.file} exception classes in its
 * class library, so the rest of the package is provided here and patched into
 * {@code java.base} at compile time. Paths are plain strings, and the file
 * operations are backed by TeaVM's in-memory implementation of
 * {@code java.io.File}.</p>
 */
public interface Path extends Comparable<Path>, Iterable<Path>, Watchable {

	FileSystem getFileSystem();

	boolean isAbsolute();

	Path getRoot();

	Path getFileName();

	Path getParent();

	int getNameCount();

	Path getName(int index);

	Path subpath(int beginIndex, int endIndex);

	boolean startsWith(Path other);

	boolean startsWith(String other);

	boolean endsWith(Path other);

	boolean endsWith(String other);

	Path normalize();

	Path resolve(Path other);

	Path resolve(String other);

	Path resolveSibling(Path other);

	Path resolveSibling(String other);

	Path relativize(Path other);

	URI toUri();

	Path toAbsolutePath();

	Path toRealPath(LinkOption... options) throws IOException;

	File toFile();

	WatchKey register(WatchService watcher, WatchEvent.Kind<?>[] events, WatchEvent.Modifier... modifiers)
			throws IOException;

	WatchKey register(WatchService watcher, WatchEvent.Kind<?>... events) throws IOException;

	Iterator<Path> iterator();

	int compareTo(Path other);

	boolean equals(Object other);

	int hashCode();

	String toString();

	static Path of(String first, String... more) {
		return Paths.get(first, more);
	}

	static Path of(URI uri) {
		return Paths.get(uri);
	}

}
