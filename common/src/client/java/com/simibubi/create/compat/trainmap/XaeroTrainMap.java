package com.simibubi.create.compat.trainmap;

import java.util.List;

import org.joml.Matrix3x2fStack;
import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.platform.Window;
import com.simibubi.create.Create;
import com.simibubi.create.foundation.gui.RemovedGuiUtils;
import com.simibubi.create.foundation.utility.CreateLang;
import com.simibubi.create.infrastructure.config.AllConfigsClient;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import xaero.lib.client.gui.ScreenBase;
import xaero.map.MapProcessor;
import xaero.map.gui.GuiMap;
import xaero.map.world.MapDimension;
import xaero.map.world.MapWorld;

/**
 * Draws the train map on top of Xaero's World Map and handles its toggle widget.
 */
public class XaeroTrainMap {
	private static boolean requesting;
	private static @Nullable ResourceKey<Level> renderedDimension;
	private static boolean encounteredException = false;
	private static @Nullable GuiMap cameraMap;
	private static double cameraX;
	private static double cameraZ;
	private static double cameraScale;

	public static void tick() {
		if (!AllConfigsClient.client().showTrainMapOverlay.get() || !isMapOpen(Minecraft.getInstance().gui.screen())) {
			if (requesting) {
				TrainMapSyncClient.stopRequesting();
			}
			requesting = false;
			return;
		}
		TrainMapManager.tick();
		requesting = true;
		TrainMapSyncClient.requestData();
	}

	/**
	 * Called before a mouse press reaches the open screen.
	 *
	 * @return true when the press hit the toggle widget on the world map and should go no further
	 */
	public static boolean mouseClick() {
		if (encounteredException) {
			return false;
		}
		Minecraft mc = Minecraft.getInstance();
		try {
			if (!(mc.gui.screen() instanceof GuiMap)) {
				return false;
			}
		} catch (Throwable e) {
			Create.LOGGER.error("Failed to handle mouseClick for Xaero's World Map train map integration:", e);
			encounteredException = true;
			return false;
		}
		Window window = mc.getWindow();
		double mX = mc.mouseHandler.getScaledXPos(window);
		double mY = mc.mouseHandler.getScaledYPos(window);
		return TrainMapManager.handleToggleWidgetClick(Mth.floor(mX), Mth.floor(mY), 3, 30);
	}

	/**
	 * Remembers where the world map is looking this frame, as Xaero passes it to its own map elements.
	 */
	public static void captureCamera(GuiMap map, double x, double z, double scale) {
		cameraMap = map;
		cameraX = x;
		cameraZ = z;
		cameraScale = scale;
	}

	/**
	 * Called once per frame while the world map draws its UI; the calling mixin catches anything thrown here.
	 */
	public static void onRender(GuiGraphicsExtractor graphics, int mX, int mY) {
		if (!(Minecraft.getInstance().gui.screen() instanceof GuiMap screen)) {
			return;
		}
		if (cameraMap != screen) {
			renderToggleWidgetAndTooltip(graphics, screen, mX, mY);
			return;
		}
		cameraMap = null;
		double x = cameraX;
		double z = cameraZ;
		double mapScale = cameraScale;
		renderedDimension = getShownDimension(screen);

		if (!AllConfigsClient.client().showTrainMapOverlay.get()) {
			renderToggleWidgetAndTooltip(graphics, screen, mX, mY);
			return;
		}

		Minecraft mc = Minecraft.getInstance();
		Window window = mc.getWindow();

		double guiScale = (double) window.getScreenWidth() / window.getGuiScaledWidth();
		double interfaceScale = (double) window.getWidth() / window.getScreenWidth();
		double scale = mapScale / guiScale / interfaceScale;

		Matrix3x2fStack pose = graphics.pose();
		pose.pushMatrix();

		pose.translate(screen.width / 2.0f, screen.height / 2.0f);
		pose.scale((float) scale, (float) scale);
		pose.translate((float) -x, (float) -z);

		float mouseX = mX - screen.width / 2.0f;
		float mouseY = mY - screen.height / 2.0f;
		mouseX /= (float) scale;
		mouseY /= (float) scale;
		mouseX += (float) x;
		mouseY += (float) z;

		Rect2i bounds = new Rect2i(
			Mth.floor(-screen.width / 2.0f / scale + x),
			Mth.floor(-screen.height / 2.0f / scale + z),
			Mth.floor(screen.width / scale),
			Mth.floor(screen.height / scale)
		);

		@Nullable List<FormattedText> tooltip = TrainMapManager.renderAndPick(
			graphics,
			Mth.floor(mouseX),
			Mth.floor(mouseY),
			false,
			bounds
		);

		pose.popMatrix();

		if (!renderToggleWidgetAndTooltip(graphics, screen, mX, mY) && tooltip != null) {
			RemovedGuiUtils.drawHoveringText(graphics, tooltip, mX, mY, screen.width, screen.height, 256, mc.font);
		}
	}

	private static @Nullable ResourceKey<Level> getShownDimension(GuiMap screen) {
		MapProcessor processor = screen.getMapProcessor();
		if (processor == null) {
			return null;
		}
		MapWorld world = processor.getMapWorld();
		if (world == null) {
			return null;
		}
		MapDimension dimension = world.getCurrentDimension();
		if (dimension == null) {
			return null;
		}
		return dimension.getDimId();
	}

	private static boolean renderToggleWidgetAndTooltip(GuiGraphicsExtractor graphics, GuiMap screen, int mouseX, int mouseY) {
		TrainMapManager.renderToggleWidget(graphics, 3, 30);
		if (!TrainMapManager.isToggleWidgetHovered(mouseX, mouseY, 3, 30)) {
			return false;
		}

		RemovedGuiUtils.drawHoveringText(
			graphics,
			List.of(CreateLang.translate("train_map.toggle").component()),
			mouseX,
			mouseY + 20,
			screen.width,
			screen.height,
			256,
			Minecraft.getInstance().font
		);
		return true;
	}

	public static @Nullable ResourceKey<Level> getRenderedDimension() {
		return renderedDimension;
	}

	public static boolean isMapOpen(@Nullable Screen screen) {
		if (encounteredException) {
			return false;
		}

		try {
			return screen instanceof ScreenBase screenBase && (screenBase instanceof GuiMap || screenBase.parent instanceof GuiMap);
		} catch (Throwable e) {
			Create.LOGGER.error("Failed to check if Xaero's World Map was open for train map integration:", e);
			encounteredException = true;
			return false;
		}
	}
}
