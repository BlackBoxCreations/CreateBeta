package com.simibubi.create.infrastructure.model;

import static dev.engine_room.flywheel.lib.model.baked.ItemModelRenderHelper.submitCustomLayerWithLight;
import static dev.engine_room.flywheel.lib.model.baked.ItemModelRenderHelper.submitQuads;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Supplier;

import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;

import com.google.common.base.Suppliers;
import com.mojang.serialization.MapCodec;
import com.simibubi.create.Create;
import com.simibubi.create.foundation.model.BakedModelHelper;
import com.simibubi.create.foundation.render.CreateRenderTypes;

import net.createmod.catnip.animation.AnimationTickHolder;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.block.dispatch.BlockModelRotation;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState.LayerRenderState;
import net.minecraft.client.renderer.item.ModelRenderProperties;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ResolvedModel;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.geometry.ItemQuads;
import net.minecraft.client.resources.model.sprite.TextureSlots;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class SymmetryWandModel implements ItemModel {
	public static final Identifier ID = Identifier.fromNamespaceAndPath(Create.ID, "model/wand_of_symmetry");
	public static final Identifier ITEM_ID = Identifier.fromNamespaceAndPath(Create.ID, "item/wand_of_symmetry/item");
	public static final Identifier CORE_ID = Identifier.fromNamespaceAndPath(Create.ID, "item/wand_of_symmetry/core");
	public static final Identifier CORE_GLOW_ID = Identifier.fromNamespaceAndPath(
		Create.ID,
		"item/wand_of_symmetry/core_glow"
	);
	public static final Identifier BITS_ID = Identifier.fromNamespaceAndPath(Create.ID, "item/wand_of_symmetry/bits");
	private final ModelRenderProperties settings;
	private final ItemQuads item;
	private final ItemQuads core;
	private final ItemQuads coreGlow;
	private final ItemQuads bits;
	private final Supplier<Vector3fc[]> vector;

	public SymmetryWandModel(
		ModelRenderProperties settings,
		List<BakedQuad> item,
		ItemQuads core,
		ItemQuads coreGlow,
		ItemQuads bits
	) {
		this.settings = settings;
		this.item = ItemQuads.split(item);
		this.core = core;
		this.coreGlow = coreGlow;
		this.bits = bits;
		vector = Suppliers.memoize(() -> {
			Set<Vector3fc> set = new HashSet<>();
			addPosition(set, item);
			addPosition(set, core.all());
			addPosition(set, coreGlow.all());
			addPosition(set, bits.all());
			return set.toArray(Vector3fc[]::new);
		});
	}

	private static void addPosition(Set<Vector3fc> set, List<BakedQuad> quads) {
		for (BakedQuad bakedQuad : quads) {
			set.add(bakedQuad.position0());
			set.add(bakedQuad.position1());
			set.add(bakedQuad.position2());
			set.add(bakedQuad.position3());
		}
	}

	@Override
	public void update(
		ItemStackRenderState state,
		ItemStack stack,
		ItemModelResolver resolver,
		ItemDisplayContext displayContext,
		@Nullable ClientLevel world,
		@Nullable ItemOwner user,
		int seed
	) {
		state.appendModelIdentityElement(this);
		state.setAnimated();
		submitQuads(state, settings, displayContext, item).setExtents(vector);
		int maxLight = displayContext == ItemDisplayContext.GUI ? 0 : LightCoordsUtil.FULL_BRIGHT;
		submitCustomLayerWithLight(state, settings, displayContext, maxLight, core);
		submitCustomLayerWithLight(state, settings, displayContext, maxLight, coreGlow);
		LayerRenderState bitsLayer = submitCustomLayerWithLight(state, settings, displayContext, maxLight, bits);
		float worldTime = AnimationTickHolder.getRenderTime() / 20;
		float floating = Mth.sin(worldTime) * 0.05f;
		float angle = worldTime * -10 % 360;
		Matrix4f pose = bitsLayer.localTransform;
		pose.translate(0.5f, 0.5f, 0.5f);
		pose.rotateY(Mth.DEG_TO_RAD * angle);
		pose.translate(-0.5f, floating - 0.5f, -0.5f);
	}

	public static class Unbaked implements ItemModel.Unbaked {
		public static final MapCodec<Unbaked> CODEC = MapCodec.unit(Unbaked::new);

		@Override
		public MapCodec<? extends ItemModel.Unbaked> type() {
			return CODEC;
		}

		@Override
		public void resolveDependencies(Resolver resolver) {
			resolver.markDependency(ITEM_ID);
			resolver.markDependency(CORE_ID);
			resolver.markDependency(CORE_GLOW_ID);
			resolver.markDependency(BITS_ID);
		}

		@Override
		public ItemModel bake(ItemModel.BakingContext context, Matrix4fc transformation) {
			ModelBaker baker = context.blockModelBaker();
			ResolvedModel model = baker.getModel(ITEM_ID);
			TextureSlots textures = model.getTopTextureSlots();
			List<BakedQuad> quads = model.bakeTopGeometry(textures, baker, BlockModelRotation.IDENTITY).getAll();
			ModelRenderProperties settings = ModelRenderProperties.fromResolvedModel(baker, model, textures);
			ItemQuads core = BakedModelHelper.replaceItemQuadLayer(
				BakedModelHelper.bakeQuads(baker, CORE_ID),
				ChunkSectionLayer.SOLID,
				CreateRenderTypes.itemGlowingSolid()
			);
			ItemQuads coreGlow = BakedModelHelper.replaceItemQuadLayer(
				BakedModelHelper.bakeQuads(baker, CORE_GLOW_ID),
				ChunkSectionLayer.TRANSLUCENT,
				CreateRenderTypes.itemGlowingTranslucent()
			);
			ItemQuads bits = BakedModelHelper.replaceItemQuadLayer(
				BakedModelHelper.bakeQuads(baker, BITS_ID),
				ChunkSectionLayer.TRANSLUCENT,
				CreateRenderTypes.itemGlowingTranslucent()
			);
			return new SymmetryWandModel(settings, quads, core, coreGlow, bits);
		}
	}
}
