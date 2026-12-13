package com.simibubi.create;

import java.util.HashMap;
import java.util.Map;
import java.util.function.BiFunction;

import com.mojang.serialization.MapCodec;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.decoration.copycat.CopycatPanelModel;
import com.simibubi.create.content.decoration.copycat.CopycatStepModel;
import com.simibubi.create.content.decoration.girder.ConnectedGirderModel;
import com.simibubi.create.content.fluids.PipeAttachmentModel;
import com.simibubi.create.content.fluids.tank.FluidTankModel;
import com.simibubi.create.content.kinetics.belt.BeltModel;
import com.simibubi.create.content.kinetics.simpleRelays.BracketedKineticBlockModel;
import com.simibubi.create.content.legacy.ChromaticCompoundTint;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelModel;
import com.simibubi.create.content.logistics.tableCloth.TableClothModel;
import com.simibubi.create.foundation.block.connected.CTModel;
import com.simibubi.create.infrastructure.model.ExtendoGripModel;
import com.simibubi.create.infrastructure.model.GantryShaftModel;
import com.simibubi.create.infrastructure.model.LargeWaterWheelModel;
import com.simibubi.create.infrastructure.model.LinkedControllerModel;
import com.simibubi.create.infrastructure.model.NormalModel;
import com.simibubi.create.infrastructure.model.OversizedModel;
import com.simibubi.create.infrastructure.model.PotatoCannonModel;
import com.simibubi.create.infrastructure.model.SandPaperModel;
import com.simibubi.create.infrastructure.model.SymmetryWandModel;
import com.simibubi.create.infrastructure.model.WaterWheelStructuralModel;
import com.simibubi.create.infrastructure.model.WorldshaperModel;
import com.simibubi.create.infrastructure.model.WrenchModel;

import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel.UnbakedRoot;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ColorCollection;
import net.minecraft.world.level.block.WeatheringCopperCollection;
import net.minecraft.world.level.block.state.BlockState;

public class AllModels {
	public static final Map<Block, BiFunction<BlockState, UnbakedRoot, UnbakedRoot>> ALL = new HashMap<>();

	public static void register(Block block, BiFunction<BlockState, UnbakedRoot, UnbakedRoot> resolver) {
		ALL.put(block, resolver);
	}

	private static void register(
		WeatheringCopperCollection<? extends Block> states,
		BiFunction<BlockState, UnbakedRoot, UnbakedRoot> unaffected,
		BiFunction<BlockState, UnbakedRoot, UnbakedRoot> exposed,
		BiFunction<BlockState, UnbakedRoot, UnbakedRoot> weathered,
		BiFunction<BlockState, UnbakedRoot, UnbakedRoot> oxidized
	) {
		WeatheringCopperCollection.ByState<? extends Block> weathering = states.weathering();
		ALL.put(weathering.unaffected(), unaffected);
		ALL.put(weathering.exposed(), exposed);
		ALL.put(weathering.weathered(), weathered);
		ALL.put(weathering.oxidized(), oxidized);
		WeatheringCopperCollection.ByState<? extends Block> waxed = states.waxed();
		ALL.put(waxed.unaffected(), unaffected);
		ALL.put(waxed.exposed(), exposed);
		ALL.put(waxed.weathered(), weathered);
		ALL.put(waxed.oxidized(), oxidized);
	}

	public static void register(
		ColorCollection<? extends Block> colors,
		BiFunction<BlockState, UnbakedRoot, UnbakedRoot> resolver
	) {
		ColorCollection.zipApply(colors, ColorCollection.create(resolver), ALL::put);
	}

	public static <T extends ItemModel.Unbaked> void register(Identifier id, MapCodec<T> codec) {
		Registry.register(BuiltInClientRegistries.ITEM_MODEL_TYPE, id, codec);
	}

	/**
	 * Adds Create's item model and tint codecs. Client registries close early on 26.4, so this runs from the
	 * loader's client registry hook rather than with the rest of {@link #register()}.
	 */
	public static void registerCodecs() {
		Registry.register(BuiltInClientRegistries.ITEM_TINT_SOURCE_TYPE, ChromaticCompoundTint.ID, ChromaticCompoundTint.CODEC);
		register(WrenchModel.ID, WrenchModel.Unbaked.CODEC);
		register(PotatoCannonModel.ID, PotatoCannonModel.Unbaked.CODEC);
		register(ExtendoGripModel.ID, ExtendoGripModel.Unbaked.CODEC);
		register(SymmetryWandModel.ID, SymmetryWandModel.Unbaked.CODEC);
		register(WorldshaperModel.ID, WorldshaperModel.Unbaked.CODEC);
		register(OversizedModel.ID, OversizedModel.Unbaked.CODEC);
		register(NormalModel.ID, NormalModel.Unbaked.CODEC);
		register(SandPaperModel.ID, SandPaperModel.Unbaked.CODEC);
		register(LinkedControllerModel.ID, LinkedControllerModel.Unbaked.CODEC);
	}

