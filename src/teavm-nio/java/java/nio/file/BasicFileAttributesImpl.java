package java.nio.file;

import java.io.File;
import java.nio.file.attribute.BasicFileAttributes;
import java.nio.file.attribute.FileTime;

final class BasicFileAttributesImpl implements BasicFileAttributes {

	private final File file;

	BasicFileAttributesImpl(File file) {
		this.file = file;
	}

	@Override
	public FileTime lastModifiedTime() {
		return FileTime.fromMillis(file.lastModified());
	}

	@Override
	public FileTime lastAccessTime() {
		return lastModifiedTime();
	}

	@Override
	public FileTime creationTime() {
		return lastModifiedTime();
	}

	@Override
	public boolean isRegularFile() {
		return file.isFile();
	}

	@Override
	public boolean isDirectory() {
		return file.isDirectory();
	}

	@Override
	public boolean isSymbolicLink() {
		return false;
	}

	@Override
	public boolean isOther() {
		return !file.isFile() && !file.isDirectory();
	}

	@Override
	public Object fileKey() {
		return null;
	}

	@Override
	public long size() {
		return file.length();
	}

}
