package com.simibubi.create.fabric.mixin;

import java.nio.file.Path;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Set;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.simibubi.create.foundation.assets.CreateAssets;
import com.simibubi.create.platform.Services;

import net.fabricmc.fabric.impl.resource.ServerLanguageUtil;

@Mixin(ServerLanguageUtil.class)
public class ServerLanguageUtilMixin {
	@ModifyReturnValue(method = "getModLanguageFiles", at = @At("RETURN"))
	private static Collection<Path> addFetchedLanguage(Collection<Path> files) {
		if (!Services.PLATFORM.isDedicatedServer()) {
			return files;
		}
		Set<Path> all = new LinkedHashSet<>(files);
		all.addAll(CreateAssets.serverLanguages());
		return all;
	}
}
