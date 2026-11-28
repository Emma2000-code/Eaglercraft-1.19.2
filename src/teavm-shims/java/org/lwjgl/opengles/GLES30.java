package org.lwjgl.opengles;

import net.lax1dude.eaglercraft.v1_8.internal.TeaVMGLBridge;

/** Browser implementation of the ES 3.0 entry points used by Blaze3D. */
public class GLES30 extends GLES20 {

	public static void glBlitFramebuffer(int srcX0, int srcY0, int srcX1, int srcY1, int dstX0, int dstY0, int dstX1,
			int dstY1, int mask, int filter) {
		TeaVMGLBridge.blitFramebuffer(srcX0, srcY0, srcX1, srcY1, dstX0, dstY0, dstX1, dstY1, mask, filter);
	}
}
