package com.simibubi.create.content.fluids;

import com.simibubi.create.Create;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BottleItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

/**
 * Stops glass bottles from scooping plain water out of Create's fluids that count as water, like honey and chocolate.
 */
public class FluidBottleItemHook extends Item {
	private FluidBottleItemHook(Properties properties) {
		super(properties);
	}

	/**
	 * @return true when the bottle use should be skipped
	 */
	public static boolean preventWaterBottlesFromCreatesFluids(Level world, Player player, ItemStack itemStack) {
		if (itemStack.isEmpty() || !(itemStack.getItem() instanceof BottleItem)) {
			return false;
		}
		BlockHitResult hit = getPlayerPOVHitResult(world, player, ClipContext.Fluid.SOURCE_ONLY);
		if (hit.getType() != HitResult.Type.BLOCK) {
			return false;
		}
		BlockPos pos = hit.getBlockPos();
		if (!world.mayInteract(player, pos)) {
			return false;
		}
		FluidState fluidState = world.getFluidState(pos);
		return fluidState.is(FluidTags.WATER) && BuiltInRegistries.FLUID.getKey(fluidState.getType()).getNamespace()
			.equals(Create.ID);
	}
}
