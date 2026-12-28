package com.simibubi.create.compat.rei;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import com.simibubi.create.content.equipment.blueprint.BlueprintScreen;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelSetItemScreen;
import com.simibubi.create.content.logistics.filter.AbstractFilterScreen;
import com.simibubi.create.content.logistics.filter.AttributeFilterScreen;
import com.simibubi.create.content.logistics.redstoneRequester.RedstoneRequesterScreen;
import com.simibubi.create.content.redstone.link.controller.LinkedControllerScreen;
import com.simibubi.create.content.trains.schedule.ScheduleScreen;
import com.simibubi.create.foundation.gui.menu.AbstractSimiContainerScreen;
import com.simibubi.create.foundation.gui.menu.GhostItemMenu;
import com.simibubi.create.foundation.gui.menu.GhostItemSubmitPacket;

import me.shedaniel.math.Point;
import me.shedaniel.rei.api.client.gui.drag.DraggableStack;
import me.shedaniel.rei.api.client.gui.drag.DraggableStackVisitor;
import me.shedaniel.rei.api.client.gui.drag.DraggedAcceptorResult;
import me.shedaniel.rei.api.client.gui.drag.DraggingContext;
import net.createmod.catnip.platform.CatnipServices;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class GhostIngredientHandler<T extends GhostItemMenu<?>> implements DraggableStackVisitor<AbstractSimiContainerScreen<T>> {
	@Override
	public DraggedAcceptorResult acceptDraggedStack(
		DraggingContext<AbstractSimiContainerScreen<T>> context,
		DraggableStack stack
	) {
		Stream<BoundsProvider> bounds = getDraggableAcceptingBounds(context, stack);
		Point cursor = context.getCurrentPosition();
		if (cursor != null) {
			int x = cursor.getX();
			int y = cursor.getY();
			Optional<BoundsProvider> target = bounds.filter(b -> {
				AABB box = b.bounds().bounds();
				double minX = box.minX;
				double minY = box.minY;
				double maxX = box.maxX;
				double maxY = box.maxY;
				return x >= minX && x <= maxX && y >= minY && y <= maxY && b instanceof GhostTarget;
			}).findFirst();
			if (target.isPresent() && target.get() instanceof GhostTarget<?> ghost) {
				Object held = stack.getStack().getValue();
				if (held instanceof ItemStack item) {
					ghost.accept(item);
					return DraggedAcceptorResult.CONSUMED;
				}
			}
		}
		return DraggableStackVisitor.super.acceptDraggedStack(context, stack);
	}

	@Override
	public Stream<BoundsProvider> getDraggableAcceptingBounds(
		DraggingContext<AbstractSimiContainerScreen<T>> context,
		DraggableStack stack
	) {
		List<BoundsProvider> targets = new ArrayList<>();
		AbstractSimiContainerScreen<T> gui = context.getScreen();

		if (stack.getStack().getValue() instanceof ItemStack) {
			List<Slot> slots = gui.getMenu().slots;
			if (gui instanceof AttributeFilterScreen) {
				if (slots.get(36).isActive()) {
					targets.add(new GhostTarget<>(gui, 0, true));
				}
			} else {
				for (int i = 36; i < slots.size(); i++) {
					if (slots.get(i).isActive()) {
						targets.add(new GhostTarget<>(gui, i - 36, false));
					}
				}
			}
		}
		return targets.stream();
	}

	@Override
	public <R extends Screen> boolean isHandingScreen(R screen) {
		return screen instanceof AbstractFilterScreen || screen instanceof BlueprintScreen || screen instanceof LinkedControllerScreen || screen instanceof ScheduleScreen || screen instanceof RedstoneRequesterScreen || screen instanceof FactoryPanelSetItemScreen;
	}

	private static class GhostTarget<T extends GhostItemMenu<?>> implements BoundsProvider {

		private final VoxelShape area;
		private final AbstractSimiContainerScreen<T> gui;
		private final int slotIndex;
		private final boolean isAttributeFilter;

		public GhostTarget(AbstractSimiContainerScreen<T> gui, int slotIndex, boolean isAttributeFilter) {
			this.gui = gui;
			this.slotIndex = slotIndex;
			this.isAttributeFilter = isAttributeFilter;
			Slot slot = gui.getMenu().slots.get(slotIndex + 36);
			int minX = gui.getGuiLeft() + slot.x;
			int minY = gui.getGuiTop() + slot.y;
			this.area = Shapes.create(minX, minY, 0, minX + 16, minY + 16, 0.1);
		}

		public void accept(ItemStack ingredient) {
			ItemStack stack = ingredient.copy();
			stack.setCount(1);
			gui.getMenu().ghostInventory.setItem(slotIndex, stack);

			if (isAttributeFilter) {
				return;
			}

			LocalPlayer player = Minecraft.getInstance().player;
			if (player != null) {
				CatnipServices.NETWORK.sendToServer(new GhostItemSubmitPacket(stack, slotIndex));
			}
		}

		@Override
		public VoxelShape bounds() {
			return area;
		}
	}
}
