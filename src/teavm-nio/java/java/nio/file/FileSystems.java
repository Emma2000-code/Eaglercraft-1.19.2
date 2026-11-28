package java.nio.file;

import java.io.IOException;
import java.net.URI;
import java.util.Map;

public final class FileSystems {

	private static final ShimFileSystem DEFAULT = new ShimFileSystem();

	private FileSystems() {
	}

	public static FileSystem getDefault() {
		return DEFAULT;
	}

	public static FileSystem getFileSystem(URI uri) {
		if (uri != null && "file".equalsIgnoreCase(uri.getScheme())) {
			return DEFAULT;
		}
		throw new FileSystemNotFoundException("File system not found for " + uri);
	}

	public static FileSystem newFileSystem(URI uri, Map<String, ?> env) throws IOException {
		throw new FileSystemNotFoundException("File system not supported for " + uri);
	}

	public static FileSystem newFileSystem(URI uri, Map<String, ?> env, ClassLoader loader) throws IOException {
		return newFileSystem(uri, env);
	}

	public static FileSystem newFileSystem(Path path, ClassLoader loader) throws IOException {
		throw new UnsupportedOperationException("Archive file systems are not supported in the browser");
	}

	public static FileSystem newFileSystem(Path path, Map<String, ?> env) throws IOException {
		throw new UnsupportedOperationException("Archive file systems are not supported in the browser");
	}

}
