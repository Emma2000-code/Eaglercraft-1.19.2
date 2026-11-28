package net.lax1dude.eaglercraft.v1_8.opengl;

import com.mojang.blaze3d.vertex.VertexBuffer;

/** Bridges the existing Eaglercraft CPU vertex builder to Minecraft's LWJGL buffers. */
public final class WorldVertexBufferUploader {
    private WorldVertexBufferUploader() {
    }

    public static void func_181679_a(WorldRenderer renderer) {
        if (renderer.getVertexCount() > 0) {
            VertexBuffer.drawImmediate(renderer);
        } else {
            renderer.reset();
        }
    }
}
