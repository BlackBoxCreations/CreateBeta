package com.simibubi.create.foundation.blockEntity.behaviour.inventory;

import java.util.function.Predicate;

import org.jspecify.annotations.Nullable;

import com.google.common.base.Predicates;
import com.simibubi.create.api.packager.InventoryIdentifier;
import com.simibubi.create.content.logistics.packager.IdentifiedInventory;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BehaviourType;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.ServerFilteringBehaviour;
import com.simibubi.create.foundation.item.ItemHelper;
import com.simibubi.create.foundation.item.ItemHelper.ExtractionCountMode;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

public class InvManipulationBehaviour extends CapManipulationBehaviourBase<Container, InvManipulationBehaviour> {

	public static final BehaviourType<InvManipulationBehaviour>

		TYPE = new BehaviourType<>(), EXTRACT = new BehaviourType<>(), INSERT = new BehaviourType<>();

	private final BehaviourType<InvManipulationBehaviour> behaviourType;

	public static InvManipulationBehaviour forExtraction(SmartBlockEntity be, InterfaceProvider target) {
		return new InvManipulationBehaviour(EXTRACT, be, target);
	}

	public static InvManipulationBehaviour forInsertion(SmartBlockEntity be, InterfaceProvider target) {
		return new InvManipulationBehaviour(INSERT, be, target);
	}

	public InvManipulationBehaviour(SmartBlockEntity be, InterfaceProvider target) {
		this(TYPE, be, target);
	}

	private InvManipulationBehaviour(
		BehaviourType<InvManipulationBehaviour> type,
		SmartBlockEntity be,
		InterfaceProvider target
	) {
		super(be, target);
		behaviourType = type;
	}

	@Nullable
	public IdentifiedInventory getIdentifiedInventory() {
		Container inventory = getInventory();
		if (inventory == null) {
			return null;
		}

		InventoryIdentifier identifier = InventoryIdentifier.get(getWorld(), getTarget().getOpposite());
		return new IdentifiedInventory(identifier, inventory);
	}

	@Override
	@Nullable
	protected Container getCapability(
		Level world,
		BlockPos pos,
		@Nullable BlockEntity blockEntity,
		@Nullable Direction side
	) {
		return ItemHelper.getInventory(world, pos, null, blockEntity, side);
	}

	public ItemStack extract() {
		return extract(getModeFromFilter(), getAmountFromFilter());
	}

	public ItemStack extract(ExtractionCountMode mode, int amount) {
		return extract(mode, amount, Predicates.alwaysTrue());
	}

	public ItemStack extract(ExtractionCountMode mode, int amount, Predicate<ItemStack> filter) {
		boolean shouldSimulate = simulateNext;
		simulateNext = false;

		if (getWorld().isClientSide()) {
			return ItemStack.EMPTY;
		}
		Container inventory = targetCapability;
		if (inventory == null) {
			return ItemStack.EMPTY;
		}
		Direction face = targetFace;

		Predicate<ItemStack> test = getFilterTest(filter);
		ItemStack extract;
		if (mode == ExtractionCountMode.UPTO) {
			extract = inventory.count(test, amount, face);
		} else {
			extract = inventory.preciseCount(test, amount, face);
		}
		int count = extract.getCount();
		if (count == 0) {
			return extract;
		}
		int maxCount = extract.getMaxStackSize();
		if (count > maxCount) {
			extract.setCount(maxCount);
		}
		if (shouldSimulate) {
			return extract;
		}
		if (mode == ExtractionCountMode.UPTO) {
			count = inventory.extract(extract, face);
			extract.setCount(count);
			return extract;
		}
		if (inventory.preciseExtract(extract, face)) {
			return extract;
		}
		return ItemStack.EMPTY;
	}

	public ItemStack insert(ItemStack stack) {
		boolean shouldSimulate = simulateNext;
		simulateNext = false;
		Container inventory = targetCapability;
		if (inventory == null) {
			return stack;
		}
		Direction face = targetFace;
		int insert;
		if (shouldSimulate) {
			insert = inventory.countSpace(stack, face);
		} else {
			insert = inventory.insertExist(stack, face);
		}
		int count = stack.getCount();
		if (insert == count) {
			return ItemStack.EMPTY;
		}
		if (insert == 0) {
			return stack;
		}
		return stack.copyWithCount(count - insert);
	}

	protected Predicate<ItemStack> getFilterTest(Predicate<ItemStack> customFilter) {
		Predicate<ItemStack> test = customFilter;
		ServerFilteringBehaviour filter = blockEntity.getBehaviour(ServerFilteringBehaviour.TYPE);
		if (filter != null) {
			test = customFilter.and(filter::test);
		}
		return test;
	}

	@Override
	public BehaviourType<?> getType() {
		return behaviourType;
	}

}