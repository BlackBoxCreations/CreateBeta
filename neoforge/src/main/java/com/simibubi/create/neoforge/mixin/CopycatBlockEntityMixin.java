package com.simibubi.create.neoforge.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.simibubi.create.content.decoration.copycat.CopycatBlockEntity;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import net.neoforged.neoforge.common.world.AuxiliaryLightManager;

/**
 * Stores the light of the copied block in the chunk's auxiliary light data whenever the material changes, which is
 * where {@link CopycatBlockMixin} reads it from. NeoForge saves that data with the chunk and sends it to clients.
 */
@Mixin(CopycatBlockEntity.class)
public abstract class CopycatBlockEntityMixin extends SmartBlockEntity {
	private CopycatBlockEntityMixin(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
	}

	@Shadow
	public abstract BlockState getMaterial();

	@Override
	public void onLoad() {
		super.onLoad();
		create$updateLight();
	}

	@Inject(method = {
		"setMaterial(Lnet/minecraft/world/level/block/state/BlockState;)V",
		"transform(Lnet/minecraft/world/level/block/entity/BlockEntity;Lcom/simibubi/create/content/contraptions/StructureTransform;)V",
		"read(Lnet/minecraft/world/level/storage/ValueInput;Z)V",
		"clearContent()V"
	}, at = @At("RETURN"))
	private void updateLight(CallbackInfo ci) {
		create$updateLight();
	}

	@Unique
	private void create$updateLight() {
		if (level == null) {
			return;
		}
		AuxiliaryLightManager lightManager = level.getAuxLightManager(worldPosition);
		if (lightManager != null) {
			lightManager.setLightAt(worldPosition, getMaterial().getLightEmission(level, worldPosition));
		}
	}
}
