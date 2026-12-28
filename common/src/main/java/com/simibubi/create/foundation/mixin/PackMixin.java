package com.simibubi.create.foundation.mixin;

import java.util.stream.Stream;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.simibubi.create.foundation.assets.AssetFolderPacks;
import com.simibubi.create.foundation.assets.CreateAssets;

import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.repository.Pack;

@Mixin(Pack.class)
public abstract class PackMixin {
	@Shadow
	public abstract String getId();

	@Shadow
	public abstract PackLocationInfo location();

	@ModifyReturnValue(method = "open", at = @At("RETURN"))
	private Stream<PackResources> addAssetFolder(Stream<PackResources> resources) {
		return Stream.concat(resources, CreateAssets.foldersOf(getId()).stream()
			.map(folder -> AssetFolderPacks.open(location(), folder.path(), "assets", Component.literal(folder.mod().name()), folder.namespaces())));
	}
}
