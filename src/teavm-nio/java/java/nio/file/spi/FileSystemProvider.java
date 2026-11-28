package java.nio.file.spi;

import java.io.IOException;
import java.nio.file.FileSystem;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Minimal stand-in for the platform file system provider SPI.
 *
 * <p>The browser client only needs the provider list to locate the (unused)
 * ZIP provider during {@code net.minecraft.Util} initialisation. A stub with
 * the {@code jar} scheme keeps that lookup from failing; archive file systems
 * themselves are not available in the browser.</p>
 */
public class FileSystemProvider {

	private static final FileSystemProvider JAR_PROVIDER = new FileSystemProvider() {
		@Override
		public String getScheme() {
			return "jar";
		}
	};

	protected FileSystemProvider() {
	}

	public static List<FileSystemProvider> installedProviders() {
		List<FileSystemProvider> list = new ArrayList<>(1);
		list.add(JAR_PROVIDER);
		return Collections.unmodifiableList(list);
	}

	public String getScheme() {
		return "file";
	}

	public FileSystem newFileSystem(java.net.URI uri, Map<String, ?> env) throws IOException {
		throw new UnsupportedOperationException("Archive file systems are not supported in the browser");
	}

	public FileSystem getFileSystem(java.net.URI uri) {
		throw new java.nio.file.FileSystemNotFoundException("File system not found for " + uri);
	}

	public Path getPath(java.net.URI uri) {
		throw new UnsupportedOperationException("URI paths are not supported");
	}

	public FileSystem newFileSystem(Path path, Map<String, ?> env) throws IOException {
		throw new UnsupportedOperationException("Archive file systems are not supported in the browser");
	}

}
