package com.mojang.blaze3d.platform;

import java.util.HashMap;
import java.util.Map;
import java.util.OptionalInt;

import org.lwjgl.glfw.GLFWCharModsCallbackI;
import org.lwjgl.glfw.GLFWCursorPosCallbackI;
import org.lwjgl.glfw.GLFWDropCallbackI;
import org.lwjgl.glfw.GLFWKeyCallbackI;
import org.lwjgl.glfw.GLFWMouseButtonCallbackI;
import org.lwjgl.glfw.GLFWScrollCallbackI;

import net.lax1dude.eaglercraft.v1_8.internal.KeyboardConstants;
import net.lax1dude.eaglercraft.v1_8.internal.PlatformInput;
import net.minecraft.network.chat.Component;

public final class InputConstants {
	private static final int GLFW_KEY_UNKNOWN = -1;
	private static final int GLFW_PRESS = 1;
	private static final int GLFW_RELEASE = 0;
	private static final int GLFW_REPEAT = 2;
	private static final int GLFW_CURSOR_DISABLED = 212995;

	public static final Key UNKNOWN = Type.KEYSYM.getOrCreate(GLFW_KEY_UNKNOWN);

	private static long keyboardWindow;
	private static long mouseWindow;
	private static GLFWKeyCallbackI keyCallback;
	private static GLFWCharModsCallbackI characterCallback;
	private static GLFWCursorPosCallbackI cursorCallback;
	private static GLFWMouseButtonCallbackI mouseButtonCallback;
	private static GLFWScrollCallbackI scrollCallback;
	private static boolean dropWarningLogged;

	private InputConstants() {
	}

	public static Key getKey(int key, int scanCode) {
		return key == GLFW_KEY_UNKNOWN ? Type.SCANCODE.getOrCreate(scanCode) : Type.KEYSYM.getOrCreate(key);
	}

	public static Key getKey(String name) {
		if (name == null) {
			return UNKNOWN;
		}
		for (Type type : Type.values()) {
			for (Key key : type.keys.values()) {
				if (key.getName().equals(name)) {
					return key;
				}
			}
		}
		String scanCodePrefix = "key.keyboard.scancode.";
		if (name.startsWith(scanCodePrefix)) {
			int scanCode = parseInt(name.substring(scanCodePrefix.length()));
			return scanCode < 0 ? UNKNOWN : Type.SCANCODE.getOrCreate(scanCode);
		}
		String mousePrefix = "key.mouse.";
		if (name.startsWith(mousePrefix)) {
			String button = name.substring(mousePrefix.length());
			if ("left".equals(button)) return Type.MOUSE.getOrCreate(0);
			if ("right".equals(button)) return Type.MOUSE.getOrCreate(1);
			if ("middle".equals(button)) return Type.MOUSE.getOrCreate(2);
			int buttonNumber = parseInt(button);
			return buttonNumber >= 4 ? Type.MOUSE.getOrCreate(buttonNumber - 1) : UNKNOWN;
		}
		String keyPrefix = "key.keyboard.";
		if (name.startsWith(keyPrefix)) {
			String keyName = name.substring(keyPrefix.length());
			for (int key = GLFW_KEY_UNKNOWN; key <= 348; ++key) {
				if (isNamedKey(key) && keyName(key).equals(keyName)) {
					return Type.KEYSYM.getOrCreate(key);
				}
			}
		}
		return UNKNOWN;
	}

	public static boolean isKeyDown(long window, int key) {
		int eaglerKey = KeyboardConstants.getEaglerKeyFromGLFW(key);
		return eaglerKey != KeyboardConstants.KEY_NONE && PlatformInput.keyboardIsKeyDown(eaglerKey);
	}

	public static boolean isRawMouseInputSupported() {
		return false;
	}

	public static void grabOrReleaseMouse(long window, int cursorMode, double x, double y) {
		PlatformInput.mouseSetGrabbed(cursorMode == GLFW_CURSOR_DISABLED);
		if (cursorMode != GLFW_CURSOR_DISABLED) {
			PlatformInput.mouseSetCursorPosition((int)x, (int)y);
		}
	}

	public static void setupMouseCallbacks(long window, GLFWCursorPosCallbackI cursor,
			GLFWMouseButtonCallbackI button, GLFWScrollCallbackI scroll, GLFWDropCallbackI drop) {
		mouseWindow = window;
		cursorCallback = cursor;
		mouseButtonCallback = button;
		scrollCallback = scroll;
		if (drop != null && !dropWarningLogged) {
			PlatformInput.reportUnsupportedFileDrop();
			dropWarningLogged = true;
		}
	}

	public static void setupKeyboardCallbacks(long window, GLFWKeyCallbackI key, GLFWCharModsCallbackI character) {
		keyboardWindow = window;
		keyCallback = key;
		characterCallback = character;
	}

	public static void fireKeyEvent(int eaglerKey, int scanCode, int action, char character, int modifiers) {
		if (keyCallback != null) {
			int key = eaglerKey == KeyboardConstants.KEY_NONE
					? GLFW_KEY_UNKNOWN
					: KeyboardConstants.getGLFWKeyFromEagler(eaglerKey);
			keyCallback.invoke(keyboardWindow, key, scanCode, action, modifiers);
		}
		if (characterCallback != null && action != GLFW_RELEASE && !Character.isISOControl(character)) {
			characterCallback.invoke(keyboardWindow, character, modifiers);
		}
	}

