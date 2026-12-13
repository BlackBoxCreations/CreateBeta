package com.simibubi.create.content.equipment.goggles;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.joml.Matrix3x2fStack;
import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.platform.Window;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllItems;
import com.simibubi.create.api.equipment.goggles.IHaveCustomOverlayIcon;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.api.equipment.goggles.IHaveHoveringInformation;
import com.simibubi.create.api.equipment.goggles.IProxyHoveringInformation;
import com.simibubi.create.compat.Mods;
import com.simibubi.create.content.contraptions.IDisplayAssemblyExceptions;
import com.simibubi.create.content.contraptions.piston.MechanicalPistonBlock;
import com.simibubi.create.content.contraptions.piston.PistonExtensionPoleBlock;
import com.simibubi.create.content.equipment.goggles.GogglesItem;
import com.simibubi.create.content.trains.entity.TrainRelocatorClient;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueBox;
import com.simibubi.create.foundation.blockEntity.behaviour.tooltip.TooltipBehaviour;
import com.simibubi.create.foundation.gui.RemovedGuiUtils;
import com.simibubi.create.foundation.utility.CreateLang;
import com.simibubi.create.infrastructure.config.AllConfigsClient;
import com.simibubi.create.infrastructure.config.CClient;

import net.createmod.catnip.data.Iterate;
import net.createmod.catnip.gui.element.BoxElement;
import net.createmod.catnip.outliner.Outline;
import net.createmod.catnip.outliner.Outliner;
import net.createmod.catnip.outliner.Outliner.OutlineEntry;
import net.createmod.catnip.theme.Color;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

public class GoggleOverlayRenderer {

	private static final Map<Object, OutlineEntry> outlines = Outliner.getInstance().getOutlines();

	public static int hoverTicks;
	public static @Nullable BlockPos lastHovered;

