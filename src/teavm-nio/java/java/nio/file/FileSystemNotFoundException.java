package java.nio.file;

public class FileSystemNotFoundException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	public FileSystemNotFoundException() {
		super();
	}

	public FileSystemNotFoundException(String msg) {
		super(msg);
	}

}
