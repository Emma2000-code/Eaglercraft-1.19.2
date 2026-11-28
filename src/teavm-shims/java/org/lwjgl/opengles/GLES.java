package org.lwjgl.opengles;

/** Capability probe used by the optional debug/timer-query paths. */
public class GLES {

	public static final class Capabilities {
		public final boolean GL_KHR_debug = false;
		public final boolean GL_EXT_disjoint_timer_query = false;
		public final boolean GL_OES_vertex_array_object = false;
		public final boolean GL_ANGLE_instanced_arrays = false;
	}

	private static final Capabilities CAPABILITIES = new Capabilities();

	public static Capabilities getCapabilities() {
		return CAPABILITIES;
	}
}
