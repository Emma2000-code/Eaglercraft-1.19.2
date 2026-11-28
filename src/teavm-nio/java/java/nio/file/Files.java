package java.nio.file;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.attribute.BasicFileAttributes;
import java.nio.file.attribute.FileAttribute;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BiPredicate;
import java.util.stream.Stream;

/**
 * Browser implementation of {@code java.nio.file.Files}.
 *
 * <p>All operations are implemented on top of {@code java.io.File}, which
 * TeaVM backs with its in-memory virtual file system, so 1.19.2 code paths
 * that expect a writable file system keep working without persistence to the
 * host disk.</p>
 */
public final class Files {

	private Files() {
	}

	private static File file(Path path) {
		return path.toFile();
	}

	private static boolean hasOption(CopyOption[] options, CopyOption option) {
		if (options != null) {
			for (CopyOption o : options) {
				if (o == option) {
					return true;
				}
			}
		}
		return false;
	}

	private static boolean hasOption(OpenOption[] options, OpenOption option) {
		if (options != null) {
			for (OpenOption o : options) {
				if (o == option) {
					return true;
				}
			}
		}
		return false;
	}

	// ------------------------------------------------------------------
	// Queries
	// ------------------------------------------------------------------

	public static boolean exists(Path path, LinkOption... options) {
		return file(path).exists();
	}

	public static boolean notExists(Path path, LinkOption... options) {
		return !file(path).exists();
	}

	public static boolean isDirectory(Path path, LinkOption... options) {
		return file(path).isDirectory();
	}

	public static boolean isRegularFile(Path path, LinkOption... options) {
		return file(path).isFile();
	}

	public static boolean isReadable(Path path) {
		return file(path).canRead();
	}

	public static boolean isWritable(Path path) {
		return file(path).canWrite();
	}

	public static boolean isExecutable(Path path) {
		return file(path).canRead();
	}

	public static boolean isSymbolicLink(Path path) {
		return false;
	}

	public static boolean isHidden(Path path) throws IOException {
		return file(path).isHidden();
	}

	public static boolean isSameFile(Path path, Path path2) throws IOException {
		return path.toAbsolutePath().normalize().toString()
				.equals(path2.toAbsolutePath().normalize().toString());
	}

	public static long size(Path path) throws IOException {
		File f = file(path);
		if (!f.exists()) {
			throw new NoSuchFileException(path.toString());
		}
		return f.length();
	}

	// ------------------------------------------------------------------
	// Creation / deletion
	// ------------------------------------------------------------------

	public static Path createDirectories(Path dir, FileAttribute<?>... attrs) throws IOException {
		File f = file(dir);
		if (f.isDirectory()) {
			return dir;
		}
		if (f.exists()) {
			throw new FileAlreadyExistsException(dir.toString());
		}
		if (!f.mkdirs() && !f.isDirectory()) {
			throw new IOException("Failed to create directories: " + dir);
		}
		return dir;
	}

	public static Path createDirectory(Path dir, FileAttribute<?>... attrs) throws IOException {
		File f = file(dir);
		if (f.exists()) {
			throw new FileAlreadyExistsException(dir.toString());
		}
		if (!f.mkdir()) {
			throw new IOException("Failed to create directory: " + dir);
		}
		return dir;
	}

	public static Path createFile(Path path, FileAttribute<?>... attrs) throws IOException {
		File f = file(path);
		if (!f.createNewFile()) {
			throw new FileAlreadyExistsException(path.toString());
		}
		return path;
	}

	public static void delete(Path path) throws IOException {
		File f = file(path);
		if (!f.delete()) {
			if (!f.exists()) {
				throw new NoSuchFileException(path.toString());
			}
			throw new IOException("Failed to delete: " + path);
		}
	}

	public static boolean deleteIfExists(Path path) throws IOException {
		return file(path).delete();
	}

	// ------------------------------------------------------------------
	// Copy / move
	// ------------------------------------------------------------------

	public static Path copy(Path source, Path target, CopyOption... options) throws IOException {
		File src = file(source);
		File dst = file(target);
		boolean replace = hasOption(options, StandardCopyOption.REPLACE_EXISTING);
		if (dst.exists()) {
			if (!replace) {
				throw new FileAlreadyExistsException(target.toString());
			}
			if (!dst.delete()) {
				throw new IOException("Failed to replace: " + target);
			}
		}
		if (src.isDirectory()) {
			if (!dst.mkdirs()) {
				throw new IOException("Failed to create directory: " + target);
			}
		} else {
			try (InputStream in = new FileInputStream(src); OutputStream out = new FileOutputStream(dst)) {
				copyStream(in, out);
			}
		}
		return target;
	}

