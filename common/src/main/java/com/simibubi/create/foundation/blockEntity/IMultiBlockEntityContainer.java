package com.simibubi.create.foundation.blockEntity;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.foundation.fluid.FluidTank;
import com.simibubi.create.infrastructure.fluids.FluidStack;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

public interface IMultiBlockEntityContainer {

	BlockPos getController();

	@Nullable <T extends BlockEntity & IMultiBlockEntityContainer> T getControllerBE();

	boolean isController();

	void setController(BlockPos pos);

	void removeController(boolean keepContents);

	@Nullable BlockPos getLastKnownPos();

	void preventConnectivityUpdate();

	void notifyMultiUpdated();

	default void setExtraData(@Nullable Object data) {
	}

	@Nullable
	default Object getExtraData() {
		return null;
	}

	@Nullable
	default Object modifyExtraData(@Nullable Object data) {
		return data;
	}

	Direction.Axis getMainConnectionAxis();

	default Direction.Axis getMainAxisOf(BlockEntity be) {
		BlockState state = be.getBlockState();

		Direction.Axis axis;
		if (state.hasProperty(BlockStateProperties.HORIZONTAL_AXIS)) {
			axis = state.getValue(BlockStateProperties.HORIZONTAL_AXIS);
		} else if (state.hasProperty(BlockStateProperties.FACING)) {
			axis = state.getValue(BlockStateProperties.FACING).getAxis();
		} else if (state.hasProperty(BlockStateProperties.HORIZONTAL_FACING)) {
			axis = state.getValue(BlockStateProperties.HORIZONTAL_FACING).getAxis();
		} else {
			axis = Direction.Axis.Y;
		}

		return axis;
	}

	int getMaxLength(Direction.Axis longAxis, int width);

	int getMaxWidth();

	int getHeight();

	void setHeight(int height);

	int getWidth();

	void setWidth(int width);

	interface Inventory extends IMultiBlockEntityContainer {
		default boolean hasInventory() {
			return false;
		}
	}

	interface Fluid extends IMultiBlockEntityContainer {
		default boolean hasTank() {
			return false;
		}

		default int getTankSize(int tank) {
			return 0;
		}

		default void setTankSize(int tank, int blocks) {
		}

		@Nullable
		default FluidTank getTank(int tank) {
			return null;
		}

		default FluidStack getFluid(int tank) {
			return FluidStack.EMPTY;
		}

		default boolean matches(FluidStack stack, FluidStack otherStack) {
			return FluidStack.areFluidsAndComponentsEqual(stack, otherStack);
		}
	}
}
