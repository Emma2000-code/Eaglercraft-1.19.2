package java.nio.file.attribute;

public interface BasicFileAttributes {

	FileTime lastModifiedTime();

	FileTime lastAccessTime();

	FileTime creationTime();

	boolean isRegularFile();

	boolean isDirectory();

	boolean isSymbolicLink();

	boolean isOther();

	Object fileKey();

	long size();

}
