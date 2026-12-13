package com.simibubi.create.content.contraptions.mounted;

import java.util.List;

import com.mojang.serialization.MapCodec;
import com.simibubi.create.Create;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.BaseRailBlock;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.RailShape;
import net.minecraft.world.phys.Vec3;

/**
 * Lets dispensers place minecart contraptions onto rails in front of them, the way they place plain minecarts.
 */
public class MinecartContraptionDispenseBehavior implements DispenseBehavior {
	public static final MinecartContraptionDispenseBehavior INSTANCE = new MinecartContraptionDispenseBehavior();
	public static final MapCodec<MinecartContraptionDispenseBehavior> MAP_CODEC = MapCodec.unit(INSTANCE);
	public static final ResourceKey<List<DispenseBehavior>> BEHAVIORS =
		ResourceKey.create(Registries.DISPENSE_BEHAVIOR, Create.asResource("minecart_contraption"));

	private MinecartContraptionDispenseBehavior() {
	}

	@Override
	public DispenseResult execute(BlockSource source, ItemStack stack) {
		if (!(stack.getItem() instanceof MinecartContraptionItem item)) {
			return DispenseResult.failure();
		}
		Direction direction = source.state().getValue(DispenserBlock.FACING);
		ServerLevel level = source.level();
		Vec3 center = source.center();
		double x = center.x() + direction.getStepX() * 1.125D;
		double y = Math.floor(center.y()) + direction.getStepY();
		double z = center.z() + direction.getStepZ() * 1.125D;
		BlockPos front = source.pos().relative(direction);
		BlockState frontState = level.getBlockState(front);
		double yOffset;
		if (frontState.is(BlockTags.RAILS)) {
			yOffset = railShape(frontState).isSlope() ? 0.6D : 0.1D;
		} else {
			BlockState below = level.getBlockState(front.below());
			if (!frontState.isAir() || !below.is(BlockTags.RAILS)) {
				return DispenseResult.failure();
			}
			yOffset = direction != Direction.DOWN && railShape(below).isSlope() ? -0.4D : -0.9D;
		}

		if (!item.placeMinecart(level, x, y + yOffset, z, stack, direction)) {
			return DispenseResult.failure();
		}
		stack.shrink(1);
		return DispenseResult.success(stack);
	}

	private static RailShape railShape(BlockState state) {
		return state.getBlock() instanceof BaseRailBlock rail ? state.getValue(rail.getShapeProperty()) : RailShape.NORTH_SOUTH;
	}

	@Override
	public MapCodec<MinecartContraptionDispenseBehavior> codec() {
		return MAP_CODEC;
	}
}