	public static void renderOverlay(Minecraft mc, GuiGraphicsExtractor guiGraphics, DeltaTracker deltaTracker) {
		HitResult objectMouseOver = mc.hitResult;
		if (!(objectMouseOver instanceof BlockHitResult result)) {
			lastHovered = null;
			hoverTicks = 0;
			return;
		}

		for (OutlineEntry entry : outlines.values()) {
			if (!entry.isAlive()) {
				continue;
			}
			Outline outline = entry.getOutline();
			if (outline instanceof ValueBox && !((ValueBox) outline).isPassive) {
				return;
			}
		}

		ClientLevel world = mc.level;
		BlockPos pos = result.getBlockPos();

		int prevHoverTicks = hoverTicks;
		hoverTicks++;
		lastHovered = pos;

		pos = proxiedOverlayPosition(world, pos);

		Object be = goggleSource(world, pos);
		boolean wearingGoggles = GogglesItem.isWearingGoggles(mc.player);

		boolean isShifting = mc.player.isShiftKeyDown();

		boolean hasGoggleInformation = be instanceof IHaveGoggleInformation;
		boolean hasHoveringInformation = be instanceof IHaveHoveringInformation;

		boolean goggleAddedInformation = false;
		boolean hoverAddedInformation = false;

		ItemStack item = AllItems.GOGGLES.asStack();
		List<Component> tooltip = new ArrayList<>();

		if (be instanceof IHaveCustomOverlayIcon customOverlayIcon) {
			item = customOverlayIcon.getIcon(isShifting);
		}

		if (hasGoggleInformation && wearingGoggles) {
			IHaveGoggleInformation gte = (IHaveGoggleInformation) be;
			goggleAddedInformation = gte.addToGoggleTooltip(tooltip, isShifting);
		}

		if (hasHoveringInformation) {
			if (!tooltip.isEmpty()) {
				tooltip.add(CommonComponents.EMPTY);
			}
			IHaveHoveringInformation hte = (IHaveHoveringInformation) be;
			hoverAddedInformation = hte.addToTooltip(tooltip, isShifting);

			if (goggleAddedInformation && !hoverAddedInformation) {
				tooltip.removeLast();
			}
		}

		if (be instanceof IDisplayAssemblyExceptions) {
			boolean exceptionAdded = ((IDisplayAssemblyExceptions) be).addExceptionToTooltip(tooltip);
			if (exceptionAdded) {
				hasHoveringInformation = true;
				hoverAddedInformation = true;
			}
		}

		if (!hasHoveringInformation) {
			if (hasHoveringInformation = hoverAddedInformation = TrainRelocatorClient.addToTooltip(tooltip)) {
				hoverTicks = prevHoverTicks + 1;
			}
		}

		if (hasGoggleInformation && !goggleAddedInformation && hasHoveringInformation && !hoverAddedInformation) {
			hoverTicks = 0;
			return;
		}

		BlockState state = world.getBlockState(pos);
		if (wearingGoggles && AllBlocks.PISTON_EXTENSION_POLE.has(state)) {
			Direction[] directions = Iterate.directionsInAxis(state.getValue(PistonExtensionPoleBlock.FACING)
				.getAxis());
			int poles = 1;
			boolean pistonFound = false;
			for (Direction dir : directions) {
				int attachedPoles = PistonExtensionPoleBlock.PlacementHelper.get().attachedPoles(world, pos, dir);
				poles += attachedPoles;
				pistonFound |= world.getBlockState(pos.relative(dir, attachedPoles + 1))
					.getBlock() instanceof MechanicalPistonBlock;
			}

			if (!pistonFound) {
				hoverTicks = 0;
				return;
			}
			if (!tooltip.isEmpty()) {
				tooltip.add(CommonComponents.EMPTY);
			}

			CreateLang.translate("gui.goggles.pole_length").text(" " + poles).forGoggles(tooltip);
		}

		if (tooltip.isEmpty()) {
			hoverTicks = 0;
			return;
		}

		Matrix3x2fStack poseStack = guiGraphics.pose();
		poseStack.pushMatrix();

		int tooltipTextWidth = 0;
		for (FormattedText textLine : tooltip) {
			int textLineWidth = mc.font.width(textLine);
			if (textLineWidth > tooltipTextWidth) {
				tooltipTextWidth = textLineWidth;
			}
		}

		int tooltipHeight = 8;
		if (tooltip.size() > 1) {
			tooltipHeight += 2;
			tooltipHeight += (tooltip.size() - 1) * 10;
		}

		int width = guiGraphics.guiWidth();
		int height = guiGraphics.guiHeight();

		CClient cfg = AllConfigsClient.client();
		int posX = width / 2 + cfg.overlayOffsetX.get();
		int posY = height / 2 + cfg.overlayOffsetY.get();

		posX = Math.min(posX, width - tooltipTextWidth - 20);
		posY = Math.min(posY, height - tooltipHeight - 20);

		float fade = Math.clamp((hoverTicks + deltaTracker.getGameTimeDeltaPartialTick(false)) / 24.0f, 0, 1);
		Boolean useCustom = cfg.overlayCustomColor.get();
		Color colorBackground = useCustom ? new Color(cfg.overlayBackgroundColor.get()) :
			BoxElement.COLOR_VANILLA_BACKGROUND.scaleAlpha(0.75f);
		Color colorBorderTop =
			useCustom ? new Color(cfg.overlayBorderColorTop.get()) : BoxElement.COLOR_VANILLA_BORDER.getFirst().copy();
		Color colorBorderBot =
			useCustom ? new Color(cfg.overlayBorderColorBot.get()) : BoxElement.COLOR_VANILLA_BORDER.getSecond().copy();

		if (fade < 1) {
			poseStack.translate((float) (Math.pow(1 - fade, 3) * Math.signum(cfg.overlayOffsetX.get() + 0.5f) * 8), 0);
			colorBackground.scaleAlpha(fade);
			colorBorderTop.scaleAlpha(fade);
			colorBorderBot.scaleAlpha(fade);
		}

		if (!Mods.MODERNUI.isLoaded()) {
			RemovedGuiUtils.drawHoveringText(
				guiGraphics,
				tooltip,
				posX,
				posY,
				width,
				height,
				-1,
				colorBackground.getRGB(),
				colorBorderTop.getRGB(),
				colorBorderBot.getRGB(),
				mc.font
			);
			guiGraphics.item(item, posX + 10, posY - 16);

			poseStack.popMatrix();

			return;
		}

		MouseHandler mouseHandler = mc.mouseHandler;
		Window window = mc.getWindow();
		double guiScale = window.getGuiScale();
		double cursorX = mouseHandler.xpos;
		double cursorY = mouseHandler.ypos;
		mouseHandler.xpos = Math.round(cursorX / guiScale) * guiScale;
		mouseHandler.ypos = Math.round(cursorY / guiScale) * guiScale;

		RemovedGuiUtils.drawHoveringText(
			guiGraphics,
			tooltip,
			posX,
			posY,
			width,
			height,
			-1,
			colorBackground.getRGB(),
			colorBorderTop.getRGB(),
			colorBorderBot.getRGB(),
			mc.font
		);

		guiGraphics.item(item, posX + 10, posY - 16);

		mouseHandler.xpos = cursorX;
		mouseHandler.ypos = cursorY;
		poseStack.popMatrix();

	}

	/**
	 * What answers the goggle overlay for a block: its client tooltip behaviour when one is registered, otherwise the
	 * block entity itself, which may implement the goggle interfaces directly.
	 */
	public static @Nullable Object goggleSource(Level level, BlockPos pos) {
		TooltipBehaviour<?> behaviour = BlockEntityBehaviour.get(level, pos, TooltipBehaviour.TYPE);
		return behaviour != null ? behaviour : level.getBlockEntity(pos);
	}

	public static BlockPos proxiedOverlayPosition(Level level, BlockPos pos) {
		BlockState targetedState = level.getBlockState(pos);
		if (targetedState.getBlock() instanceof IProxyHoveringInformation proxy) {
			return proxy.getInformationSource(level, pos, targetedState);
		}
		return pos;
	}

}
