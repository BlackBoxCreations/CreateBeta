package com.simibubi.create.content.kinetics.chainConveyor;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;

import com.google.common.cache.Cache;
import com.simibubi.create.content.kinetics.chainConveyor.ChainConveyorBehaviour;
import com.simibubi.create.content.kinetics.chainConveyor.ChainConveyorBlockEntity;
import com.simibubi.create.content.kinetics.chainConveyor.ChainConveyorPackage;
import com.simibubi.create.foundation.utility.TickBasedCache;

import dev.engine_room.flywheel.api.visualization.VisualizationManager;
import net.createmod.catnip.data.WorldAttached;
import net.createmod.catnip.math.AngleHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.Vec3;

public class ChainConveyorClientBehaviour extends ChainConveyorBehaviour {
	private static final int ticksUntilExpired = 30;
	public static final WorldAttached<Cache<Integer, ChainConveyorPackagePhysicsData>> physicsDataCache = new WorldAttached<>(
		$ -> new TickBasedCache<>(ticksUntilExpired, true));

	public static ChainConveyorPackagePhysicsData physicsData(ChainConveyorPackage box, LevelAccessor level) {
		if (box.physicsData == null) {
			try {
				ChainConveyorPackagePhysicsData physicsData = physicsDataCache.get(level)
					.get(box.netId, ChainConveyorPackagePhysicsData::new);
				box.physicsData = physicsData;
				return physicsData;
			} catch (ExecutionException e) {
				e.printStackTrace();
			}
		}
		physicsDataCache.get(level).getIfPresent(box.netId);
		return (ChainConveyorPackagePhysicsData) box.physicsData;
	}

	public ChainConveyorClientBehaviour(ChainConveyorBlockEntity be) {
		super(be);
	}

	@Override
	public void blockEntityTickBoxVisuals() {
		if (!VisualizationManager.supportsVisualization(blockEntity.getLevel())) {
			tickBoxVisuals();
		}
	}

	@Override
	public void tickBoxVisuals() {
		for (ChainConveyorPackage box : blockEntity.getLoopingPackages()) {
			tickBoxVisuals(box);
		}
		for (Map.Entry<BlockPos, List<ChainConveyorPackage>> entry : blockEntity.getTravellingPackages().entrySet()) {
			for (ChainConveyorPackage box : entry.getValue()) {
				tickBoxVisuals(box);
			}
		}
	}

	private void tickBoxVisuals(ChainConveyorPackage box) {
		if (box.worldPosition == null) {
			return;
		}

		ChainConveyorPackagePhysicsData physicsData = physicsData(box, blockEntity.getLevel());
		physicsData.setBE(blockEntity);

		if (!physicsData.shouldTick() && !blockEntity.isVirtual()) {
			return;
		}

		physicsData.prevTargetPos = physicsData.targetPos;
		physicsData.prevPos = physicsData.pos;
		physicsData.prevYaw = physicsData.yaw;
		physicsData.flipped = blockEntity.reversed;

		if (physicsData.pos != null) {
			if (physicsData.pos.distanceToSqr(box.worldPosition) > 1.5f * 1.5f) {
				physicsData.pos = box.worldPosition.add(physicsData.pos.subtract(box.worldPosition).normalize()
					.scale(1.5));
			}
			physicsData.motion = physicsData.motion.add(0, -0.25, 0).scale(0.75)
				.add(box.worldPosition.subtract(physicsData.pos).scale(0.25));
			physicsData.pos = physicsData.pos.add(physicsData.motion);
		}

		physicsData.targetPos = box.worldPosition.subtract(0, 9 / 16.0f, 0);

		if (physicsData.pos == null) {
			physicsData.pos = physicsData.targetPos;
			physicsData.prevPos = physicsData.targetPos;
			physicsData.prevTargetPos = physicsData.targetPos;
		}

		physicsData.yaw = AngleHelper.angleLerp(0.25, physicsData.yaw, box.yaw);
	}

	@Override
	public void initialize() {
		updateChainShapes();
	}

	@Override
	public void updateChainShapes() {
		List<ChainConveyorShape> shapes = new ArrayList<>();
		shapes.add(new ChainConveyorShape.ChainConveyorBB(Vec3.atBottomCenterOf(BlockPos.ZERO)));
		BlockPos pos = blockEntity.getBlockPos();
		if (!blockEntity.connections.isEmpty()) {
			if (blockEntity.connectionStats == null) {
				blockEntity.prepareStats();
			}
			for (BlockPos target : blockEntity.connections) {
				ChainConveyorBlockEntity.ConnectionStats stats = blockEntity.connectionStats.get(target);
				if (stats == null) {
					continue;
				}
				Vec3 localStart = stats.start().subtract(Vec3.atLowerCornerOf(pos));
				Vec3 localEnd = stats.end().subtract(Vec3.atLowerCornerOf(pos));
				shapes.add(new ChainConveyorShape.ChainConveyorOBB(target, localStart, localEnd));
			}
		}
		ChainConveyorInteractionHandler.loadedChains.get(blockEntity.getLevel()).put(pos, shapes);
	}

	@Override
	public void invalidate() {
		ChainConveyorInteractionHandler.loadedChains.get(blockEntity.getLevel()).invalidate(blockEntity.getBlockPos());
	}
}
