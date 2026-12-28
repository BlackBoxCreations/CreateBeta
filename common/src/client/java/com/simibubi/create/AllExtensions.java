package com.simibubi.create;

import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Set;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllItems;
import com.simibubi.create.content.kinetics.belt.BeltBlock;
import com.simibubi.create.content.kinetics.belt.BeltBlockEntity;
import com.simibubi.create.content.kinetics.waterwheel.WaterWheelStructuralBlock;
import com.simibubi.create.content.trains.track.TrackBlockEntity;
import com.simibubi.create.foundation.block.render.MultiPosDestructionHandler;

import net.minecraft.client.model.HumanoidModel.ArmPose;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;

public class AllExtensions {
	public static final Map<Block, MultiPosDestructionHandler> MULTI_POS = new IdentityHashMap<>();
	public static final Set<Block> BIG_OUTLINE = new HashSet<>();
	public static final Map<Item, ArmPose> ARM_POSE = new IdentityHashMap<>();

	public static void register() {
		MULTI_POS.put(
			AllBlocks.BELT.get(), (level, pos, state, progress) -> {
				BlockEntity blockEntity = level.getBlockEntity(pos);
				if (blockEntity instanceof BeltBlockEntity belt) {
					return new HashSet<>(BeltBlock.getBeltChain(level, belt.getController()));
				}
				return null;
			}
		);
		MULTI_POS.put(
			AllBlocks.WATER_WHEEL_STRUCTURAL.get(), (level, pos, state, progress) -> {
				if (!AllBlocks.WATER_WHEEL_STRUCTURAL.get().stillValid(level, pos, state, false)) {
					return null;
				}
				HashSet<BlockPos> set = new HashSet<>();
				set.add(WaterWheelStructuralBlock.getMaster(level, pos, state));
				return set;
			}
		);
		MULTI_POS.put(
			AllBlocks.TRACK.get(), (level, pos, state, progress) -> {
				BlockEntity blockEntity = level.getBlockEntity(pos);
				if (blockEntity instanceof TrackBlockEntity track) {
					return new HashSet<>(track.getConnections().keySet());
				}
				return null;
			}
		);
		BIG_OUTLINE.add(AllBlocks.CHAIN_CONVEYOR.get());
		BIG_OUTLINE.add(AllBlocks.ANDESITE_DOOR.get());
		BIG_OUTLINE.add(AllBlocks.BRASS_DOOR.get());
		BIG_OUTLINE.add(AllBlocks.COPPER_DOOR.get());
		BIG_OUTLINE.add(AllBlocks.TRAIN_DOOR.get());
		BIG_OUTLINE.add(AllBlocks.FRAMED_GLASS_DOOR.get());
		BIG_OUTLINE.add(AllBlocks.TRACK.get());
		AllBlocks.TABLE_CLOTH.forEach(BIG_OUTLINE::add);
		ARM_POSE.put(AllItems.POTATO_CANNON.get(), ArmPose.CROSSBOW_HOLD);
		ARM_POSE.put(AllItems.WORLDSHAPER.get(), ArmPose.CROSSBOW_HOLD);
	}
}
