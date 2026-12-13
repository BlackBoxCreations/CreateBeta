package com.simibubi.create.content.processing.burner;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllSoundEvents;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlockEntity.FuelType;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.throwableitemprojectile.AbstractThrownPotion;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEgg;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Throwables hitting Blaze Burners: thrown eggs get eaten as a snack, and splash water puts lit burners out.
 */
public class BlazeBurnerHandler {
	/**
	 * Called when a projectile is about to hit something.
	 *
	 * @return true when the hit was used up here and the projectile shouldn't run its own impact
	 */
	public static boolean onThrowableImpact(Projectile projectile, HitResult result) {
		if (thrownEggsGetEatenByBurner(projectile, result)) {
			return true;
		}
		splashExtinguishesBurner(projectile, result);
		return false;
	}

	private static boolean thrownEggsGetEatenByBurner(Projectile projectile, HitResult result) {
		if (!(projectile instanceof ThrownEgg) || result.getType() != HitResult.Type.BLOCK) {
			return false;
		}
		Level world = projectile.level();
		BlockEntity blockEntity = world.getBlockEntity(BlockPos.containing(result.getLocation()));
		if (!(blockEntity instanceof BlazeBurnerBlockEntity heater)) {
			return false;
		}

		projectile.setDeltaMovement(Vec3.ZERO);
		projectile.discard();
		if (world.isClientSide()) {
			return true;
		}

		if (!heater.isCreative() && heater.activeFuel != FuelType.SPECIAL) {
			heater.activeFuel = FuelType.NORMAL;
			heater.remainingBurnTime = Math.clamp(
				heater.remainingBurnTime + 80,
				0,
				BlazeBurnerBlockEntity.MAX_HEAT_CAPACITY
			);
			heater.updateBlockState();
			heater.notifyUpdate();
		}

		AllSoundEvents.BLAZE_MUNCH.playOnServer(world, heater.getBlockPos());
		return true;
	}

	private static void splashExtinguishesBurner(Projectile projectile, HitResult result) {
		if (projectile.level().isClientSide() || !(projectile instanceof AbstractThrownPotion potion)) {
			return;
		}
		if (!(result instanceof BlockHitResult blockResult) || result.getType() != HitResult.Type.BLOCK) {
			return;
		}
		ItemStack stack = potion.getItem();
		PotionContents contents = stack.get(DataComponents.POTION_CONTENTS);
		if (contents == null || !contents.is(Potions.WATER) || contents.hasEffects()) {
			return;
		}

		Level world = projectile.level();
		Direction face = blockResult.getDirection();
		BlockPos pos = blockResult.getBlockPos().relative(face);

		extinguishLitBurners(world, pos, face);
		extinguishLitBurners(world, pos.relative(face.getOpposite()), face);
		for (Direction side : Direction.Plane.HORIZONTAL) {
			extinguishLitBurners(world, pos.relative(side), side);
		}
	}

	private static void extinguishLitBurners(Level world, BlockPos pos, Direction direction) {
		if (!AllBlocks.LIT_BLAZE_BURNER.has(world.getBlockState(pos))) {
			return;
		}
		float pitch = 2.6F + (world.getRandom().nextFloat() - world.getRandom().nextFloat()) * 0.8F;
		world.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.5F, pitch);
		world.setBlockAndUpdate(pos, AllBlocks.BLAZE_BURNER.getDefaultState());
	}
}
