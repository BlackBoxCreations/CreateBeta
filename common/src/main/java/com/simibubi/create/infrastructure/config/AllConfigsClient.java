package com.simibubi.create.infrastructure.config;

import com.simibubi.create.Create;

import net.createmod.catnip.config.Builder;


public class AllConfigsClient {
	private static CClient client;

	public static CClient client() {
		return client;
	}

	public static void register() {
		client = Builder.create(CClient::new, Create.ID, "client");
	}
}