	public static long copy(InputStream in, Path target, CopyOption... options) throws IOException {
		File dst = file(target);
		boolean replace = hasOption(options, StandardCopyOption.REPLACE_EXISTING);
		if (dst.exists() && !replace) {
			throw new FileAlreadyExistsException(target.toString());
		}
		try (OutputStream out = new FileOutputStream(dst)) {
			return copyStream(in, out);
		}
	}

	public static long copy(Path source, OutputStream out) throws IOException {
		try (InputStream in = new FileInputStream(file(source))) {
			return copyStream(in, out);
		}
	}

	private static long copyStream(InputStream in, OutputStream out) throws IOException {
		byte[] buffer = new byte[8192];
		long total = 0L;
		int r;
		while ((r = in.read(buffer)) != -1) {
			out.write(buffer, 0, r);
			total += r;
		}
		return total;
	}

	public static Path move(Path source, Path target, CopyOption... options) throws IOException {
		File src = file(source);
		File dst = file(target);
		boolean replace = hasOption(options, StandardCopyOption.REPLACE_EXISTING);
		if (dst.exists()) {
			if (!replace) {
				throw new FileAlreadyExistsException(target.toString());
			}
			if (!dst.delete()) {
				throw new IOException("Failed to replace: " + target);
			}
		}
		if (src.renameTo(dst)) {
			return target;
		}
		copy(source, target, StandardCopyOption.REPLACE_EXISTING);
		if (!src.delete() && src.exists()) {
			throw new IOException("Failed to move: " + source);
		}
		return target;
	}

	// ------------------------------------------------------------------
	// Opening streams
	// ------------------------------------------------------------------

	public static InputStream newInputStream(Path path, OpenOption... options) throws IOException {
		return new FileInputStream(file(path));
	}

	public static OutputStream newOutputStream(Path path, OpenOption... options) throws IOException {
		File f = file(path);
		boolean append = hasOption(options, StandardOpenOption.APPEND);
		boolean createNew = hasOption(options, StandardOpenOption.CREATE_NEW);
		boolean truncate = hasOption(options, StandardOpenOption.TRUNCATE_EXISTING);
		if (createNew && f.exists()) {
			throw new FileAlreadyExistsException(path.toString());
		}
		if (!f.exists()) {
			File parent = f.getParentFile();
			if (parent != null && !parent.exists()) {
				parent.mkdirs();
			}
		}
		if (truncate && f.exists()) {
			f.delete();
		}
		return new FileOutputStream(f, append);
	}

	public static BufferedReader newBufferedReader(Path path) throws IOException {
		return newBufferedReader(path, StandardCharsets.UTF_8);
	}

	public static BufferedReader newBufferedReader(Path path, Charset cs) throws IOException {
		return new BufferedReader(new InputStreamReader(new FileInputStream(file(path)), cs));
	}

	public static BufferedWriter newBufferedWriter(Path path, Charset cs, OpenOption... options) throws IOException {
		return new BufferedWriter(new OutputStreamWriter(newOutputStream(path, options), cs));
	}

	// ------------------------------------------------------------------
	// Reading / writing
	// ------------------------------------------------------------------

	public static byte[] readAllBytes(Path path) throws IOException {
		try (InputStream in = new FileInputStream(file(path))) {
			ByteArrayOutputStream out = new ByteArrayOutputStream(Math.max(32, (int) file(path).length()));
			copyStream(in, out);
			return out.toByteArray();
		}
	}

	public static String readString(Path path) throws IOException {
		return readString(path, StandardCharsets.UTF_8);
	}

	public static String readString(Path path, Charset cs) throws IOException {
		return new String(readAllBytes(path), cs);
	}

	public static List<String> readAllLines(Path path) throws IOException {
		return readAllLines(path, StandardCharsets.UTF_8);
	}

	public static List<String> readAllLines(Path path, Charset cs) throws IOException {
		List<String> out = new ArrayList<>();
		try (BufferedReader reader = newBufferedReader(path, cs)) {
			String line;
			while ((line = reader.readLine()) != null) {
				out.add(line);
			}
		}
		return out;
	}

	public static Stream<String> lines(Path path) throws IOException {
		return lines(path, StandardCharsets.UTF_8);
	}

	public static Stream<String> lines(Path path, Charset cs) throws IOException {
		return readAllLines(path, cs).stream();
	}

	public static Path write(Path path, byte[] bytes, OpenOption... options) throws IOException {
		try (OutputStream out = newOutputStream(path, options)) {
			out.write(bytes);
		}
		return path;
	}

