package net.lax1dude.eaglercraft.v1_8.voice;

import java.nio.charset.StandardCharsets;

import net.lax1dude.eaglercraft.v1_8.EagRuntime;
import net.lax1dude.eaglercraft.v1_8.internal.KeyboardConstants;

public final class VoiceSettings {
	private static int pushToTalkKey = KeyboardConstants.KEY_V;
	private static int proximity = 16;
	private static float listenVolume = 0.5f;
	private static float speakVolume = 0.5f;

	static {
		byte[] stored = EagRuntime.getStorage("v");
		if (stored != null) {
			try {
				String[] values = new String(stored, StandardCharsets.UTF_8).split(",", -1);
				if (values.length != 4) {
					throw new IllegalArgumentException("Expected four voice settings");
				}
				pushToTalkKey = Integer.parseInt(values[0]);
				proximity = Math.max(5, Math.min(22, Integer.parseInt(values[1])));
				listenVolume = parseVolume(values[2]);
				speakVolume = parseVolume(values[3]);
			} catch (IllegalArgumentException ex) {
				VoiceClientController.logger.error("Ignoring invalid stored voice settings: {}", ex.getMessage());
			}
		}
	}

	private VoiceSettings() {
	}

	private static float parseVolume(String value) {
		float volume = Float.parseFloat(value);
		if (Float.isNaN(volume) || Float.isInfinite(volume)) {
			throw new IllegalArgumentException("Voice volume must be finite");
		}
		return Math.max(0.0f, Math.min(1.0f, volume));
	}

	private static void save() {
		String encoded = pushToTalkKey + "," + proximity + "," + listenVolume + "," + speakVolume;
		EagRuntime.setStorage("v", encoded.getBytes(StandardCharsets.UTF_8));
	}

	public static int getPushToTalkKey() {
		return pushToTalkKey;
	}

	public static void setPushToTalkKey(int key) {
		pushToTalkKey = key;
		save();
	}

	public static int getProximity() {
		return proximity;
	}

	public static int setProximity(int blocks) {
		proximity = Math.max(5, Math.min(22, blocks));
		save();
		return proximity;
	}

	public static float getListenVolume() {
		return listenVolume;
	}

	public static float setListenVolume(float volume) {
		listenVolume = Math.max(0.0f, Math.min(1.0f, volume));
		save();
		return listenVolume;
	}

	public static float getSpeakVolume() {
		return speakVolume;
	}

	public static float setSpeakVolume(float volume) {
		speakVolume = Math.max(0.0f, Math.min(1.0f, volume));
		save();
		return speakVolume;
	}
}
