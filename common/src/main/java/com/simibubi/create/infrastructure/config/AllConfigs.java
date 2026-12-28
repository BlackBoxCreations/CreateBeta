package com.simibubi.create.infrastructure.config;

import com.simibubi.create.Create;
import com.simibubi.create.api.stress.BlockStressValues;
import com.simibubi.create.foundation.utility.CreateResourceReloader;
import com.simibubi.create.infrastructure.packet.s2c.ServerConfigPacket;

import net.createmod.catnip.config.Builder;
import net.createmod.catnip.config.ConfigRegistry;
import net.minecraft.server.packs.resources.ResourceManager;


public class AllConfigs {
	private static CCommon common;
	private static CServer server;

	public static final CreateResourceReloader LISTENER = new ReloadListener();

	public static CCommon common() {
		return common;
	}

	public static CClient client() {
		return AllConfigsClient.client();
	}

	public static CServer server() {
		return server;
	}

	public static void register() {
		common = Builder.create(CCommon::new, Create.ID, "common");
		server = Builder.create(CServer::new, Create.ID, "server");

		CStress stress = server().kinetics.stressValues;
		BlockStressValues.IMPACTS.registerProvider(stress::getImpact);
		BlockStressValues.CAPACITIES.registerProvider(stress::getCapacity);
	}

	private static class ReloadListener extends CreateResourceReloader {
		public ReloadListener() {
			super("config");
		}

		@Override
		public void onResourceManagerReload(ResourceManager manager) {
			ServerConfigPacket.CACHE = null;
			ConfigRegistry.forEach(ConfigRegistry.SERVER, (modId, builder) -> builder.reload(null));
		}
	}
}
