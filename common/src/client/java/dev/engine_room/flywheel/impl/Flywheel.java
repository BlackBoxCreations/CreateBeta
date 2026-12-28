package dev.engine_room.flywheel.impl;

public final class Flywheel {
	public static final String MOD_ID = "flywheel";
	private static final String VERSION = "1.0.6+create";

	public void onInitializeClient() {
		FlwImpl.init();
	}

	public static String version() {
		return VERSION;
	}
}
