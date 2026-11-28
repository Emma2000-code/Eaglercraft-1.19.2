package net.lax1dude.eaglercraft.v1_8.profile;

import java.io.IOException;

import net.lax1dude.eaglercraft.v1_8.EaglerInputStream;
import net.lax1dude.eaglercraft.v1_8.EaglercraftRandom;
import net.lax1dude.eaglercraft.v1_8.internal.PlatformApplication;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;

/**
 * Browser-client profile store.
 *
 * <p>The full 1.8 profile class is tied to the 1.8 skin/cape renderer, which is
 * not part of the 1.19.2 render pipeline yet. This class implements the part of
 * the profile that the 1.19.2 browser client actually consumes today: the
 * player's username. It reads the same {@code "p"} NBT blob that 1.8 wrote, so
 * existing names are preserved, and falls back to a generated guest name when
 * no profile exists yet.</p>
 */
public class EaglerProfile {

    private static String username;
    private static boolean loaded = false;

    public static String getName() {
        if (!loaded) {
            load();
        }
        return username;
    }

    public static void setName(String str) {
        if (str == null || str.isEmpty()) {
            return;
        }
        username = str.replaceAll("[^A-Za-z0-9]", "_");
        if (username.length() > 16) {
            username = username.substring(0, 16);
        }
        loaded = true;
    }

    public static boolean isDefaultUsername(String str) {
        return str != null && str.matches("Player[0-9]{4}");
    }

    private static void load() {
        loaded = true;
        byte[] profileStorage = PlatformApplication.getLocalStorage("p");
        if (profileStorage != null) {
            try {
                CompoundTag profile = NbtIo.readCompressed(new EaglerInputStream(profileStorage));
                if (profile != null && !profile.isEmpty()) {
                    String loadUsername = profile.getString("username").trim();
                    if (!loadUsername.isEmpty()) {
                        username = loadUsername.replaceAll("[^A-Za-z0-9]", "_");
                    }
                }
            } catch (IOException ignored) {
                // A corrupt profile should not prevent the client from starting.
            }
        }
        if (username == null || username.isEmpty()) {
            EaglercraftRandom rand = new EaglercraftRandom();
            username = "Player" + (1000 + rand.nextInt(9000));
        }
    }

}
