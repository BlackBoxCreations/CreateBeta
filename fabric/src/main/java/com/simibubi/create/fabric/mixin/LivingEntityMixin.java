package com.simibubi.create.fabric.mixin;

import java.util.Map;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.simibubi.create.content.equipment.armor.DivingHelmetItem;
import com.simibubi.create.foundation.block.ScaffoldingControlBlock;
import com.simibubi.create.foundation.block.SlipperinessControlBlock;
import com.simibubi.create.foundation.block.SoundControlBlock;
import com.simibubi.create.foundation.events.CommonEvents;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin extends Entity {
	public LivingEntityMixin(EntityType<?> type, Level world) {
		super(type, world);
	}

	@WrapOperation(method = "travelInAir(Lnet/minecraft/world/phys/Vec3;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/Block;getFriction()F"))
	private float getSlipperiness(Block block, Operation<Float> original, @Local BlockPos posBelow) {
		if (block instanceof SlipperinessControlBlock controlBlock) {
			return controlBlock.getSlipperiness(level(), posBelow);
		}
		return original.call(block);
	}

	@WrapOperation(method = "baseTick()V", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;isEyeInFluid(Lnet/minecraft/tags/TagKey;)Z"))
	private boolean breatheInLava(
		LivingEntity entity,
		TagKey<Fluid> tagKey,
		Operation<Boolean> original,
		@Local ServerLevel level
	) {
		if (original.call(entity, tagKey)) {
			return true;
		}
		if (entity instanceof ServerPlayer serverPlayer && !serverPlayer.getAbilities().invulnerable && entity.isInLava()) {
			DivingHelmetItem.breatheInLava(serverPlayer, level);
		}
		return false;
	}

	@WrapOperation(method = "baseTick()V", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/effect/MobEffectUtil;hasWaterBreathing(Lnet/minecraft/world/entity/LivingEntity;)Z"))
	private boolean canBreatheInWater(LivingEntity mob, Operation<Boolean> original, @Local ServerLevel level) {
		if (original.call(mob)) {
			return true;
		}
		if (mob instanceof ServerPlayer serverPlayer && !serverPlayer.getAbilities().invulnerable) {
			return DivingHelmetItem.breatheUnderwater(serverPlayer, level);
		}
		return false;
	}

	@WrapOperation(method = "handleOnClimbable(Lnet/minecraft/world/phys/Vec3;)Lnet/minecraft/world/phys/Vec3;", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;is(Ljava/lang/Object;)Z"))
	private boolean isScaffolding(BlockState state, Object block, Operation<Boolean> original) {
		return original.call(state, block) || state.getBlock() instanceof ScaffoldingControlBlock;
	}

	@WrapOperation(method = "playBlockFallSound()V", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getSounds(Lnet/minecraft/world/level/LevelReader;)Lnet/minecraft/world/level/block/sounds/BlockSoundSet;"))
	private BlockSoundSet getBlockFallSound(
		BlockState state,
		LevelReader reader,
		Operation<BlockSoundSet> original,
		@Local(ordinal = 0) int x,
		@Local(ordinal = 1) int y,
		@Local(ordinal = 2) int z
	) {
		if (state.getBlock() instanceof SoundControlBlock block) {
			return block.getSoundGroup(level(), new BlockPos(x, y, z));
		}
		return original.call(state, reader);
	}

	@Inject(method = "collectEquipmentChanges(Ljava/util/Map;)Ljava/util/Map;", at = @At(value = "INVOKE", target = "Ljava/util/Map;entrySet()Ljava/util/Set;"))
	private void onLivingEquipmentChange(CallbackInfoReturnable<Map<EquipmentSlot, ItemStack>> cir) {
		CommonEvents.onLivingEquipmentChange((LivingEntity) (Object) this);
	}

	@Inject(method = "getVisibilityPercent(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/Entity;)D", at = @At("HEAD"), cancellable = true)
	private void playersStealthWhenWearingCardboard(ServerLevel level, Entity targetingEntity, CallbackInfoReturnable<Double> cir) {
		if (CommonEvents.playersStealthWhenWearingCardboard((LivingEntity) (Object) this)) {
			cir.setReturnValue(0.0d);
		}
	}

	@Inject(method = "dropExperience(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/Entity;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/ExperienceOrb;award(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/phys/Vec3;I)V"), cancellable = true)
	private void deployerKillsDoNotSpawnXP(ServerLevel level, Entity killer, CallbackInfo ci) {
		if (CommonEvents.deployerKillsDoNotSpawnXP((LivingEntity) (Object) this)) {
			ci.cancel();
		}
	}
}
