package com.simibubi.create.foundation.mixin;

import org.jspecify.annotations.NonNull;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import com.simibubi.create.foundation.item.TooltipWorldContext;

import net.minecraft.world.level.Level;

@Mixin(targets = "net.minecraft.world.item.Item$TooltipContext$2")
public class TooltipContextMixin implements TooltipWorldContext {
	@Shadow
	@Final
	Level val$level;

	@Override
	@NonNull
	public Level create$getWorld() {
		return val$level;
	}
}
