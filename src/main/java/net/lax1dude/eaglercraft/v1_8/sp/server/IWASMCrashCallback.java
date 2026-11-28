package net.lax1dude.eaglercraft.v1_8.sp.server;

@FunctionalInterface
public interface IWASMCrashCallback {
	void onCrash(String crashReport, boolean terminated);
}
