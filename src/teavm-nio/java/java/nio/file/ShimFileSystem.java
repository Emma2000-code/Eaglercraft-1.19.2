package java.nio.file;

import java.io.IOException;
import java.nio.file.spi.FileSystemProvider;
import java.util.Collections;
import java.util.Set;

/** The single in-memory file system used by the browser client. */
final class ShimFileSystem extends FileSystem {

	private final UnixPath root = new UnixPath(this, "/");
	private final DefaultFileSystemProvider provider = new DefaultFileSystemProvider(this);

	@Override
	public FileSystemProvider provider() {
		return provider;
	}

	@Override
	public Path getPath(String first, String... more) {
		StringBuilder sb = new StringBuilder(first == null ? "" : first);
		if (more != null) {
			for (String part : more) {
				if (part == null) {
					throw new NullPointerException();
				}
				if (part.isEmpty()) {
					continue;
				}
				if (sb.length() > 0 && sb.charAt(sb.length() - 1) != '/') {
					sb.append('/');
				}
				sb.append(part);
			}
		}
		return new UnixPath(this, sb.toString());
	}

	Path defaultDirectory() {
		return root;
	}

	@Override
	public String getSeparator() {
		return "/";
	}

	@Override
	public Iterable<Path> getRootDirectories() {
		return Collections.<Path>singletonList(root);
	}

	@Override
	public Set<String> supportedFileAttributeViews() {
		return Collections.singleton("basic");
	}

	@Override
	public PathMatcher getPathMatcher(String syntaxAndPattern) {
		return GlobPathMatcher.create(syntaxAndPattern);
	}

	@Override
	public WatchService newWatchService() throws IOException {
		return new WatchServiceShim();
	}

	@Override
	public void close() throws IOException {
	}

	@Override
	public boolean isOpen() {
		return true;
	}

	@Override
	public boolean isReadOnly() {
		return false;
	}

}
