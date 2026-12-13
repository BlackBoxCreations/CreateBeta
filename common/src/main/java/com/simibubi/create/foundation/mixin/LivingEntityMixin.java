package com.simibubi.create.foundation.mixin;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import com.llamalad7.mixinextras.sugar.ref.LocalIntRef;
import com.simibubi.create.AllDamageTypes;
import com.simibubi.create.AllSynchedDatas;
import com.simibubi.create.content.equipment.armor.DivingBootsItem;
import com.simibubi.create.content.kinetics.deployer.DeployerPlayer;
import com.simibubi.create.foundation.block.LandingEffectControlBlock;
import com.simibubi.create.foundation.item.SwingControlItem;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Prediction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin extends Entity {
	@Shadow
	public abstract ItemStack getItemInHand(InteractionHand hand);

	public LivingEntityMixin(EntityType<?> type, Level world) {
		super(type, world);
	}

	@Inject(method = "travelInLava(Lnet/minecraft/world/phys/Vec3;DZD)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;move(Lnet/minecraft/world/entity/MoverType;Lnet/minecraft/world/phys/Vec3;)V"))
	private void setOnGround(
		Vec3 input,
		double baseGravity,
		boolean isFalling,
		double oldY,
		CallbackInfo ci,
		@Share("onGround") LocalBooleanRef onGround
	) {
		if ((Object) this instanceof Player player) {
			onGround.set(player.onGround());
		}
	}

	@Inject(method = "travelInLava(Lnet/minecraft/world/phys/Vec3;DZD)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;isFluidDeepEnoughToSwim(Lnet/minecraft/tags/TagKey;)Z"))
	private void onTravelInFluid(
		Vec3 input,
		double baseGravity,
		boolean isFalling,
		double oldY,
		CallbackInfo ci,
		@Share("onGround") LocalBooleanRef onGround
	) {
		if ((Object) this instanceof Player player) {
			DivingBootsItem.onLavaTravel(player, onGround.get());
		}
	}

	@WrapOperation(method = "drop(Lnet/minecraft/world/item/ItemStack;ZLnet/minecraft/util/Prediction;)Lnet/minecraft/world/entity/item/ItemEntity;", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z"))
	private boolean captureDrops(Level world, Entity entity, Operation<Boolean> original) {
		if (AllSynchedDatas.CRUSH_DROP.get(this)) {
			entity.setDeltaMovement(Vec3.ZERO);
		} else {
			Optional<List<ItemStack>> value = AllSynchedDatas.CAPTURE_DROPS.get(this);
			if (value.isPresent()) {
				value.get().add(((ItemEntity) entity).getItem());
				return true;
			}
		}
		return original.call(world, entity);
	}

	@Inject(method = "dropAllDeathLoot(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/damagesource/DamageSource;)V", at = @At("HEAD"))
	private void onDropPre(
		ServerLevel level,
		DamageSource source,
		CallbackInfo ci,
		@Share("handler") LocalIntRef handler
	) {
		if (source.is(AllDamageTypes.CRUSH)) {
			AllSynchedDatas.CRUSH_DROP.set(this, true);
			handler.set(1);
		} else if (source.getEntity() instanceof DeployerPlayer) {
			AllSynchedDatas.CAPTURE_DROPS.set(this, Optional.of(new ArrayList<>()));
			handler.set(2);
		}
	}

	@Inject(method = "dropAllDeathLoot(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/damagesource/DamageSource;)V", at = @At("TAIL"))
	private void onDropPost(
		ServerLevel level,
		DamageSource source,
		CallbackInfo ci,
		@Share("handler") LocalIntRef handler
	) {
		switch (handler.get()) {
			case 1 -> AllSynchedDatas.CRUSH_DROP.set(this, false);
			case 2 -> AllSynchedDatas.CAPTURE_DROPS.get(this).ifPresent(drops -> {
				Inventory inventory = ((DeployerPlayer) source.getEntity()).cast().getInventory();
				drops.forEach(stack -> inventory.placeItemBackInInventory(stack, Prediction.SERVER_ONLY));
				AllSynchedDatas.CAPTURE_DROPS.set(this, Optional.empty());
			});
		}
	}

	/**
	 * Honey and chocolate swim like water. NeoForge already moves entities that way in any fluid but lava.
	 */
	@WrapOperation(method = "travelInFluid(Lnet/minecraft/world/phys/Vec3;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;isInWater()Z"), require = 0)
	private boolean swimInWaterLikeFluids(LivingEntity entity, Operation<Boolean> original) {
		return original.call(entity) || entity.isInSwimmableLiquid();
	}

	@WrapOperation(method = "checkFallDamage(ZLnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;isAir()Z"))
	private boolean onLandingEffect(
		BlockState state,
		Operation<Boolean> original,
		@Local(argsOnly = true) BlockPos pos,
		@Local ServerLevel level,
		@Local(ordinal = 0) double power
	) {
		if (original.call(state)) {
			return true;
		}
		if (state.getBlock() instanceof LandingEffectControlBlock block) {
			return block.addLandingEffects(state, level, pos, (LivingEntity) (Object) this, power);
		}
		return false;
	}

	@Inject(method = "swing(Lnet/minecraft/world/InteractionHand;Lnet/minecraft/world/item/component/SwingAnimation;Z)Z", at = @At("HEAD"), cancellable = true)
	private void swingHand(
		InteractionHand hand,
		SwingAnimation animation,
		boolean sendToSwingingEntity,
		CallbackInfoReturnable<Boolean> cir
	) {
		ItemStack stack = getItemInHand(hand);
		if (stack.getItem() instanceof SwingControlItem item) {
			if (item.onEntitySwing(stack, (LivingEntity) (Object) this, hand)) {
				cir.setReturnValue(true);
			}
		}
	}

}
