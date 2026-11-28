package net.lax1dude.eaglercraft.v1_8.sp.relay;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import net.lax1dude.eaglercraft.v1_8.EaglerInputStream;
import net.lax1dude.eaglercraft.v1_8.EaglerOutputStream;
import net.lax1dude.eaglercraft.v1_8.internal.PlatformApplication;
import net.lax1dude.eaglercraft.v1_8.internal.PlatformRuntime;
import net.lax1dude.eaglercraft.v1_8.log4j.LogManager;
import net.lax1dude.eaglercraft.v1_8.log4j.Logger;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtIo;

/**
 * Browser-side relay configuration store.
 *
 * <p>The complete 1.8 relay stack is built on the WebSocket relay protocol and
 * the integrated server; neither is part of the 1.19.2 browser client. What the
 * platform still needs is the persisted relay list owned by
 * {@code IClientConfigAdapter} (browser local storage key {@code "r"}). This
 * class keeps the exact NBT layout written by the desktop implementation, so a
 * profile exported from the 1.8 client can still be imported, and exposes the
 * subset of the API used by the browser platform:
 * {@link #load(byte[])}, {@link #save()}, {@link #count()} and
 * {@link #loadDefaults()}.</p>
 */
public class RelayManager {

	public static final Logger logger = LogManager.getLogger("RelayManager");
	public static final RelayManager relayManager = new RelayManager();
	public static final int preferredRelayVersion = 1;

	private final List<RelayEntry> relays = new ArrayList<>();
	private int relayTimeoutSeconds = 5;

	public void load(byte[] relayConfig) {
		CompoundTag tag = null;
		if (relayConfig != null) {
			try {
				tag = NbtIo.readCompressed(new EaglerInputStream(relayConfig));
			} catch (IOException ex) {
				// Corrupt or foreign data in local storage, ignore it and rebuild
				// the default relay list below.
			}
		}
		relays.clear();
		if (tag != null && tag.contains("relays", 9)) {
			if (tag.contains("timeout", 3)) {
				relayTimeoutSeconds = Math.max(1, Math.min(15, tag.getInt("timeout")));
			}
			ListTag list = tag.getList("relays", 10);
			boolean gotPrimary = false;
			for (int i = 0, l = list.size(); i < l; ++i) {
				CompoundTag entry = list.getCompound(i);
				boolean primary = entry.getBoolean("primary");
				if (primary) {
					if (gotPrimary) {
						primary = false;
					} else {
						gotPrimary = true;
					}
				}
				relays.add(new RelayEntry(entry.getString("addr"), entry.getString("comment"), primary));
			}
			if (!relays.isEmpty()) {
				return;
			}
		}
		// No usable relay list was stored, fall back to the configured defaults.
		loadDefaults();
		save();
	}

	public void save() {
		if (relays.isEmpty()) {
			return;
		}
		byte[] data = write();
		if (data != null) {
			PlatformApplication.setLocalStorage("r", data);
		}
	}

	public byte[] write() {
		try {
			ListTag list = new ListTag();
			for (int i = 0, l = relays.size(); i < l; ++i) {
				RelayEntry entry = relays.get(i);
				CompoundTag tag = new CompoundTag();
				tag.putString("addr", entry.address);
				tag.putString("comment", entry.comment);
				tag.putBoolean("primary", entry.primary);
				list.add(tag);
			}

			CompoundTag root = new CompoundTag();
			root.put("relays", list);
			root.putBoolean("f", true);
			root.putInt("timeout", relayTimeoutSeconds);

			EaglerOutputStream out = new EaglerOutputStream();
			NbtIo.writeCompressed(root, out);
			return out.toByteArray();
		} catch (Exception exception) {
			logger.error("Couldn't save relay list!");
			logger.error(exception);
			return null;
		}
	}

	public void loadDefaults() {
		if (!relays.isEmpty()) {
			return;
		}
		List<RelayEntry> defaults = PlatformRuntime.getClientConfigAdapter().getRelays();
		for (int i = 0, l = defaults.size(); i < l; ++i) {
			relays.add(defaults.get(i));
		}
	}

	public int count() {
		return relays.size();
	}

	public int getRelayTimeoutSeconds() {
		return relayTimeoutSeconds;
	}

	public void setRelayTimeoutSeconds(int seconds) {
		relayTimeoutSeconds = Math.max(1, Math.min(15, seconds));
	}

}
