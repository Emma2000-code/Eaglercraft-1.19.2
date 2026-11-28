package com.mojang.blaze3d.platform;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;
import java.util.OptionalInt;

import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWCursorPosCallbackI;
import org.lwjgl.glfw.GLFWCharModsCallbackI;
import org.lwjgl.glfw.GLFWDropCallbackI;
import org.lwjgl.glfw.GLFWKeyCallbackI;
import org.lwjgl.glfw.GLFWMouseButtonCallbackI;
import org.lwjgl.glfw.GLFWScrollCallbackI;

import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public final class InputConstants {
   public static final Key UNKNOWN = Type.KEYSYM.getOrCreate(GLFW.GLFW_KEY_UNKNOWN);
   private static final Map<Integer, String> KEY_NAMES = loadKeyNames();

   private InputConstants() {
   }

   public static Key getKey(int key, int scanCode) {
      return key == GLFW.GLFW_KEY_UNKNOWN ? Type.SCANCODE.getOrCreate(scanCode) : Type.KEYSYM.getOrCreate(key);
   }

   public static Key getKey(String name) {
      for (Type type : Type.values()) {
         for (Key key : type.keys.values()) {
            if (key.getName().equals(name)) {
               return key;
            }
         }
      }

      if (name.startsWith("key.keyboard.scancode.")) {
         return Type.SCANCODE.getOrCreate(parseSuffix(name, "key.keyboard.scancode."));
      }
      if (name.startsWith("key.mouse.")) {
         String button = name.substring("key.mouse.".length());
         for (int i = 0; i < 16; ++i) {
            Key key = Type.MOUSE.getOrCreate(i);
            if (key.getName().equals(name) || mouseName(i).equals(button)) {
               return key;
            }
         }
      }
      if (name.startsWith("key.keyboard.")) {
         String keyName = name.substring("key.keyboard.".length());
         for (Map.Entry<Integer, String> entry : KEY_NAMES.entrySet()) {
            if (entry.getValue().equals(keyName)) {
               return Type.KEYSYM.getOrCreate(entry.getKey());
            }
         }
      }
      return UNKNOWN;
   }

   public static boolean isKeyDown(long window, int key) {
      return GLFW.glfwGetKey(window, key) == GLFW.GLFW_PRESS;
   }

   public static boolean isRawMouseInputSupported() {
      return GLFW.glfwRawMouseMotionSupported();
   }

   public static void grabOrReleaseMouse(long window, int cursorMode, double x, double y) {
      GLFW.glfwSetInputMode(window, GLFW.GLFW_CURSOR, cursorMode);
      if (cursorMode != GLFW.GLFW_CURSOR_DISABLED) {
         GLFW.glfwSetCursorPos(window, x, y);
      }
   }

   public static void setupMouseCallbacks(long window, GLFWCursorPosCallbackI cursor,
                                          GLFWMouseButtonCallbackI button, GLFWScrollCallbackI scroll,
                                          GLFWDropCallbackI drop) {
      GLFW.glfwSetCursorPosCallback(window, cursor);
      GLFW.glfwSetMouseButtonCallback(window, button);
      GLFW.glfwSetScrollCallback(window, scroll);
      GLFW.glfwSetDropCallback(window, drop);
   }

   public static void setupKeyboardCallbacks(long window, GLFWKeyCallbackI key, GLFWCharModsCallbackI character) {
      GLFW.glfwSetKeyCallback(window, key);
      GLFW.glfwSetCharModsCallback(window, character);
   }

   private static int parseSuffix(String name, String prefix) {
      try {
         return Integer.parseInt(name.substring(prefix.length()));
      } catch (NumberFormatException ex) {
         return 0;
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

   private static Map<Integer, String> loadKeyNames() {
      Map<Integer, String> names = new HashMap<>();
      for (Field field : GLFW.class.getFields()) {
         if (field.getName().startsWith("GLFW_KEY_") && field.getType() == int.class) {
            try {
               String name = field.getName().substring("GLFW_KEY_".length()).toLowerCase().replace('_', '.');
               names.put(field.getInt(null), name);
            } catch (IllegalAccessException ignored) {
            }
         }
      }
      return names;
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

      /**
       * Looks the key up and inserts it with ordinary Map operations instead of
       * HashMap#computeIfAbsent. HashMap#computeIfAbsent throws
       * ConcurrentModificationException if the mapping function causes any
       * structural modification of the same map. Keeping the lookup, construction
       * and insertion as separate steps makes this method safe even when name
       * resolution triggers GLFW or other global initialization.
       */
      public synchronized Key getOrCreate(int value) {
         Key existing = this.keys.get(value);
         if (existing != null) {
            return existing;
         }

         Key created = new Key(this, value, this.prefix + this.getName(value));
         this.keys.put(value, created);
         return created;
      }

      private String getName(int value) {
         if (this == SCANCODE) {
            return Integer.toString(value);
         }
         if (this == MOUSE) {
            return mouseName(value);
         }
         if (value == GLFW.GLFW_KEY_UNKNOWN) {
            return "unknown";
         }
         String name = KEY_NAMES.get(value);
         if (name != null) {
            return name;
         }
         String glfwName = GLFW.glfwGetKeyName(value, 0);
         return glfwName != null ? glfwName : Integer.toString(value);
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

      public InputConstants.Type getType() {
         return this.type;
      }

      public int getValue() {
         return this.value;
      }

      public String getName() {
         return this.name;
      }

      public Component getDisplayName() {
         return Component.translatable(this.name);
      }

      public OptionalInt getNumericKeyValue() {
         if (this.type == Type.KEYSYM && this.value >= GLFW.GLFW_KEY_0 && this.value <= GLFW.GLFW_KEY_9) {
            return OptionalInt.of(this.value - GLFW.GLFW_KEY_0);
         }
         return OptionalInt.empty();
      }

      @Override
      public boolean equals(Object object) {
         if (this == object) return true;
         if (!(object instanceof Key)) return false;
         Key other = (Key)object;
         return this.type == other.type && this.value == other.value;
      }

      @Override
      public int hashCode() {
         return 31 * this.type.hashCode() + this.value;
      }

      @Override
      public String toString() {
         return this.name;
      }
   }
}
