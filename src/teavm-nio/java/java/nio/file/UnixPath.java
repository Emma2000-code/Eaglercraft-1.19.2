package java.nio.file;

import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

/** String based {@link Path} implementation with '/' separators. */
final class UnixPath implements Path {

	private final ShimFileSystem fs;
	private final String path;

	UnixPath(ShimFileSystem fs, String path) {
		this.fs = fs;
		this.path = normalizeSeparators(path);
	}

	static String normalizeSeparators(String p) {
		if (p == null) {
			throw new NullPointerException();
		}
		StringBuilder sb = new StringBuilder(p.length());
		boolean lastSlash = false;
		for (int i = 0; i < p.length(); ++i) {
			char c = p.charAt(i);
			if (c == '\\') {
				c = '/';
			}
			if (c == '/') {
				if (lastSlash) {
					continue;
				}
				lastSlash = true;
			} else {
				lastSlash = false;
			}
			sb.append(c);
		}
		int len = sb.length();
		while (len > 1 && sb.charAt(len - 1) == '/') {
			sb.setLength(--len);
		}
		return sb.toString();
	}

	String[] components() {
		if (path.isEmpty() || path.equals("/")) {
			return new String[0];
		}
		List<String> out = new ArrayList<>();
		int start = 0;
		for (int i = 0; i <= path.length(); ++i) {
			if (i == path.length() || path.charAt(i) == '/') {
				if (i > start) {
					out.add(path.substring(start, i));
				}
				start = i + 1;
			}
		}
		return out.toArray(new String[0]);
	}

	@Override
	public FileSystem getFileSystem() {
		return fs;
	}

	@Override
	public boolean isAbsolute() {
		return path.startsWith("/");
	}

	@Override
	public Path getRoot() {
		return isAbsolute() ? new UnixPath(fs, "/") : null;
	}

	@Override
	public Path getFileName() {
		if (path.isEmpty() || path.equals("/")) {
			return null;
		}
		int idx = path.lastIndexOf('/');
		return new UnixPath(fs, idx < 0 ? path : path.substring(idx + 1));
	}

	@Override
	public Path getParent() {
		if (path.isEmpty() || path.equals("/")) {
			return null;
		}
		int idx = path.lastIndexOf('/');
		if (idx < 0) {
			return null;
		}
		if (idx == 0) {
			return new UnixPath(fs, "/");
		}
		return new UnixPath(fs, path.substring(0, idx));
	}

	@Override
	public int getNameCount() {
		return components().length;
	}

	@Override
	public Path getName(int index) {
		String[] parts = components();
		if (index < 0 || index >= parts.length) {
			throw new IllegalArgumentException("name index out of range: " + index);
		}
		return new UnixPath(fs, parts[index]);
	}

	@Override
	public Path subpath(int beginIndex, int endIndex) {
		String[] parts = components();
		if (beginIndex < 0 || beginIndex >= parts.length || endIndex > parts.length || beginIndex >= endIndex) {
			throw new IllegalArgumentException("subpath range out of bounds");
		}
		StringBuilder sb = new StringBuilder();
		for (int i = beginIndex; i < endIndex; ++i) {
			if (sb.length() > 0) {
				sb.append('/');
			}
			sb.append(parts[i]);
		}
		return new UnixPath(fs, sb.toString());
	}

	@Override
	public boolean startsWith(Path other) {
		String[] a = components();
		String[] b = ((UnixPath) other).components();
		if (((UnixPath) other).isAbsolute() != isAbsolute() || b.length > a.length) {
			return false;
		}
		for (int i = 0; i < b.length; ++i) {
			if (!a[i].equals(b[i])) {
				return false;
			}
		}
		return true;
	}

	@Override
	public boolean startsWith(String other) {
		return startsWith(new UnixPath(fs, other));
	}

	@Override
	public boolean endsWith(Path other) {
		String[] a = components();
		String[] b = ((UnixPath) other).components();
		if (b.length > a.length) {
			return false;
		}
		int off = a.length - b.length;
		for (int i = 0; i < b.length; ++i) {
			if (!a[off + i].equals(b[i])) {
				return false;
			}
		}
		return true;
	}

	@Override
	public boolean endsWith(String other) {
		return endsWith(new UnixPath(fs, other));
	}

