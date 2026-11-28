package java.nio.file;

import java.io.IOException;
import java.nio.file.spi.FileSystemProvider;
import java.util.Map;

final class DefaultFileSystemProvider extends FileSystemProvider {

	private final ShimFileSystem fs;

	DefaultFileSystemProvider(ShimFileSystem fs) {
		this.fs = fs;
	}

	@Override
	public String getScheme() {
		return "file";
	}

	@Override
	public FileSystem newFileSystem(java.net.URI uri, Map<String, ?> env) throws IOException {
		return FileSystems.newFileSystem(uri, env);
	}

	@Override
	public FileSystem getFileSystem(java.net.URI uri) {
		return FileSystems.getFileSystem(uri);
	}

	@Override
	public Path getPath(java.net.URI uri) {
		return Paths.get(uri);
	}

	ShimFileSystem fileSystem() {
		return fs;
	}

}
