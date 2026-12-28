package com.simibubi.create.content.logistics.depot;

import java.util.List;

import com.simibubi.create.AllBlockEntityTypes;
import com.simibubi.create.content.kinetics.belt.transport.TransportedItemStack;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.core.BlockPos;
import net.minecraft.world.Clearable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

public class DepotBlockEntity extends SmartBlockEntity implements Clearable {

	public DepotBehaviour depotBehaviour;

	public DepotBlockEntity(BlockPos pos, BlockState state) {
		super(AllBlockEntityTypes.DEPOT.get(), pos, state);
	}

	@Override
	public void addBehaviours(List<BlockEntityBehaviour<?>> behaviours) {
		behaviours.add(depotBehaviour = new DepotBehaviour(this));
		depotBehaviour.addSubBehaviours(behaviours);
	}

	@Override
	public void clearContent() {
		depotBehaviour.clearContent();
	}

	public ItemStack getHeldItem() {
		return depotBehaviour.getHeldItemStack();
	}

	public void setHeldItem(ItemStack item) {
		TransportedItemStack newStack = new TransportedItemStack(item);
		if (depotBehaviour.heldItem != null) {
			newStack.angle = depotBehaviour.heldItem.angle;
		}
		depotBehaviour.setHeldItem(newStack);
	}

	public void setHeldItem(TransportedItemStack item) {
		depotBehaviour.setHeldItem(item);
	}

	public void removeHeldItem() {
		depotBehaviour.removeHeldItem();
	}
}