	@Override
	public Path normalize() {
		String[] parts = components();
		List<String> out = new ArrayList<>();
		for (String part : parts) {
			if (part.equals(".") || part.isEmpty()) {
				continue;
			}
			if (part.equals("..")) {
				if (!out.isEmpty() && !out.get(out.size() - 1).equals("..")) {
					out.remove(out.size() - 1);
				} else if (!isAbsolute()) {
					out.add(part);
				}
				continue;
			}
			out.add(part);
		}
		StringBuilder sb = new StringBuilder();
		if (isAbsolute()) {
			sb.append('/');
		}
		for (int i = 0; i < out.size(); ++i) {
			if (i > 0 || (sb.length() > 0 && sb.charAt(sb.length() - 1) != '/')) {
				sb.append('/');
			}
			sb.append(out.get(i));
		}
		return new UnixPath(fs, sb.toString());
	}

	@Override
	public Path resolve(Path other) {
		return resolve(other.toString());
	}

	@Override
	public Path resolve(String other) {
		String o = normalizeSeparators(other);
		if (o.startsWith("/")) {
			return new UnixPath(fs, o);
		}
		if (o.isEmpty()) {
			return this;
		}
		if (path.isEmpty()) {
			return new UnixPath(fs, o);
		}
		if (path.equals("/")) {
			return new UnixPath(fs, "/" + o);
		}
		return new UnixPath(fs, path + "/" + o);
	}

	@Override
	public Path resolveSibling(Path other) {
		return resolveSibling(other.toString());
	}

	@Override
	public Path resolveSibling(String other) {
		Path parent = getParent();
		return parent == null ? new UnixPath(fs, other) : parent.resolve(other);
	}

	@Override
	public Path relativize(Path other) {
		String[] a = components();
		String[] b = ((UnixPath) other).components();
		int common = 0;
		while (common < a.length && common < b.length && a[common].equals(b[common])) {
			++common;
		}
		StringBuilder sb = new StringBuilder();
		for (int i = common; i < a.length; ++i) {
			if (sb.length() > 0) {
				sb.append('/');
			}
			sb.append("..");
		}
		for (int i = common; i < b.length; ++i) {
			if (sb.length() > 0) {
				sb.append('/');
			}
			sb.append(b[i]);
		}
		return new UnixPath(fs, sb.toString());
	}

	@Override
	public URI toUri() {
		String p = isAbsolute() ? path : "/" + path;
		return URI.create("file://" + p);
	}

	@Override
	public Path toAbsolutePath() {
		return isAbsolute() ? this : new UnixPath(fs, "/" + path);
	}

	@Override
	public Path toRealPath(LinkOption... options) throws IOException {
		return toAbsolutePath().normalize();
	}

	@Override
	public File toFile() {
		return new File(path);
	}

	@Override
	public WatchKey register(WatchService watcher, WatchEvent.Kind<?>[] events, WatchEvent.Modifier... modifiers)
			throws IOException {
		if (!(watcher instanceof WatchServiceShim)) {
			throw new UnsupportedOperationException("Unsupported watch service");
		}
		return ((WatchServiceShim) watcher).register(this, events, modifiers);
	}

	@Override
	public WatchKey register(WatchService watcher, WatchEvent.Kind<?>... events) throws IOException {
		return register(watcher, events, new WatchEvent.Modifier[0]);
	}

	@Override
	public Iterator<Path> iterator() {
		String[] parts = components();
		if (parts.length == 0) {
			if (path.isEmpty()) {
				return Collections.<Path>singletonList(new UnixPath(fs, "")).iterator();
			}
			return Collections.<Path>emptyList().iterator();
		}
		List<Path> list = new ArrayList<>(parts.length);
		for (String part : parts) {
			list.add(new UnixPath(fs, part));
		}
		return list.iterator();
	}

	@Override
	public int compareTo(Path other) {
		return path.compareTo(((UnixPath) other).path);
	}

	@Override
	public boolean equals(Object other) {
		return other instanceof UnixPath && path.equals(((UnixPath) other).path);
	}

	@Override
	public int hashCode() {
		return path.hashCode();
	}

	@Override
	public String toString() {
		return path;
	}

}