	public static void fireCursorPosition(double x, double y) {
		if (cursorCallback != null) {
			cursorCallback.invoke(mouseWindow, x, y);
		}
	}

	public static void fireMouseButton(int button, boolean pressed, int modifiers, double x, double y) {
		fireCursorPosition(x, y);
		if (mouseButtonCallback != null) {
			mouseButtonCallback.invoke(mouseWindow, button, pressed ? GLFW_PRESS : GLFW_RELEASE, modifiers);
		}
	}

	public static void fireScroll(double xOffset, double yOffset) {
		if (scrollCallback != null) {
			scrollCallback.invoke(mouseWindow, xOffset, yOffset);
		}
	}

	private static int parseInt(String value) {
		try {
			return Integer.parseInt(value);
		} catch (NumberFormatException ex) {
			return -1;
		}
	}

	private static String mouseName(int button) {
		switch (button) {
		case 0: return "left";
		case 1: return "right";
		case 2: return "middle";
		default: return Integer.toString(button + 1);
		}
	}

	private static String keyName(int key) {
		if (key == GLFW_KEY_UNKNOWN) return "unknown";
		if (key >= 48 && key <= 57) return Character.toString((char)key);
		if (key >= 65 && key <= 90) return Character.toString((char)(key + 32));
		if (key >= 290 && key <= 314) return "f" + (key - 289);
		if (key >= 320 && key <= 329) return "kp." + (key - 320);
		switch (key) {
		case 32: return "space";
		case 39: return "apostrophe";
		case 44: return "comma";
		case 45: return "minus";
		case 46: return "period";
		case 47: return "slash";
		case 59: return "semicolon";
		case 61: return "equal";
		case 91: return "left.bracket";
		case 92: return "backslash";
		case 93: return "right.bracket";
		case 96: return "grave.accent";
		case 161: return "world.1";
		case 162: return "world.2";
		case 256: return "escape";
		case 257: return "enter";
		case 258: return "tab";
		case 259: return "backspace";
		case 260: return "insert";
		case 261: return "delete";
		case 262: return "right";
		case 263: return "left";
		case 264: return "down";
		case 265: return "up";
		case 266: return "page.up";
		case 267: return "page.down";
		case 268: return "home";
		case 269: return "end";
		case 280: return "caps.lock";
		case 281: return "scroll.lock";
		case 282: return "num.lock";
		case 283: return "print.screen";
		case 284: return "pause";
		case 330: return "kp.decimal";
		case 331: return "kp.divide";
		case 332: return "kp.multiply";
		case 333: return "kp.subtract";
		case 334: return "kp.add";
		case 335: return "kp.enter";
		case 336: return "kp.equal";
		case 340: return "left.shift";
		case 341: return "left.control";
		case 342: return "left.alt";
		case 343: return "left.super";
		case 344: return "right.shift";
		case 345: return "right.control";
		case 346: return "right.alt";
		case 347: return "right.super";
		case 348: return "menu";
		default: return Integer.toString(key);
		}
	}

	private static boolean isNamedKey(int key) {
		return (key >= 48 && key <= 57) || (key >= 65 && key <= 90)
				|| (key >= 290 && key <= 314) || (key >= 320 && key <= 336)
				|| (key >= 256 && key <= 269) || (key >= 280 && key <= 284)
				|| (key >= 340 && key <= 348) || key == 32 || key == 39 || key == 44
				|| key == 45 || key == 46 || key == 47 || key == 59 || key == 61
				|| (key >= 91 && key <= 93) || key == 96 || key == 161 || key == 162;
	}

	public enum Type {
		KEYSYM("key.keyboard."),
		SCANCODE("key.keyboard.scancode."),
		MOUSE("key.mouse.");

		private final String prefix;
		private final Map<Integer, Key> keys = new HashMap<>();

		Type(String prefix) {
			this.prefix = prefix;
		}

		public synchronized Key getOrCreate(int value) {
			Key key = keys.get(value);
			if (key == null) {
				String name = this == SCANCODE ? Integer.toString(value)
						: this == MOUSE ? mouseName(value) : keyName(value);
				key = new Key(this, value, prefix + name);
				keys.put(value, key);
			}
			return key;
		}
	}

	public static final class Key {
		private final Type type;
		private final int value;
		private final String name;

		private Key(Type type, int value, String name) {
			this.type = type;
			this.value = value;
			this.name = name;
		}

		public Type getType() {
			return type;
		}

		public int getValue() {
			return value;
		}

		public String getName() {
			return name;
		}

		public Component getDisplayName() {
			return Component.translatable(name);
		}

		public OptionalInt getNumericKeyValue() {
			return type == Type.KEYSYM && value >= 48 && value <= 57
					? OptionalInt.of(value - 48)
					: OptionalInt.empty();
		}

		@Override
		public boolean equals(Object object) {
			if (this == object) return true;
			if (!(object instanceof Key)) return false;
			Key other = (Key)object;
			return type == other.type && value == other.value;
		}

		@Override
		public int hashCode() {
			return 31 * type.hashCode() + value;
		}

		@Override
		public String toString() {
			return name;
		}
	}
}