	public static Path write(Path path, Iterable<? extends CharSequence> lines, Charset cs, OpenOption... options)
			throws IOException {
		StringBuilder sb = new StringBuilder();
		for (CharSequence line : lines) {
			sb.append(line).append('\n');
		}
		return writeString(path, sb, cs, options);
	}

	public static Path writeString(Path path, CharSequence csq, OpenOption... options) throws IOException {
		return writeString(path, csq, StandardCharsets.UTF_8, options);
	}

	public static Path writeString(Path path, CharSequence csq, Charset cs, OpenOption... options) throws IOException {
		return write(path, csq.toString().getBytes(cs), options);
	}

	// ------------------------------------------------------------------
	// Directory iteration
	// ------------------------------------------------------------------

	public static DirectoryStream<Path> newDirectoryStream(Path dir) throws IOException {
		return newDirectoryStream(dir, (DirectoryStream.Filter<Path>) entry -> true);
	}

	public static DirectoryStream<Path> newDirectoryStream(Path dir, String glob) throws IOException {
		PathMatcher matcher = GlobPathMatcher.create("glob:" + glob);
		return newDirectoryStream(dir, entry -> matcher.matches(entry.getFileName()));
	}

	public static DirectoryStream<Path> newDirectoryStream(Path dir, DirectoryStream.Filter<? super Path> filter)
			throws IOException {
		File f = file(dir);
		if (!f.isDirectory()) {
			throw new NotDirectoryException(dir.toString());
		}
		File[] children = f.listFiles();
		if (children == null) {
			throw new IOException("Failed to list directory: " + dir);
		}
		List<Path> out = new ArrayList<>(children.length);
		for (File child : children) {
			Path p = dir.resolve(child.getName());
			if (filter.accept(p)) {
				out.add(p);
			}
		}
		return new DirectoryStreamImpl(out);
	}

	public static Stream<Path> list(Path dir) throws IOException {
		File f = file(dir);
		if (!f.isDirectory()) {
			throw new NotDirectoryException(dir.toString());
		}
		File[] children = f.listFiles();
		List<Path> out = new ArrayList<>();
		if (children != null) {
			for (File child : children) {
				out.add(dir.resolve(child.getName()));
			}
		}
		return out.stream();
	}

	// ------------------------------------------------------------------
	// Walking
	// ------------------------------------------------------------------

	public static Stream<Path> walk(Path start, FileVisitOption... options) throws IOException {
		return walk(start, Integer.MAX_VALUE, options);
	}

	public static Stream<Path> walk(Path start, int maxDepth, FileVisitOption... options) throws IOException {
		List<Path> out = new ArrayList<>();
		collect(start, 0, maxDepth, out);
		return out.stream();
	}

	private static void collect(Path path, int depth, int maxDepth, List<Path> out) {
		out.add(path);
		if (depth >= maxDepth) {
			return;
		}
		File[] children = file(path).listFiles();
		if (children != null) {
			for (File child : children) {
				collect(path.resolve(child.getName()), depth + 1, maxDepth, out);
			}
		}
	}

	public static Stream<Path> find(Path start, int maxDepth, BiPredicate<Path, BasicFileAttributes> matcher,
			FileVisitOption... options) throws IOException {
		List<Path> out = new ArrayList<>();
		find(start, 0, maxDepth, matcher, out);
		return out.stream();
	}

	private static void find(Path path, int depth, int maxDepth, BiPredicate<Path, BasicFileAttributes> matcher,
			List<Path> out) {
		BasicFileAttributes attrs = new BasicFileAttributesImpl(file(path));
		if (matcher.test(path, attrs)) {
			out.add(path);
		}
		if (depth >= maxDepth) {
			return;
		}
		File[] children = file(path).listFiles();
		if (children != null) {
			for (File child : children) {
				find(path.resolve(child.getName()), depth + 1, maxDepth, matcher, out);
			}
		}
	}

	public static Path walkFileTree(Path start, FileVisitor<? super Path> visitor) throws IOException {
		return walkFileTree(start, Collections.<FileVisitOption>emptySet(), Integer.MAX_VALUE, visitor);
	}

	public static Path walkFileTree(Path start, Set<FileVisitOption> options, int maxDepth,
			FileVisitor<? super Path> visitor) throws IOException {
		walkTree(start, 0, maxDepth, visitor);
		return start;
	}

