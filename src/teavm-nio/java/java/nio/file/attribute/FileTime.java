package java.nio.file.attribute;

import java.util.concurrent.TimeUnit;

public final class FileTime implements Comparable<FileTime> {

	private final long millis;

	private FileTime(long millis) {
		this.millis = millis;
	}

	public static FileTime fromMillis(long value) {
		return new FileTime(value);
	}

	public static FileTime from(long value, TimeUnit unit) {
		return new FileTime(unit.toMillis(value));
	}

	public long toMillis() {
		return millis;
	}

	public long to(TimeUnit unit) {
		return unit.convert(millis, TimeUnit.MILLISECONDS);
	}

	@Override
	public int compareTo(FileTime other) {
		return Long.compare(millis, other.millis);
	}

	@Override
	public boolean equals(Object obj) {
		return obj instanceof FileTime && ((FileTime) obj).millis == millis;
	}

	@Override
	public int hashCode() {
		return Long.hashCode(millis);
	}

	@Override
	public String toString() {
		return Long.toString(millis);
	}

}
