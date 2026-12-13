package com.simibubi.create.foundation.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.mojang.datafixers.DataFixer;
import com.mojang.serialization.Dynamic;
import com.simibubi.create.datafix.LegacyCreateDataFix;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.datafix.DataFixTypes;

@Mixin(DataFixTypes.class)
public class DataFixTypesMixin {
	@Inject(method = "update(Lcom/mojang/datafixers/DataFixer;Lcom/mojang/serialization/Dynamic;II)Lcom/mojang/serialization/Dynamic;", at = @At("HEAD"))
	private <T> void create$fixLegacyCreateData(DataFixer fixer, Dynamic<T> input, int from, int to, CallbackInfoReturnable<Dynamic<T>> cir) {
		if (!(input.getValue() instanceof CompoundTag tag)) {
			return;
		}
		LegacyCreateDataFix.upgrade(fixer, tag, from, to);
	}
}