	public static void register() {
		BiFunction<BlockState, UnbakedRoot, UnbakedRoot> andesiteCasing = CTModel.of(AllCTBehaviours.ANDESITE_CASING);
		BiFunction<BlockState, UnbakedRoot, UnbakedRoot> brassCasing = CTModel.of(AllCTBehaviours.BRASS_CASING);
		BiFunction<BlockState, UnbakedRoot, UnbakedRoot> copperCasing = CTModel.of(AllCTBehaviours.COPPER_CASING);
		BiFunction<BlockState, UnbakedRoot, UnbakedRoot> chassis = CTModel.of(AllCTBehaviours.CHASSIS);
		BiFunction<BlockState, UnbakedRoot, UnbakedRoot> copperShingles = CTModel.of(AllCTBehaviours.COPPER_SHINGLES);
		BiFunction<BlockState, UnbakedRoot, UnbakedRoot> exposedCopperShingles = CTModel.of(AllCTBehaviours.EXPOSED_COPPER_SHINGLES);
		BiFunction<BlockState, UnbakedRoot, UnbakedRoot> weatheredCopperShingles = CTModel.of(AllCTBehaviours.WEATHERED_COPPER_SHINGLES);
		BiFunction<BlockState, UnbakedRoot, UnbakedRoot> oxidizedCopperShingles = CTModel.of(AllCTBehaviours.OXIDIZED_COPPER_SHINGLES);
		BiFunction<BlockState, UnbakedRoot, UnbakedRoot> copperTiles = CTModel.of(AllCTBehaviours.COPPER_TILES);
		BiFunction<BlockState, UnbakedRoot, UnbakedRoot> exposedcopperTiles = CTModel.of(AllCTBehaviours.EXPOSED_COPPER_TILES);
		BiFunction<BlockState, UnbakedRoot, UnbakedRoot> weatheredcopperTiles = CTModel.of(AllCTBehaviours.WEATHERED_COPPER_TILES);
		BiFunction<BlockState, UnbakedRoot, UnbakedRoot> oxidizedcopperTiles = CTModel.of(AllCTBehaviours.OXIDIZED_COPPER_TILES);
		register(AllBlocks.ANDESITE_CASING.get(), andesiteCasing);
		register(AllBlocks.GEARBOX.get(), andesiteCasing);
		register(AllBlocks.ANDESITE_ENCASED_SHAFT.get(), andesiteCasing);
		register(AllBlocks.BRASS_CASING.get(), brassCasing);
		register(AllBlocks.BRASS_ENCASED_SHAFT.get(), brassCasing);
		register(AllBlocks.COPPER_CASING.get(), copperCasing);
		register(AllBlocks.RAILWAY_CASING.get(), CTModel.of(AllCTBehaviours.RAILWAY_CASING));
		register(AllBlocks.SHADOW_STEEL_CASING.get(), CTModel.of(AllCTBehaviours.SHADOW_STEEL_CASING));
		register(AllBlocks.REFINED_RADIANCE_CASING.get(), CTModel.of(AllCTBehaviours.REFINED_RADIANCE_CASING));
		register(AllBlocks.ANDESITE_ENCASED_COGWHEEL.get(), CTModel.of(AllCTBehaviours.COG_SIDE_ANDESITE_CASING));
		register(AllBlocks.BRASS_ENCASED_COGWHEEL.get(), CTModel.of(AllCTBehaviours.COG_SIDE_BRASS_CASING));
		register(AllBlocks.ANDESITE_ENCASED_LARGE_COGWHEEL.get(), CTModel.of(AllCTBehaviours.COG_ANDESITE_CASING));
		register(AllBlocks.BRASS_ENCASED_LARGE_COGWHEEL.get(), CTModel.of(AllCTBehaviours.COG_BRASS_CASING));
		register(AllBlocks.LINEAR_CHASSIS.get(), chassis);
		register(AllBlocks.SECONDARY_LINEAR_CHASSIS.get(), chassis);
		register(AllBlocks.ENCASED_FLUID_PIPE.get(), copperCasing);
		register(AllBlocks.INDUSTRIAL_IRON_WINDOW.get(), CTModel.of(AllCTBehaviours.INDUSTRIAL_IRON_WINDOW));
		register(AllBlocks.INDUSTRIAL_IRON_WINDOW_PANE.get(), CTModel.of(AllCTBehaviours.INDUSTRIAL_IRON_WINDOW_PANE));
		register(AllBlocks.WEATHERED_IRON_WINDOW.get(), CTModel.of(AllCTBehaviours.WEATHERED_IRON_WINDOW));
		register(AllBlocks.WEATHERED_IRON_WINDOW_PANE.get(), CTModel.of(AllCTBehaviours.WEATHERED_IRON_WINDOW_PANE));
		register(AllBlocks.BRASS_TUNNEL.get(), CTModel.of(AllCTBehaviours.BRASS_TUNNEL));
		register(AllBlocks.MECHANICAL_CRAFTER.get(), CTModel.of(AllCTBehaviours.CRAFTER));
		register(AllBlocks.ITEM_VAULT.get(), CTModel.of(AllCTBehaviours.ITEM_VAULT));
		register(AllBlocks.ORNATE_IRON_WINDOW.get(), CTModel.of(AllCTBehaviours.ORNATE_IRON_WINDOW));
		register(AllBlocks.ANDESITE_SCAFFOLD.get(), CTModel.of(AllCTBehaviours.ANDESITE_SCAFFOLD));
		register(AllBlocks.BRASS_SCAFFOLD.get(), CTModel.of(AllCTBehaviours.BRASS_SCAFFOLD));
		register(AllBlocks.COPPER_SCAFFOLD.get(), CTModel.of(AllCTBehaviours.COPPER_SCAFFOLD));
		register(AllBlocks.FRAMED_GLASS_TRAPDOOR.get(), CTModel.of(AllCTBehaviours.FRAMED_GLASS_TRAPDOOR));
		register(
			AllBlocks.COPPER_SHINGLES,
			copperShingles,
			exposedCopperShingles,
			weatheredCopperShingles,
			oxidizedCopperShingles
		);
		register(
			AllBlocks.COPPER_SHINGLE_SLAB,
			copperShingles,
			exposedCopperShingles,
			weatheredCopperShingles,
			oxidizedCopperShingles
		);
		register(
			AllBlocks.COPPER_SHINGLE_STAIRS,
			copperShingles,
			exposedCopperShingles,
			weatheredCopperShingles,
			oxidizedCopperShingles
		);
		register(AllBlocks.COPPER_TILES, copperTiles, exposedcopperTiles, weatheredcopperTiles, oxidizedcopperTiles);
		register(
			AllBlocks.COPPER_TILE_SLAB,
			copperTiles,
			exposedcopperTiles,
			weatheredcopperTiles,
			oxidizedcopperTiles
		);
		register(
			AllBlocks.COPPER_TILE_STAIRS,
			copperTiles,
			exposedcopperTiles,
			weatheredcopperTiles,
			oxidizedcopperTiles
		);
		register(AllBlocks.FRAMED_GLASS.get(), CTModel.of(AllCTBehaviours.FRAMED_GLASS));
		register(AllBlocks.HORIZONTAL_FRAMED_GLASS.get(), CTModel.of(AllCTBehaviours.HORIZONTAL_FRAMED_GLASS));
		register(AllBlocks.VERTICAL_FRAMED_GLASS.get(), CTModel.of(AllCTBehaviours.VERTICAL_FRAMED_GLASS));
		register(AllBlocks.FRAMED_GLASS_PANE.get(), CTModel.of(AllCTBehaviours.FRAMED_GLASS_PANE));
		register(AllBlocks.HORIZONTAL_FRAMED_GLASS_PANE.get(), CTModel.of(AllCTBehaviours.HORIZONTAL_FRAMED_GLASS_PANE));
		register(AllBlocks.VERTICAL_FRAMED_GLASS_PANE.get(), CTModel.of(AllCTBehaviours.VERTICAL_FRAMED_GLASS_PANE));
		register(AllBlocks.OAK_WINDOW.get(), CTModel.of(AllCTBehaviours.OAK_WINDOW));
		register(AllBlocks.SPRUCE_WINDOW.get(), CTModel.of(AllCTBehaviours.SPRUCE_WINDOW));
		register(AllBlocks.BIRCH_WINDOW.get(), CTModel.of(AllCTBehaviours.BIRCH_WINDOW));
		register(AllBlocks.JUNGLE_WINDOW.get(), CTModel.of(AllCTBehaviours.JUNGLE_WINDOW));
		register(AllBlocks.ACACIA_WINDOW.get(), CTModel.of(AllCTBehaviours.ACACIA_WINDOW));
		register(AllBlocks.DARK_OAK_WINDOW.get(), CTModel.of(AllCTBehaviours.DARK_OAK_WINDOW));
		register(AllBlocks.MANGROVE_WINDOW.get(), CTModel.of(AllCTBehaviours.MANGROVE_WINDOW));
		register(AllBlocks.CRIMSON_WINDOW.get(), CTModel.of(AllCTBehaviours.CRIMSON_WINDOW));
		register(AllBlocks.WARPED_WINDOW.get(), CTModel.of(AllCTBehaviours.WARPED_WINDOW));
		register(AllBlocks.CHERRY_WINDOW.get(), CTModel.of(AllCTBehaviours.CHERRY_WINDOW));
		register(AllBlocks.BAMBOO_WINDOW.get(), CTModel.of(AllCTBehaviours.BAMBOO_WINDOW));
		register(AllBlocks.OAK_WINDOW_PANE.get(), CTModel.of(AllCTBehaviours.OAK_WINDOW_PANE));
		register(AllBlocks.SPRUCE_WINDOW_PANE.get(), CTModel.of(AllCTBehaviours.SPRUCE_WINDOW_PANE));
		register(AllBlocks.BIRCH_WINDOW_PANE.get(), CTModel.of(AllCTBehaviours.BIRCH_WINDOW_PANE));
		register(AllBlocks.JUNGLE_WINDOW_PANE.get(), CTModel.of(AllCTBehaviours.JUNGLE_WINDOW_PANE));
		register(AllBlocks.ACACIA_WINDOW_PANE.get(), CTModel.of(AllCTBehaviours.ACACIA_WINDOW_PANE));
		register(AllBlocks.DARK_OAK_WINDOW_PANE.get(), CTModel.of(AllCTBehaviours.DARK_OAK_WINDOW_PANE));
		register(AllBlocks.MANGROVE_WINDOW_PANE.get(), CTModel.of(AllCTBehaviours.MANGROVE_WINDOW_PANE));
		register(AllBlocks.CRIMSON_WINDOW_PANE.get(), CTModel.of(AllCTBehaviours.CRIMSON_WINDOW_PANE));
		register(AllBlocks.WARPED_WINDOW_PANE.get(), CTModel.of(AllCTBehaviours.WARPED_WINDOW_PANE));
		register(AllBlocks.CHERRY_WINDOW_PANE.get(), CTModel.of(AllCTBehaviours.CHERRY_WINDOW_PANE));
		register(AllBlocks.BAMBOO_WINDOW_PANE.get(), CTModel.of(AllCTBehaviours.BAMBOO_WINDOW_PANE));
		register(AllBlocks.ORNATE_IRON_WINDOW_PANE.get(), CTModel.of(AllCTBehaviours.ORNATE_IRON_WINDOW_PANE));
		register(AllBlocks.LAYERED_GRANITE.get(), CTModel.of(AllCTBehaviours.LAYERED_GRANITE));
		register(AllBlocks.GRANITE_PILLAR.get(), CTModel.of(AllCTBehaviours.GRANITE_PILLAR));
		register(AllBlocks.LAYERED_DIORITE.get(), CTModel.of(AllCTBehaviours.LAYERED_DIORITE));
		register(AllBlocks.DIORITE_PILLAR.get(), CTModel.of(AllCTBehaviours.DIORITE_PILLAR));
		register(AllBlocks.LAYERED_ANDESITE.get(), CTModel.of(AllCTBehaviours.LAYERED_ANDESITE));
		register(AllBlocks.ANDESITE_PILLAR.get(), CTModel.of(AllCTBehaviours.ANDESITE_PILLAR));
		register(AllBlocks.LAYERED_CALCITE.get(), CTModel.of(AllCTBehaviours.LAYERED_CALCITE));
		register(AllBlocks.CALCITE_PILLAR.get(), CTModel.of(AllCTBehaviours.CALCITE_PILLAR));
		register(AllBlocks.LAYERED_DRIPSTONE.get(), CTModel.of(AllCTBehaviours.LAYERED_DRIPSTONE));
		register(AllBlocks.DRIPSTONE_PILLAR.get(), CTModel.of(AllCTBehaviours.DRIPSTONE_PILLAR));
		register(AllBlocks.LAYERED_DEEPSLATE.get(), CTModel.of(AllCTBehaviours.LAYERED_DEEPSLATE));
		register(AllBlocks.DEEPSLATE_PILLAR.get(), CTModel.of(AllCTBehaviours.DEEPSLATE_PILLAR));
		register(AllBlocks.LAYERED_TUFF.get(), CTModel.of(AllCTBehaviours.LAYERED_TUFF));
		register(AllBlocks.TUFF_PILLAR.get(), CTModel.of(AllCTBehaviours.TUFF_PILLAR));
		register(AllBlocks.LAYERED_ASURINE.get(), CTModel.of(AllCTBehaviours.LAYERED_ASURINE));
		register(AllBlocks.ASURINE_PILLAR.get(), CTModel.of(AllCTBehaviours.ASURINE_PILLAR));
		register(AllBlocks.LAYERED_CRIMSITE.get(), CTModel.of(AllCTBehaviours.LAYERED_CRIMSITE));
		register(AllBlocks.CRIMSITE_PILLAR.get(), CTModel.of(AllCTBehaviours.CRIMSITE_PILLAR));
		register(AllBlocks.LAYERED_LIMESTONE.get(), CTModel.of(AllCTBehaviours.LAYERED_LIMESTONE));
		register(AllBlocks.LIMESTONE_PILLAR.get(), CTModel.of(AllCTBehaviours.LIMESTONE_PILLAR));
		register(AllBlocks.LAYERED_OCHRUM.get(), CTModel.of(AllCTBehaviours.LAYERED_OCHRUM));
		register(AllBlocks.OCHRUM_PILLAR.get(), CTModel.of(AllCTBehaviours.OCHRUM_PILLAR));
		register(AllBlocks.LAYERED_SCORIA.get(), CTModel.of(AllCTBehaviours.LAYERED_SCORIA));
		register(AllBlocks.SCORIA_PILLAR.get(), CTModel.of(AllCTBehaviours.SCORIA_PILLAR));
		register(AllBlocks.LAYERED_SCORCHIA.get(), CTModel.of(AllCTBehaviours.LAYERED_SCORCHIA));
		register(AllBlocks.SCORCHIA_PILLAR.get(), CTModel.of(AllCTBehaviours.SCORCHIA_PILLAR));
		register(AllBlocks.LAYERED_VERIDIUM.get(), CTModel.of(AllCTBehaviours.LAYERED_VERIDIUM));
		register(AllBlocks.VERIDIUM_PILLAR.get(), CTModel.of(AllCTBehaviours.VERIDIUM_PILLAR));

		register(AllBlocks.SHAFT.get(), BracketedKineticBlockModel::new);
		register(AllBlocks.COGWHEEL.get(), BracketedKineticBlockModel::new);
		register(AllBlocks.LARGE_COGWHEEL.get(), BracketedKineticBlockModel::new);
		register(AllBlocks.GANTRY_SHAFT.get(), GantryShaftModel::new);
		register(AllBlocks.BELT.get(), BeltModel::new);
		register(AllBlocks.LARGE_WATER_WHEEL.get(), LargeWaterWheelModel::new);
		register(AllBlocks.WATER_WHEEL_STRUCTURAL.get(), WaterWheelStructuralModel::single);
		register(AllBlocks.FLUID_PIPE.get(), PipeAttachmentModel::new);
		register(AllBlocks.ENCASED_FLUID_PIPE.get(), PipeAttachmentModel::encased);
		register(AllBlocks.GLASS_FLUID_PIPE.get(), PipeAttachmentModel::new);
		register(AllBlocks.MECHANICAL_PUMP.get(), PipeAttachmentModel::new);
		register(AllBlocks.FLUID_VALVE.get(), PipeAttachmentModel::new);
		register(AllBlocks.SMART_FLUID_PIPE.get(), PipeAttachmentModel::new);
		register(AllBlocks.FLUID_TANK.get(), FluidTankModel::standard);
		register(AllBlocks.CREATIVE_FLUID_TANK.get(), FluidTankModel::creative);
		register(AllBlocks.METAL_GIRDER.get(), ConnectedGirderModel::new);
		register(AllBlocks.METAL_GIRDER_ENCASED_SHAFT.get(), ConnectedGirderModel::new);
		register(AllBlocks.TABLE_CLOTH, TableClothModel::new);
		register(AllBlocks.ANDESITE_TABLE_CLOTH.get(), TableClothModel::new);
		register(AllBlocks.BRASS_TABLE_CLOTH.get(), TableClothModel::new);
		register(AllBlocks.COPPER_TABLE_CLOTH.get(), TableClothModel::new);
		register(AllBlocks.FACTORY_GAUGE.get(), FactoryPanelModel::new);
		register(AllBlocks.COPYCAT_STEP.get(), CopycatStepModel::new);
		register(AllBlocks.COPYCAT_PANEL.get(), CopycatPanelModel::new);
	}
}
