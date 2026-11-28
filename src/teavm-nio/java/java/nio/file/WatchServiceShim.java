package java.nio.file;

import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.TimeUnit;

/** Watch service stub: the browser has no host file system to watch. */
final class WatchServiceShim implements WatchService {

	private boolean open = true;

	WatchKey register(Watchable watchable, WatchEvent.Kind<?>[] events, WatchEvent.Modifier... modifiers) {
		return new Key(watchable);
	}

	@Override
	public void close() throws IOException {
		open = false;
	}

	@Override
	public WatchKey poll() {
		return null;
	}

	@Override
	public WatchKey poll(long timeout, TimeUnit unit) throws InterruptedException {
		return null;
	}

	@Override
	public WatchKey take() throws InterruptedException {
		return null;
	}

	boolean isOpen() {
		return open;
	}

	private static final class Key implements WatchKey {

		private final Watchable watchable;
		private volatile boolean valid = true;

		private Key(Watchable watchable) {
			this.watchable = watchable;
		}

		@Override
		public boolean isValid() {
			return valid;
		}

		@Override
		public List<WatchEvent<?>> pollEvents() {
			return Collections.emptyList();
		}

		@Override
		public boolean reset() {
			return false;
		}

		@Override
		public void cancel() {
			valid = false;
		}

		@Override
		public Watchable watchable() {
			return watchable;
		}

	}

}
