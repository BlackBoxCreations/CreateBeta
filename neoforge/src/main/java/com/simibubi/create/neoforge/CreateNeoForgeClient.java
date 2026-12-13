package com.simibubi.create.neoforge;

import java.util.function.Supplier;

import com.mojang.blaze3d.platform.InputConstants;
import com.simibubi.create.AllClientReloadListeners;
import com.simibubi.create.AllPictureInPictureRenderers;
import com.simibubi.create.Create;
import com.simibubi.create.CreateClient;
import com.simibubi.create.compat.Mods;
import com.simibubi.create.compat.curios.GogglesCurioRenderer;
import com.simibubi.create.content.trains.TrainHUD;
import com.simibubi.create.foundation.KeyInputHandler;
import com.simibubi.create.foundation.events.ClientEvents;
import com.simibubi.create.foundation.events.InputEvents;

import net.minecraft.client.Minecraft;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.render.pip.PictureInPictureRenderer;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.state.gui.pip.PictureInPictureRenderState;
import net.minecraft.resources.Identifier;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.AddClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RegisterHudLayersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RegisterPictureInPictureRenderersEvent;
import net.neoforged.neoforge.client.event.RenderHudLayerEvent;
import net.neoforged.neoforge.client.gui.VanillaHudLayers;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

/**
 * Create's client on NeoForge.
 */
@Mod(value = Create.ID, dist = Dist.CLIENT)
public class CreateNeoForgeClient {
	private static final Identifier TRAIN_HUD = Identifier.fromNamespaceAndPath(Create.ID, "train_hud");

	private boolean initialized;
	private boolean trainHudShown;

