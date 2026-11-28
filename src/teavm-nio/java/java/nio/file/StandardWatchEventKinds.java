package java.nio.file;

import java.nio.file.Path;

public final class StandardWatchEventKinds {

	private StandardWatchEventKinds() {
	}

	public static final WatchEvent.Kind<Path> ENTRY_CREATE = new KindImpl<>("ENTRY_CREATE", Path.class);
	public static final WatchEvent.Kind<Path> ENTRY_DELETE = new KindImpl<>("ENTRY_DELETE", Path.class);
	public static final WatchEvent.Kind<Path> ENTRY_MODIFY = new KindImpl<>("ENTRY_MODIFY", Path.class);
	public static final WatchEvent.Kind<Object> OVERFLOW = new KindImpl<>("OVERFLOW", Object.class);

	private static final class KindImpl<T> implements WatchEvent.Kind<T> {

		private final String name;
		private final Class<T> type;

		private KindImpl(String name, Class<T> type) {
			this.name = name;
			this.type = type;
		}

		@Override
		public String name() {
			return name;
		}

		@Override
		public Class<T> type() {
			return type;
		}

		@Override
		public String toString() {
			return name;
		}

	}

}
