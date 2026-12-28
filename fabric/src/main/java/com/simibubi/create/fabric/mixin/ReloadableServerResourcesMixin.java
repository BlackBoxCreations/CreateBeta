package com.simibubi.create.fabric.mixin;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.simibubi.create.AllServerReloadListeners;

import net.minecraft.server.ReloadableServerResources;
import net.minecraft.server.packs.resources.PreparableReloadListener;

@Mixin(ReloadableServerResources.class)
public class ReloadableServerResourcesMixin {
	@ModifyReturnValue(method = "listeners()Ljava/util/List;", at = @At("RETURN"))
	private List<PreparableReloadListener> add(List<PreparableReloadListener> original) {
		List<PreparableReloadListener> list = new ArrayList<>(original);
		list.addAll(AllServerReloadListeners.all());
		return Collections.unmodifiableList(list);
	}
}
