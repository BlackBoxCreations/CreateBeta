package com.simibubi.create.infrastructure.click;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;

public interface ServerRightClickHandle {
	@Nullable InteractionResult onRightClickBlock(
		Level world,
		ServerPlayer player,
		ItemStack stack,
		InteractionHand hand,
		BlockHitResult hit,
		BlockPos pos
	);
}
