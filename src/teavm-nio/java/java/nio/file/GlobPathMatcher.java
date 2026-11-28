package java.nio.file;

/** Glob support for {@link FileSystem#getPathMatcher(String)}. */
final class GlobPathMatcher implements PathMatcher {

	private final java.util.regex.Pattern pattern;

	private GlobPathMatcher(java.util.regex.Pattern pattern) {
		this.pattern = pattern;
	}

	static PathMatcher create(String syntaxAndPattern) {
		if (syntaxAndPattern == null) {
			throw new NullPointerException();
		}
		int idx = syntaxAndPattern.indexOf(':');
		if (idx < 0) {
			throw new IllegalArgumentException("Invalid path matcher syntax: " + syntaxAndPattern);
		}
		String syntax = syntaxAndPattern.substring(0, idx);
		if (!syntax.equals("glob") && !syntax.equals("regex")) {
			throw new UnsupportedOperationException("Path matcher syntax not supported: " + syntax);
		}
		String expression = syntaxAndPattern.substring(idx + 1);
		return new GlobPathMatcher(java.util.regex.Pattern.compile(
				syntax.equals("regex") ? expression : globToRegex(expression)));
	}

	private static String globToRegex(String glob) {
		StringBuilder sb = new StringBuilder("^");
		for (int i = 0; i < glob.length(); ++i) {
			char c = glob.charAt(i);
			switch (c) {
			case '*':
				if (i + 1 < glob.length() && glob.charAt(i + 1) == '*') {
					sb.append(".*");
					++i;
				} else {
					sb.append("[^/]*");
				}
				break;
			case '?':
				sb.append("[^/]");
				break;
			case '.':
			case '(':
			case ')':
			case '[':
			case ']':
			case '{':
			case '}':
			case '+':
			case '^':
			case '$':
			case '|':
			case '\\':
				sb.append('\\').append(c);
				break;
			default:
				sb.append(c);
			}
		}
		return sb.append('$').toString();
	}

	@Override
	public boolean matches(Path path) {
		return pattern.matcher(path.toString()).matches();
	}

}
