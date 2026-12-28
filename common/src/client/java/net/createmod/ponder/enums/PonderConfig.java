package net.createmod.ponder.enums;

import static net.createmod.ponder.Ponder.MOD_ID;

import net.createmod.catnip.config.Builder;
import net.createmod.ponder.config.CClient;

public class PonderConfig {
	private static CClient client;

	public static void register() {
		client = Builder.create(CClient::new, MOD_ID, "client", true);
	}

	public static CClient client() {
		return client;
	}

}
