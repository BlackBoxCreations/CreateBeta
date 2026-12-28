package com.simibubi.create.content.logistics.packagePort;

import com.simibubi.create.AllMenuTypes;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.animatedContainer.AnimatedContainerBehaviour;
import com.simibubi.create.foundation.gui.menu.MenuBase;
import com.simibubi.create.foundation.gui.menu.MenuSlot;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class PackagePortMenu extends MenuBase<PackagePortBlockEntity> {
	public PackagePortMenu(int id, Inventory inv, PackagePortBlockEntity be) {
		super(AllMenuTypes.PACKAGE_PORT, id, inv, be);
		BlockEntityBehaviour.get(be, AnimatedContainerBehaviour.TYPE).startOpen(player);
	}

	@Override
	public ItemStack quickMoveStack(Player player, int index) {
		Slot slot = slots.get(index);
		if (!slot.hasItem()) {
			return ItemStack.EMPTY;
		}

		ItemStack stack = slot.getItem().copy();
		ItemStack moved = stack.copy();

		int size = contentHolder.inventory.getContainerSize();
		if (index < size) {
			if (!moveItemStackTo(stack, size, slots.size(), true)) {
				return ItemStack.EMPTY;
			}
		} else {
			if (!moveItemStackTo(stack, 0, size, false)) {
				return ItemStack.EMPTY;
			}
		}

		if (stack.isEmpty()) {
			slot.setByPlayer(ItemStack.EMPTY);
		} else {
			slot.setByPlayer(stack.copy());
		}

		return moved;
	}

	@Override
	protected void initAndReadInventory(PackagePortBlockEntity contentHolder) {
	}

	@Override
	protected void addSlots() {
		Container inventory = contentHolder.inventory;
		int x = 27;
		int y = 9;

		for (int row = 0; row < 2; row++) {
			for (int col = 0; col < 9; col++) {
				addSlot(new MenuSlot(inventory, row * 9 + col, x + col * 18, y + row * 18));
			}
		}

		addPlayerSlots(38, 108);
	}

	@Override
	protected void saveData(PackagePortBlockEntity contentHolder) {
	}

	@Override
	public void removed(Player playerIn) {
		super.removed(playerIn);
		if (!playerIn.level().isClientSide()) {
			BlockEntityBehaviour.get(contentHolder, AnimatedContainerBehaviour.TYPE).stopOpen(playerIn);
		}
	}

	@Override
	protected boolean moveItemStackTo(ItemStack stack, int startIndex, int endIndex, boolean reverseDirection) {

		boolean success = false;
		int i = startIndex;
		if (reverseDirection) {
			i = endIndex - 1;
		}

		if (stack.isStackable()) {
			while (!stack.isEmpty()) {
				if (reverseDirection) {
					if (i < startIndex) {
						break;
					}
				} else if (i >= endIndex) {
					break;
				}

				Slot slot = slots.get(i);
				ItemStack stackInSlot = slot.getItem();
				if (!stackInSlot.isEmpty() && ItemStack.isSameItemSameComponents(stack, stackInSlot)) {
					int totalCount = stackInSlot.getCount() + stack.getCount();
					int maxSize = Math.min(slot.getMaxStackSize(), stack.getMaxStackSize());
					if (totalCount <= maxSize) {
						stack.setCount(0);
						slot.setByPlayer(stackInSlot.copyWithCount(totalCount));
						success = true;
					} else if (stackInSlot.getCount() < maxSize) {
						stack.shrink(maxSize - stackInSlot.getCount());
						slot.setByPlayer(stackInSlot.copyWithCount(maxSize));
						success = true;
					}
				}

				if (reverseDirection) {
					--i;
				} else {
					++i;
				}
			}
		}

		if (!stack.isEmpty()) {
			if (reverseDirection) {
				i = endIndex - 1;
			} else {
				i = startIndex;
			}

			while (true) {
				if (reverseDirection) {
					if (i < startIndex) {
						break;
					}
				} else if (i >= endIndex) {
					break;
				}

				Slot slot = slots.get(i);
				ItemStack stackInSlot = slot.getItem();
				if (stackInSlot.isEmpty() && slot.mayPlace(stack)) {
					if (stack.getCount() > slot.getMaxStackSize()) {
						slot.setByPlayer(stack.split(slot.getMaxStackSize()));
					} else {
						slot.setByPlayer(stack.split(stack.getCount()));
					}

					slot.setChanged();
					success = true;
					break;
				}

				if (reverseDirection) {
					--i;
				} else {
					++i;
				}
			}
		}

		return success;
	}
}
