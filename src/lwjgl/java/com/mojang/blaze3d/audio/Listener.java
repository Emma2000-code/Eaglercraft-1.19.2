package com.mojang.blaze3d.audio;

import com.mojang.math.Vector3f;
import java.nio.FloatBuffer;
import net.minecraft.world.phys.Vec3;
import org.lwjgl.BufferUtils;
import org.lwjgl.openal.AL10;

/** OpenAL listener representing the active Minecraft camera. */
public final class Listener {
    private float gain = 1.0F;
    private Vec3 position = Vec3.ZERO;

    public void reset() {
        this.position = Vec3.ZERO;
        this.setGain(1.0F);
        this.setListenerOrientation(new Vector3f(0.0F, 0.0F, -1.0F), new Vector3f(0.0F, 1.0F, 0.0F));
        this.setListenerPosition(this.position);
    }

    public void setGain(float gain) {
        this.gain = gain;
        AL10.alListenerf(AL10.AL_GAIN, gain);
    }

    public float getGain() { return this.gain; }
    public Vec3 getListenerPosition() { return this.position; }

    public void setListenerPosition(Vec3 position) {
        this.position = position;
        AL10.alListener3f(AL10.AL_POSITION, (float)position.x, (float)position.y, (float)position.z);
    }

    public void setListenerOrientation(Vector3f look, Vector3f up) {
        FloatBuffer orientation = BufferUtils.createFloatBuffer(6);
        orientation.put(new float[] { look.x, look.y, look.z, up.x, up.y, up.z }).flip();
        AL10.alListenerfv(AL10.AL_ORIENTATION, orientation);
    }
}
