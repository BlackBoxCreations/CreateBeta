package com.simibubi.create.fabric.mixin;

import java.util.Map;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.llamalad7.mixinextras.sugar.Local;

import dev.engine_room.flywheel.lib.model.baked.PartialModelEventHandler;
import net.minecraft.client.resources.model.BlockStateModelLoader;
import net.minecraft.client.resources.model.ClientItemInfoLoader;
import net.minecraft.client.resources.model.ModelDiscovery;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.client.resources.model.ResolvedModel;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.resources.Identifier;

@Mixin(ModelManager.class)
public class ModelManagerMixin {
	@Inject(method = "discoverModelDependencies(Ljava/util/Map;Lnet/minecraft/client/resources/model/BlockStateModelLoader$LoadedModels;Lnet/minecraft/client/resources/model/ClientItemInfoLoader$LoadedClientInfos;)Lnet/minecraft/client/resources/model/ModelManager$ResolvedModels;", at = @At(value = "NEW", target = "(Lnet/minecraft/client/resources/model/ResolvedModel;Ljava/util/Map;)Lnet/minecraft/client/resources/model/ModelManager$ResolvedModels;"))
	private static void collect(
		Map<Identifier, UnbakedModel> allModels,
		BlockStateModelLoader.LoadedModels blockStateModels,
		ClientItemInfoLoader.LoadedClientInfos itemInfos,
		CallbackInfoReturnable<ModelManager.ResolvedModels> cir,
		@Local ModelDiscovery result
	) {
		PartialModelEventHandler.getRegisterAdditional().keySet().forEach(result::getOrCreateModel);
	}
}
