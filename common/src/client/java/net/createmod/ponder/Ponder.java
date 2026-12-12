package net.createmod.ponder;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import net.createmod.catnip.event.ClientResourceReloadListener;
import net.createmod.catnip.lang.LangBuilder;
import net.createmod.catnip.lang.TextMetrics;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.createmod.catnip.render.SuperByteBufferCache;
import net.createmod.ponder.enums.PonderConfig;
import net.createmod.ponder.enums.PonderKeybinds;
import net.createmod.ponder.foundation.element.WorldSectionElementImpl;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

public class Ponder {
	public static final String MOD_ID = "ponder";
	public static final Logger LOGGER = LogUtils.getLogger();
	public static final ClientResourceReloadListener RESOURCE_RELOAD_LISTENER = new ClientResourceReloadListener();

	public static LangBuilder lang() {
		return new LangBuilder(MOD_ID);
	}

	public static Identifier asResource(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	public void onInitializeClient() {
		TextMetrics.install(text -> Minecraft.getInstance().font.width(text),
			() -> Minecraft.getInstance().getLanguageManager().getSelected());
		PonderConfig.register();
		PonderKeybinds.register();
		SuperByteBufferCache cache = SuperByteBufferCache.getInstance();
		cache.registerCompartment(CachedBuffers.GENERIC_BLOCK);
		cache.registerCompartment(CachedBuffers.PARTIAL);
		cache.registerCompartment(CachedBuffers.DIRECTIONAL_PARTIAL);
		cache.registerCompartment(CachedBuffers.DIRECTIONAL_PARTIAL_VERTICAL);
		cache.registerCompartment(CachedBuffers.DIRECTIONAL_PARTIAL_CUSTOM);
		cache.registerCompartment(WorldSectionElementImpl.PONDER_WORLD_SECTION);
		SuperByteBuffer.register();
	}

	public static void invalidateRenderers() {
		SuperByteBufferCache.getInstance().invalidate();
	}
}
