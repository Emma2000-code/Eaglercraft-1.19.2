package org.lwjgl.opengles;

/** Optional timer-query callback interface (unused in the browser build). */
public interface GLDebugMessageCallbackI {
	void invoke(int source, int type, int id, int severity, int length, long message, long userParam);
}