	private static FileVisitResult walkTree(Path path, int depth, int maxDepth, FileVisitor<? super Path> visitor)
			throws IOException {
		File f = file(path);
		if (!f.exists() && depth == 0) {
			return visitor.visitFileFailed(path, new NoSuchFileException(path.toString()));
		}
		BasicFileAttributes attrs = new BasicFileAttributesImpl(f);
		if (attrs.isDirectory()) {
			FileVisitResult result = visitor.preVisitDirectory(path, attrs);
			if (result == FileVisitResult.TERMINATE) {
				return result;
			}
			if (result != FileVisitResult.SKIP_SUBTREE && depth < maxDepth) {
				File[] children = f.listFiles();
				if (children != null) {
					for (File child : children) {
						FileVisitResult childResult = walkTree(path.resolve(child.getName()), depth + 1, maxDepth,
								visitor);
						if (childResult == FileVisitResult.TERMINATE) {
							return childResult;
						}
					}
				}
			}
			return visitor.postVisitDirectory(path, null);
		}
		return visitor.visitFile(path, attrs);
	}

	// ------------------------------------------------------------------
	// Attributes / temp files
	// ------------------------------------------------------------------

	@SuppressWarnings("unchecked")
	public static <A extends BasicFileAttributes> A readAttributes(Path path, Class<A> type, LinkOption... options)
			throws IOException {
		File f = file(path);
		if (!f.exists()) {
			throw new NoSuchFileException(path.toString());
		}
		return (A) new BasicFileAttributesImpl(f);
	}

	public static Map<String, Object> readAttributes(Path path, String attributes, LinkOption... options)
			throws IOException {
		File f = file(path);
		if (!f.exists()) {
			throw new NoSuchFileException(path.toString());
		}
		Map<String, Object> map = new LinkedHashMap<>();
		map.put("size", f.length());
		map.put("isDirectory", f.isDirectory());
		map.put("isRegularFile", f.isFile());
		map.put("lastModifiedTime", FileTimeFactory.fromMillis(f.lastModified()));
		return map;
	}

	public static java.nio.file.attribute.FileTime getLastModifiedTime(Path path, LinkOption... options)
			throws IOException {
		File f = file(path);
		if (!f.exists()) {
			throw new NoSuchFileException(path.toString());
		}
		return java.nio.file.attribute.FileTime.fromMillis(f.lastModified());
	}

	public static Path setLastModifiedTime(Path path, java.nio.file.attribute.FileTime time) throws IOException {
		if (!file(path).setLastModified(time.toMillis())) {
			throw new IOException("Failed to set last modified time: " + path);
		}
		return path;
	}

	public static Path createTempDirectory(String prefix, FileAttribute<?>... attrs) throws IOException {
		return createTempDirectory(Paths.get("/tmp"), prefix, attrs);
	}

	public static Path createTempDirectory(Path dir, String prefix, FileAttribute<?>... attrs) throws IOException {
		createDirectories(dir);
		for (int i = 0; i < 1024; ++i) {
			Path candidate = dir.resolve(prefix + Long.toHexString(System.currentTimeMillis()) + i);
			if (!candidate.toFile().exists()) {
				return createDirectory(candidate);
			}
		}
		throw new IOException("Failed to create temporary directory in " + dir);
	}

	public static Path createTempFile(String prefix, String suffix, FileAttribute<?>... attrs) throws IOException {
		return createTempFile(Paths.get("/tmp"), prefix, suffix, attrs);
	}

	public static Path createTempFile(Path dir, String prefix, String suffix, FileAttribute<?>... attrs)
			throws IOException {
		if (suffix == null) {
			suffix = ".tmp";
		}
		createDirectories(dir);
		for (int i = 0; i < 1024; ++i) {
			Path candidate = dir.resolve(prefix + Long.toHexString(System.currentTimeMillis()) + i + suffix);
			if (candidate.toFile().createNewFile()) {
				return candidate;
			}
		}
		throw new IOException("Failed to create temporary file in " + dir);
	}

	// ------------------------------------------------------------------
	// Helper types
	// ------------------------------------------------------------------

	private static final class DirectoryStreamImpl implements DirectoryStream<Path> {

		private final List<Path> entries;
		private boolean closed;

		private DirectoryStreamImpl(List<Path> entries) {
			this.entries = entries;
		}

		@Override
		public Iterator<Path> iterator() {
			return entries.iterator();
		}

		@Override
		public void close() throws IOException {
			closed = true;
		}

		@SuppressWarnings("unused")
		boolean isClosed() {
			return closed;
		}

	}

	/** Kept in a separate class so the attributes factory does not leak. */
	private static final class FileTimeFactory {
		private static java.nio.file.attribute.FileTime fromMillis(long millis) {
			return java.nio.file.attribute.FileTime.fromMillis(millis);
		}
	}

}
