package org.lwjgl.opengles;

import java.nio.IntBuffer;

/**
 * EXT_disjoint_timer_query entry points. The browser build reports the
 * extension as unavailable, so these methods only need to exist for compilation
 * and for the fallback paths that never run.
 */
public class EXTDisjointTimerQuery {

	public static final int GL_TIME_ELAPSED_EXT = 0x88BF;
	public static final int GL_GPU_DISJOINT_EXT = 0x8FBB;
	public static final int GL_QUERY_RESULT = 0x8866;
	public static final int GL_QUERY_RESULT_AVAILABLE = 0x8867;
	public static final int GL_QUERY_RESULT_EXT = 0x8866;
	public static final int GL_QUERY_RESULT_AVAILABLE_EXT = 0x8867;

	public static int glGenQueriesEXT() {
		return 0;
	}

	public static void glGenQueriesEXT(IntBuffer ids) {
	}

	public static void glBeginQueryEXT(int target, int id) {
	}

	public static void glEndQueryEXT(int target) {
	}

	public static int glGetQueryObjectuiEXT(int id, int pname) {
		return 0;
	}

	public static void glGetQueryObjectuiEXT(int id, int pname, IntBuffer params) {
	}

	public static void glGetQueryObjectiEXT(int id, int pname, IntBuffer params) {
	}

	public static long glGetQueryObjecti64EXT(int id, int pname) {
		return 0L;
	}

	public static void glDeleteQueriesEXT(int id) {
	}

	public static void glDeleteQueriesEXT(IntBuffer ids) {
	}
}