	public CreateNeoForgeClient(IEventBus modBus) {
		modBus.addListener(this::clientRegistries);
		modBus.addListener(this::keyMappings);
		modBus.addListener(this::reloadListeners);
		modBus.addListener(this::pictureInPictureRenderers);
		modBus.addListener(this::hudLayers);
		modBus.addListener(this::clientSetup);
		NeoForge.EVENT_BUS.addListener(this::beforeHudLayer);
		NeoForge.EVENT_BUS.addListener(this::keyInput);
		NeoForge.EVENT_BUS.addListener(this::tickPre);
		NeoForge.EVENT_BUS.addListener(this::tick);
		NeoForge.EVENT_BUS.addListener(this::loggingOut);
		NeoForge.EVENT_BUS.addListener(this::loadLevel);
		NeoForge.EVENT_BUS.addListener(this::unloadLevel);
		NeoForge.EVENT_BUS.addListener(this::playerTick);
		NeoForge.EVENT_BUS.addListener(this::entityTick);
		NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, this::entityJoin);
		NeoForge.EVENT_BUS.addListener(this::mouseButton);
		NeoForge.EVENT_BUS.addListener(this::mouseScroll);
		NeoForge.EVENT_BUS.addListener(this::clickInput);
	}

	/**
	 * Fills Create's client registry entries. NeoForge opens every client registry before the first of their
	 * register events, so all of them can be filled at once, the same way Create handles the common registries.
	 */
	private void clientRegistries(RegisterEvent event) {
		if (BuiltInClientRegistries.REGISTRY.containsKey(event.getRegistryKey().identifier())) {
			CreateClient.registerClientContent();
		}
	}

	private void keyInput(InputEvent.Key event) {
		KeyInputHandler.onKey(Minecraft.getInstance(), event.getKeyEvent(), event.getAction() != InputConstants.RELEASE);
	}

	/**
	 * Sets up the client. This is the first client event after every registry is complete, and it comes before the
	 * options load their key bindings, which is the same point Fabric runs client entrypoints at. Create's key
	 * mappings join the options through a mixin, as on Fabric.
	 */
	private void keyMappings(RegisterKeyMappingsEvent event) {
		if (initialized) {
			return;
		}
		initialized = true;
		CreateClient.initialize();
	}

	private void reloadListeners(AddClientReloadListenersEvent event) {
		AllClientReloadListeners.all().forEach(listener -> event.addListener(listener.getId(), listener));
	}

	private void pictureInPictureRenderers(RegisterPictureInPictureRenderersEvent event) {
		AllPictureInPictureRenderers.register(new AllPictureInPictureRenderers.Registrar() {
			@Override
			public <T extends PictureInPictureRenderState> void register(
				Class<T> stateClass,
				Supplier<? extends PictureInPictureRenderer<T>> factory
			) {
				event.register(stateClass, factory::get);
			}
		});
	}

	/**
	 * The train HUD takes the place of the experience bar while driving, drawn where the bar would be.
	 */
	private void hudLayers(RegisterHudLayersEvent event) {
		event.registerBelow(VanillaHudLayers.CONTEXTUAL_INFO_BAR_BACKGROUND, TRAIN_HUD, this::renderTrainHud);
	}

	private void renderTrainHud(GuiGraphicsExtractor graphics) {
		Minecraft minecraft = Minecraft.getInstance();
		trainHudShown = !minecraft.gui.hud.isHidden() && TrainHUD.renderOverlay(minecraft, graphics, graphics.deltaTracker());
	}

	private void beforeHudLayer(RenderHudLayerEvent.Pre event) {
		if (!trainHudShown) {
			return;
		}
		Identifier layer = event.getName();
		if (layer.equals(VanillaHudLayers.CONTEXTUAL_INFO_BAR_BACKGROUND) || layer.equals(VanillaHudLayers.CONTEXTUAL_INFO_BAR)) {
			event.setCanceled(true);
		}
	}

	private void clientSetup(FMLClientSetupEvent event) {
		if (Mods.CURIOS.isLoaded()) {
			event.enqueueWork(GogglesCurioRenderer::register);
		}
	}

	private void tickPre(ClientTickEvent.Pre event) {
		ClientEvents.onTickPre(Minecraft.getInstance());
	}

	private void tick(ClientTickEvent.Post event) {
		ClientEvents.onTick(Minecraft.getInstance());
	}

	private void loggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
		ClientEvents.onLeave();
	}

	/**
	 * Server levels are handled by the common hooks, so only client levels are passed on here.
	 */
	private void loadLevel(LevelEvent.Load event) {
		if (event.getLevel() instanceof ClientLevel level) {
			ClientEvents.onLoadWorld(level);
		}
	}

	private void unloadLevel(LevelEvent.Unload event) {
		if (event.getLevel() instanceof ClientLevel level) {
			ClientEvents.onUnloadWorld(level);
		}
	}

	private void playerTick(PlayerTickEvent.Post event) {
		if (event.getEntity().level().isClientSide()) {
			ClientEvents.onPlayerTick(event.getEntity());
		}
	}

	private void entityTick(EntityTickEvent.Pre event) {
		if (event.getEntity().level() instanceof ClientLevel) {
			ClientEvents.onEntityTick(event.getEntity());
		}
	}

	private void entityJoin(EntityJoinLevelEvent event) {
		if (event.getLevel() instanceof ClientLevel level) {
			ClientEvents.onEntityAdded(event.getEntity(), level);
		}
	}

	private void mouseButton(InputEvent.MouseButton.Pre event) {
		if (InputEvents.onMouseInput(Minecraft.getInstance(), event.getButton(), event.getAction())) {
			event.setCanceled(true);
		}
	}

	private void mouseScroll(InputEvent.MouseScrollingEvent event) {
		if (InputEvents.onMouseScrolled(Minecraft.getInstance(), event.getScrollDeltaY())) {
			event.setCanceled(true);
		}
	}

	private void clickInput(InputEvent.InteractionKeyMappingTriggered event) {
		Minecraft mc = Minecraft.getInstance();
		if (event.isUseItem()) {
			InputEvents.Click click = InputEvents.onUseClick(mc, event.getHand());
			if (click != InputEvents.Click.PASS) {
				event.setCanceled(true);
				event.setSwingHand(click == InputEvents.Click.USED);
			}
		} else if (event.isAttack()) {
			if (InputEvents.onAttackClick(mc)) {
				event.setCanceled(true);
			}
		} else if (event.isPickBlock() && InputEvents.onPickClick(mc)) {
			event.setCanceled(true);
		}
	}
}
