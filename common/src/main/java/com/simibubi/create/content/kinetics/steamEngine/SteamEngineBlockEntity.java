package com.simibubi.create.content.kinetics.steamEngine;

import java.lang.ref.WeakReference;
import java.util.List;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.AllBlockEntityTypes;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllClientHandle;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.contraptions.bearing.WindmillBearingBlockEntity.RotationDirection;
import com.simibubi.create.content.fluids.tank.FluidTankBlockEntity;
import com.simibubi.create.content.kinetics.base.GeneratingKineticBlockEntity;
import com.simibubi.create.content.kinetics.base.IRotate;
import com.simibubi.create.content.kinetics.steamEngine.PoweredShaftBlockEntity;
import com.simibubi.create.foundation.advancement.AllAdvancements;
import com.simibubi.create.foundation.advancement.CreateTrigger;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.ServerScrollOptionBehaviour;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

public class SteamEngineBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

	protected ServerScrollOptionBehaviour<RotationDirection> movementDirection;

	public WeakReference<@Nullable PoweredShaftBlockEntity> target;
	public WeakReference<@Nullable FluidTankBlockEntity> source;

	public float prevAngle;

	public SteamEngineBlockEntity(BlockPos pos, BlockState state) {
		super(AllBlockEntityTypes.STEAM_ENGINE.get(), pos, state);
		source = new WeakReference<>(null);
		target = new WeakReference<>(null);
	}

	@Override
	public void addBehaviours(List<BlockEntityBehaviour<?>> behaviours) {
		movementDirection = new ServerScrollOptionBehaviour<>(RotationDirection.class, this);
		movementDirection.withCallback($ -> onDirectionChanged());
		behaviours.add(movementDirection);
	}

	@Override
	public List<CreateTrigger> getAwardables() {
		return List.of(AllAdvancements.STEAM_ENGINE);
	}

	private void onDirectionChanged() {
	}

	@Override
	public void tick() {
		super.tick();
		FluidTankBlockEntity tank = getTank();
		PoweredShaftBlockEntity shaft = getShaft();

		if (tank == null || shaft == null || !isValid()) {
			if (level.isClientSide()) {
				return;
			}
			if (shaft == null) {
				return;
			}
			if (!shaft.getBlockPos().subtract(worldPosition).equals(shaft.enginePos)) {
				return;
			}
			if (shaft.engineEfficiency == 0) {
				return;
			}
			Direction facing = SteamEngineBlock.getFacing(getBlockState());
			if (level.isLoaded(worldPosition.relative(facing.getOpposite()))) {
				shaft.update(worldPosition, 0, 0);
			}
			return;
		}

		BlockState shaftState = shaft.getBlockState();
		Axis targetAxis = Axis.X;
		if (shaftState.getBlock() instanceof IRotate ir) {
			targetAxis = ir.getRotationAxis(shaftState);
		}
		boolean verticalTarget = targetAxis == Axis.Y;

		BlockState blockState = getBlockState();
		if (!AllBlocks.STEAM_ENGINE.has(blockState)) {
			return;
		}
		Direction facing = SteamEngineBlock.getFacing(blockState);
		if (facing.getAxis() == Axis.Y) {
			facing = blockState.getValue(SteamEngineBlock.FACING);
		}

		float efficiency = Math.clamp(tank.boiler.getEngineEfficiency(tank.getTotalTankSize()), 0, 1);
		if (efficiency > 0) {
			award(AllAdvancements.STEAM_ENGINE);
		}

		int conveyedSpeedLevel =
			efficiency == 0 ? 1 : verticalTarget ? 1 : (int) GeneratingKineticBlockEntity.convertToDirection(1, facing);
		if (targetAxis == Axis.Z) {
			conveyedSpeedLevel *= -1;
		}
		if (movementDirection.get() == RotationDirection.COUNTER_CLOCKWISE) {
			conveyedSpeedLevel *= -1;
		}

		float shaftSpeed = shaft.getTheoreticalSpeed();
		if (shaft.hasSource() && shaftSpeed != 0 && conveyedSpeedLevel != 0 && shaftSpeed > 0 != conveyedSpeedLevel > 0) {
			movementDirection.setValue(1 - movementDirection.get().ordinal());
			conveyedSpeedLevel *= -1;
		}

		shaft.update(worldPosition, conveyedSpeedLevel, efficiency);

		if (!level.isClientSide()) {
			return;
		}

		AllClientHandle.INSTANCE.spawnSteamEngineParticles(this);
	}

	@Override
	public void remove() {
		PoweredShaftBlockEntity shaft = getShaft();
		if (shaft != null) {
			shaft.remove(worldPosition);
		}
		super.remove();
	}

	@Override
	protected AABB createRenderBoundingBox() {
		return super.createRenderBoundingBox().inflate(2);
	}

	@Nullable
	public PoweredShaftBlockEntity getShaft() {
		PoweredShaftBlockEntity shaft = target.get();
		if (shaft == null || shaft.isRemoved() || !shaft.canBePoweredBy(worldPosition)) {
			Direction facing = SteamEngineBlock.getFacing(getBlockState());
			BlockEntity anyShaftAt = level.getBlockEntity(worldPosition.relative(facing, 2));
			if (anyShaftAt instanceof PoweredShaftBlockEntity ps && ps.canBePoweredBy(worldPosition)) {
				target = new WeakReference<>(shaft = ps);
			} else {
				shaft = null;
				target.clear();
			}
		}
		return shaft;
	}

	@Nullable
	public FluidTankBlockEntity getTank() {
		FluidTankBlockEntity tank = source.get();
		if (tank == null || tank.isRemoved()) {
			if (tank != null) {
				source = new WeakReference<>(null);
			}
			Direction facing = SteamEngineBlock.getFacing(getBlockState());
			BlockEntity be = level.getBlockEntity(worldPosition.relative(facing.getOpposite()));
			if (be instanceof FluidTankBlockEntity tankBe) {
				source = new WeakReference<>(tank = tankBe);
			}
		}
		if (tank == null) {
			return null;
		}
		return tank.getControllerBE();
	}

	public boolean isValid() {
		Direction dir = SteamEngineBlock.getConnectedDirection(getBlockState()).getOpposite();

		Level level = getLevel();
		if (level == null) {
			return false;
		}

		return AllBlocks.FLUID_TANK.has(level.getBlockState(getBlockPos().relative(dir)));
	}

	@Override
	public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
		PoweredShaftBlockEntity shaft = getShaft();
		if (shaft == null) {
			return false;
		}
		return shaft.addToEngineTooltip(tooltip, isPlayerSneaking);
	}
}
