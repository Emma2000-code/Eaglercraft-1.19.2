package net.lax1dude.eaglercraft.v1_8.internal.lwjgl;

import net.lax1dude.eaglercraft.v1_8.internal.PlatformRuntime;

public class MainClass {

	public static void main(String[] args) {
		getPlatformOptionsFromArgs(args);
		PlatformRuntime.create();
		LWJGLEntryPoint.main_(args);
	}

	private static void getPlatformOptionsFromArgs(String[] args) {
		for (int i = 0; i < args.length; ++i) {
			if (args[i].equalsIgnoreCase("gles=200")) {
				PlatformRuntime.requestGL(200);
			} else if (args[i].equalsIgnoreCase("gles=300")) {
				PlatformRuntime.requestGL(300);
			} else if (args[i].equalsIgnoreCase("gles=310")) {
				PlatformRuntime.requestGL(310);
			} else if (args[i].equalsIgnoreCase("disableKHRDebug")) {
				PlatformRuntime.requestDisableKHRDebug(true);
			}
		}
	}

}
