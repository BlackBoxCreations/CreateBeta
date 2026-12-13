package com.simibubi.create.fabric.mixin;

import java.util.ArrayList;
import java.util.List;

import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;

import net.fabricmc.loader.api.FabricLoader;

/**
 * Picks the client mixins that build on the Fabric Renderer API and the other optional Fabric API modules, or that
 * stand in for them when they are missing.
 */
public class FabricClientMixinPlugin implements IMixinConfigPlugin {
	private List<String> mixins;

	@Override
	public void onLoad(String mixinPackage) {
		mixins = new ArrayList<>();
		FabricLoader loader = FabricLoader.getInstance();
		if (loader.isModLoaded("fabric-renderer-api-v1")) {
			mixins.add("SimpleModelPartMixin");
			mixins.add("SimpleModelWrapperMixin");
			mixins.add("WrapperBlockStateModelMixin");
			mixins.add("WrapperBlockStateModelAccessor");
			mixins.add("CopycatModelMixin");
			mixins.add("CopycatStepModelMixin");
			mixins.add("CopycatPanelModelMixin");
			mixins.add("ModelRenderHelperMixin");
			mixins.add("BufferEmitterMixin");
			mixins.add("BufferPoseEmitterMixin");
			mixins.add("BufferAoEmitterMixin");
			mixins.add("BufferAoPoseEmitterMixin");
			mixins.add("ItemModelRenderHelperMixin");
			mixins.add("BakedModelHelperMixin");
		} else {
			mixins.add("CuboidModelElementDeserializerMixin");
			mixins.add("CuboidModelElementMixin");
			mixins.add("UnbakedCuboidGeometryMixin");
			mixins.add("BakedQuadMixin");
			mixins.add("VertexConsumerMixin");
			mixins.add("ModelBlockRendererMixin");
			mixins.add("TerrainParticleMixin");
		}
		if (!loader.isModLoaded("fabric-model-loading-api-v1")) {
			mixins.add("LoadBlockModelMixin");
		}
		if (loader.isModLoaded("fabric-block-api-v1")) {
			mixins.add("ConnectedTextureBehaviourMixin");
		}
		if (!loader.isModLoaded("fabric-creative-tab-api-v1")) {
			mixins.add("CreativeModeInventoryScreenMixin");
		}
	}

	@Override
	public List<String> getMixins() {
		return mixins;
	}
}
