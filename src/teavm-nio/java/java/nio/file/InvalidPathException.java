package java.nio.file;

public class InvalidPathException extends IllegalArgumentException {

	private static final long serialVersionUID = 1L;

	private final String input;
	private final String reason;

	public InvalidPathException(String input, String reason) {
		super(reason + ": " + input);
		this.input = input;
		this.reason = reason;
	}

	public InvalidPathException(String input, String reason, int index) {
		this(input, reason);
	}

	public String getInput() {
		return input;
	}

	public String getReason() {
		return reason;
	}

}
