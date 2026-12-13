package com.simibubi.create;

import com.simibubi.create.content.contraptions.glue.SuperGlueSelectionHandler;
import com.simibubi.create.content.equipment.bell.SoulPulseEffectHandler;
import com.simibubi.create.content.equipment.potatoCannon.PotatoCannonRenderHandler;
import com.simibubi.create.content.equipment.zapper.ZapperRenderHandler;
import com.simibubi.create.content.schematics.client.ClientSchematicLoader;
import com.simibubi.create.content.schematics.client.SchematicAndQuillHandler;
import com.simibubi.create.content.schematics.client.SchematicHandler;
import com.simibubi.create.content.trains.GlobalRailwayManager;
import com.simibubi.create.foundation.ClientResourceReloadListener;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueSettingsClient;
import com.simibubi.create.foundation.ponder.CreatePonderPlugin;
import com.simibubi.create.infrastructure.config.AllConfigsClient;

import dev.engine_room.flywheel.impl.DebugEntryFlw;
import dev.engine_room.flywheel.impl.Flywheel;
import dev.engine_room.vanillin.Vanillin;
import net.createmod.catnip.render.SuperByteBufferCache;
import net.createmod.ponder.Ponder;
import net.createmod.ponder.foundation.PonderIndex;
import net.minecraft.resources.Identifier;

public class CreateClient {
	public static SoulPulseEffectHandler SOUL_PULSE_EFFECT_HANDLER;
	public static ValueSettingsClient VALUE_SETTINGS_HANDLER;
	public static SuperGlueSelectionHandler GLUE_HANDLER;
	public static GlobalRailwayManager RAILWAYS;
	public static PotatoCannonRenderHandler POTATO_CANNON_RENDER_HANDLER;
	public static ClientSchematicLoader SCHEMATIC_SENDER;
	public static SchematicHandler SCHEMATIC_HANDLER;
	public static SchematicAndQuillHandler SCHEMATIC_AND_QUILL_HANDLER;
	public static ZapperRenderHandler ZAPPER_RENDER_HANDLER;
	public static ClientResourceReloadListener RESOURCE_RELOAD_LISTENER;
	private static boolean clientContentRegistered;

	/**
	 * Fills the client registries: renderers, particles, item model codecs and the debug entry. Minecraft 26.4
	 * closes these before mods get their usual client setup, so each loader calls this from its own registry hook.
	 * Safe to call more than once.
	 */
	public static void registerClientContent() {
		if (clientContentRegistered) {
			return;
		}
		clientContentRegistered = true;
		AllModels.registerCodecs();
		AllEntityRenders.register();
		AllBlockEntityRenders.register();
		AllParticleTypesClient.register();
		DebugEntryFlw.register();
	}

	public static void initialize() {
		new Flywheel().onInitializeClient();
		new Ponder().onInitializeClient();
		new Vanillin().onInitializeClient();
		SOUL_PULSE_EFFECT_HANDLER = new SoulPulseEffectHandler();
		VALUE_SETTINGS_HANDLER = new ValueSettingsClient();
		GLUE_HANDLER = new SuperGlueSelectionHandler();
		RAILWAYS = new GlobalRailwayManager();
		POTATO_CANNON_RENDER_HANDLER = new PotatoCannonRenderHandler();
		SCHEMATIC_SENDER = new ClientSchematicLoader();
		SCHEMATIC_HANDLER = new SchematicHandler();
		SCHEMATIC_AND_QUILL_HANDLER = new SchematicAndQuillHandler();
		ZAPPER_RENDER_HANDLER = new ZapperRenderHandler();
		RESOURCE_RELOAD_LISTENER = new ClientResourceReloadListener();
		AllConfigsClient.register();
		AllFluidConfigs.register();
		AllHandleClient.register();
		AllKeys.register();
		AllCasings.register();
		AllCTBehaviours.register();
		AllModels.register();
		AllPartialModels.register();
		AllBlockEntityBehaviours.register();
		AllEntityBehaviours.register();
		AllItemTooltips.register();
		AllBufferCaches.register(SuperByteBufferCache.getInstance());
		AllExtensions.register();
		AllMovementRenders.register();
		AllDisplaySourceRenders.register();
		AllTrackMaterialModels.register();
		AllTrackRenders.register();
		AllBogeyStyleRenders.register();
		AllTrainIcons.register();
		AllScheduleRenders.register();
		AllMenuScreens.register();
		AllPotatoProjectileTransforms.register();
		PonderIndex.addPlugin(new CreatePonderPlugin());
	}

	public static Identifier asResource(String path) {
		return Identifier.fromNamespaceAndPath(Create.ID, path);
	}

	public static void invalidateRenderers() {
		SCHEMATIC_HANDLER.updateRenderers();
	}
}
