package java.nio.file;

import java.net.URI;

public final class Paths {

	private Paths() {
	}

	public static Path get(String first, String... more) {
		return FileSystems.getDefault().getPath(first, more);
	}

	public static Path get(URI uri) {
		String scheme = uri.getScheme();
		if (scheme == null || !scheme.equalsIgnoreCase("file")) {
			throw new IllegalArgumentException("URI scheme is not \"file\"");
		}
		String p = uri.getPath();
		if (p == null || p.isEmpty()) {
			throw new IllegalArgumentException("URI has no path component");
		}
		return get(p);
	}

}
