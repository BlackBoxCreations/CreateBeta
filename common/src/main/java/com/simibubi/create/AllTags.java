package com.simibubi.create;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.api.contraption.ContraptionType;
import com.simibubi.create.api.contraption.storage.item.MountedItemStorageType;
import com.simibubi.create.api.registry.CreateRegistries;

import net.createmod.catnip.lang.Lang;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.BlockItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;

public class AllTags {

	public enum NameSpace {
		MOD(Create.ID),
		COMMON("c"),
		TIC("tconstruct"),
		QUARK("quark"),
		GS("galosphere"),
		CURIOS("curios");

		public final String id;

		NameSpace(String id) {
			this.id = id;
		}

		public Identifier id(String path) {
			return Identifier.fromNamespaceAndPath(this.id, path);
		}

		public Identifier id(Enum<?> entry, @Nullable String pathOverride) {
			return this.id(pathOverride != null ? pathOverride : Lang.asId(entry.name()));
		}
	}

	public enum AllRecipeSerializerTags {
		AUTOMATION_IGNORE;

		public final TagKey<RecipeSerializer<?>> tag;

		AllRecipeSerializerTags() {
			this(NameSpace.MOD);
		}

		AllRecipeSerializerTags(NameSpace namespace) {
			this(namespace, null);
		}

		AllRecipeSerializerTags(NameSpace namespace, @Nullable String pathOverride) {
			this.tag = TagKey.create(Registries.RECIPE_SERIALIZER, namespace.id(this, pathOverride));
		}

		public boolean matches(RecipeSerializer<?> recipeSerializer) {
			return BuiltInRegistries.RECIPE_SERIALIZER.wrapAsHolder(recipeSerializer).is(tag);
		}
	}
	public enum AllBlockTags {
		CASING(AllBlockItemTags.CASING.block()),
		SEATS(AllBlockItemTags.SEATS.block()),
		POSTBOXES(AllBlockItemTags.POSTBOXES.block()),
		TABLE_CLOTHS(AllBlockItemTags.TABLE_CLOTHS.block()),
		TOOLBOXES(AllBlockItemTags.TOOLBOXES.block()),
		TRACKS(AllBlockItemTags.TRACKS.block()),
		VALVE_HANDLES(AllBlockItemTags.VALVE_HANDLES.block()),
		SAPLINGS(BlockItemTags.SAPLINGS.block()),
		BRITTLE(create("brittle")),
		COPYCAT_ALLOW(create("copycat_allow")),
		COPYCAT_DENY(create("copycat_deny")),
		FAN_PROCESSING_CATALYSTS_BLASTING(create("fan_processing_catalysts/blasting")),
		FAN_PROCESSING_CATALYSTS_HAUNTING(create("fan_processing_catalysts/haunting")),
		FAN_PROCESSING_CATALYSTS_SMOKING(create("fan_processing_catalysts/smoking")),
		FAN_PROCESSING_CATALYSTS_SPLASHING(create("fan_processing_catalysts/splashing")),
		FAN_TRANSPARENT(create("fan_transparent")),
		GIRDABLE_TRACKS(create("girdable_tracks")),
		MOVABLE_EMPTY_COLLIDER(create("movable_empty_collider")),
		NON_MOVABLE(create("non_movable")),
		NON_BREAKABLE(create("non_breakable")),
		PASSIVE_BOILER_HEATERS(create("passive_boiler_heaters")),
		SAFE_NBT(create("safe_nbt")),
		TREE_ATTACHMENTS(create("tree_attachments")),
		WINDMILL_SAILS(create("windmill_sails")),
		WRENCH_PICKUP(create("wrench_pickup")),
		CHEST_MOUNTED_STORAGE(create("chest_mounted_storage")),
		SIMPLE_MOUNTED_STORAGE(create("simple_mounted_storage")),
		FALLBACK_MOUNTED_STORAGE_BLACKLIST(create("fallback_mounted_storage_blacklist")),
		ROOTS(create("roots")),
		SUGAR_CANE_VARIANTS(create("sugar_cane_variants")),
		NON_HARVESTABLE(create("non_harvestable")),
		SINGLE_BLOCK_INVENTORIES(create("single_block_inventories")),
		PLOUGH_WHITELIST(create("plough_whitelist")),
		PLOUGH_BLACKLIST(create("plough_blacklist")),
		CORALS(create("corals")),
		RELOCATION_NOT_SUPPORTED(create("c", "relocation_not_supported")),
		CARDBOARD_STORAGE_BLOCKS(create("c", "storage_blocks/cardboard")),
		ANDESITE_ALLOY_STORAGE_BLOCKS(create("c", "storage_blocks/andesite_alloy")),
		SLIMY_LOGS(create("tconstruct", "slimy_logs")),
		NON_DOUBLE_DOOR(create("quark", "non_double_door"));

		public final TagKey<Block> tag;

		AllBlockTags(TagKey<Block> tag) {
			this.tag = tag;
		}

		public boolean matches(Block block) {
			return block.builtInRegistryHolder().is(tag);
		}

		public boolean matches(ItemStack stack) {
			return stack != null && stack.getItem() instanceof BlockItem blockItem && matches(blockItem.getBlock());
		}

		public boolean matches(BlockState state) {
			return state.is(tag);
		}

		private static TagKey<Block> create(String name) {
			return TagKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(Create.ID, name));
		}

		private static TagKey<Block> create(String namespace, String name) {
			return TagKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(namespace, name));
		}
	}

	public enum AllItemTags {
		CASING(AllBlockItemTags.CASING.item()),
		SEATS(AllBlockItemTags.SEATS.item()),
		POSTBOXES(AllBlockItemTags.POSTBOXES.item()),
		TABLE_CLOTHS(AllBlockItemTags.TABLE_CLOTHS.item()),
		TOOLBOXES(AllBlockItemTags.TOOLBOXES.item()),
		TRACKS(AllBlockItemTags.TRACKS.item()),
		VALVE_HANDLES(AllBlockItemTags.VALVE_HANDLES.item()),
		DOORS(BlockItemTags.DOORS.item()),
		BLAZE_BURNER_FUEL_REGULAR(create("blaze_burner_fuel/regular")),
		BLAZE_BURNER_FUEL_SPECIAL(create("blaze_burner_fuel/special")),
		CONTRAPTION_CONTROLLED(create("contraption_controlled")),
		CREATE_INGOTS(create("create_ingots")),
		CRUSHED_RAW_MATERIALS(create("crushed_raw_materials")),
		INVALID_FOR_TRACK_PAVING(create("invalid_for_track_paving")),
		DEPLOYABLE_DRINK(create("deployable_drink")),
		PRESSURIZED_AIR_SOURCES(create("pressurized_air_sources")),
		SANDPAPER(create("sandpaper")),
		DYED_TABLE_CLOTHS(create("dyed_table_cloths")),
		PULPIFIABLE(create("pulpifiable")),
		SLEEPERS(create("sleepers")),
		PACKAGES(create("packages")),
		CHAIN_RIDEABLE(create("chain_rideable")),
		UPRIGHT_ON_BELT(create("upright_on_belt")),
		NOT_UPRIGHT_ON_BELT(create("not_upright_on_belt")),
		NOT_POTION(create("not_potion")),
		DISPENSE_BEHAVIOR_WRAP_BLACKLIST(create("dispense_behavior_wrap_blacklist")),
		REPAIRS_COPPER_ARMOR(create("repairs_copper_armor")),
		REPAIRS_CARDBOARD_ARMOR(create("repairs_cardboard_armor")),
		ENCHANTMENT_KNOCKBACK(create("enchantment/knockback")),
		ENCHANTMENT_LOOTING(create("enchantment/looting")),
		ENCHANTMENT_DENY_MENDING(create("enchantment/deny_mending")),
		ENCHANTMENT_DENY_UNBREAKING(create("enchantment/deny_unbreaking")),
		ENCHANTMENT_DENY_INFINITY(create("enchantment/deny_infinity")),
		ENCHANTMENT_DENY_AQUA_AFFINITY(create("enchantment/deny_aqua_affinity")),
		PLATES(create("c", "plates")),
		OBSIDIAN_DUST(create("c", "dusts/obsidian")),
		DYES(create("c", "dyes")),
		SLIME_BALLS(create("c", "slime_balls")),
		TOOLS_WRENCH(create("c", "tools/wrench")),
		OBSIDIAN_PLATES(create("c", "plates/obsidian")),
		CARDBOARD_PLATES(create("c", "plates/cardboard")),
		CERTUS_QUARTZ(create("c", "gems/certus_quartz")),
		AMETRINE_ORES(create("c", "ores/ametrine")),
		ANTHRACITE_ORES(create("c", "ores/anthracite")),
		EMERALDITE_ORES(create("c", "ores/emeraldite")),
		LIGNITE_ORES(create("c", "ores/lignite")),
		CARDBOARD_STORAGE_BLOCKS(create("c", "storage_blocks/cardboard")),
		ANDESITE_ALLOY_STORAGE_BLOCKS(create("c", "storage_blocks/andesite_alloy")),
		CHOCOLATE_BUCKETS(create("c", "buckets/chocolate")),
		HONEY_BUCKETS(create("c", "buckets/honey")),
		FOODS_CHOCOLATE(create("c", "foods/chocolate")),
		DRINKS_TEA(create("c", "drinks/tea")),
		FLOURS(create("c", "flours")),
		WHEAT_FLOURS(create("c", "flours/wheat")),
		FOODS_DOUGH_WHEAT(create("c", "foods/dough/wheat")),
		ALLURITE(create("stone_types/galosphere/allurite")),
		AMETHYST(create("stone_types/galosphere/amethyst")),
		LUMIERE(create("stone_types/galosphere/lumiere")),
		UA_CORAL(create("upgrade_aquatic/coral")),
		CURIOS_HEAD(create("curios", "head"));

		public final TagKey<Item> tag;

		AllItemTags(TagKey<Item> tag) {
			this.tag = tag;
		}

		public boolean matches(Item item) {
			return item.builtInRegistryHolder().is(tag);
		}

		public boolean matches(ItemStack stack) {
			return stack.is(tag);
		}

		private static TagKey<Item> create(String name) {
			return TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(Create.ID, name));
		}

		private static TagKey<Item> create(String namespace, String name) {
			return TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(namespace, name));
		}
	}

	public enum AllFluidTags {
		BOTTOMLESS_ALLOW(create("bottomless/allow")),
		BOTTOMLESS_DENY(create("bottomless/deny")),
		FAN_PROCESSING_CATALYSTS_BLASTING(create("fan_processing_catalysts/blasting")),
		FAN_PROCESSING_CATALYSTS_HAUNTING(create("fan_processing_catalysts/haunting")),
		FAN_PROCESSING_CATALYSTS_SMOKING(create("fan_processing_catalysts/smoking")),
		FAN_PROCESSING_CATALYSTS_SPLASHING(create("fan_processing_catalysts/splashing")),
		MILK(createCommon("milk")),
		TEA(createCommon("tea")),
		CHOCOLATE(createCommon("chocolate")),
		CREOSOTE(createCommon("creosote"));

		public final TagKey<Fluid> tag;

		AllFluidTags(TagKey<Fluid> tag) {
			this.tag = tag;
		}

		public boolean matches(Fluid fluid) {
			return fluid.builtInRegistryHolder().is(tag);
		}

		public boolean matches(FluidState state) {
			return state.is(tag);
		}

		private static TagKey<Fluid> create(String name) {
			return TagKey.create(Registries.FLUID, Identifier.fromNamespaceAndPath(Create.ID, name));
		}

		private static TagKey<Fluid> createCommon(String name) {
			return TagKey.create(Registries.FLUID, Identifier.fromNamespaceAndPath("c", name));
		}
	}

	public enum AllEntityTags {
		BLAZE_BURNER_CAPTURABLE(create("blaze_burner_capturable")),
		IGNORE_SEAT(create("ignore_seat"));

		public final TagKey<EntityType<?>> tag;

		AllEntityTags(TagKey<EntityType<?>> tag) {
			this.tag = tag;
		}

		public boolean matches(EntityType<?> type) {
			return type.builtInRegistryHolder().is(tag);
		}

		public boolean matches(Entity entity) {
			return entity.is(tag);
		}

		private static TagKey<EntityType<?>> create(String name) {
			return TagKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(Create.ID, name));
		}
	}

	public enum AllContraptionTypeTags {
		OPENS_CONTROLS(create("opens_controls")),
		REQUIRES_VEHICLE_FOR_RENDER(create("requires_vehicle_for_render"));

		public final TagKey<ContraptionType> tag;

		AllContraptionTypeTags(TagKey<ContraptionType> tag) {
			this.tag = tag;
		}

		public boolean matches(ContraptionType type) {
			return type.is(tag);
		}

		private static TagKey<ContraptionType> create(String name) {
			return TagKey.create(CreateRegistries.CONTRAPTION_TYPE, Identifier.fromNamespaceAndPath(Create.ID, name));
		}
	}

	public enum AllMountedItemStorageTypeTags {
		INTERNAL(create("internal")),
		FUEL_BLACKLIST(create("fuel_blacklist"));

		public final TagKey<MountedItemStorageType<?>> tag;

		AllMountedItemStorageTypeTags(TagKey<MountedItemStorageType<?>> tag) {
			this.tag = tag;
		}

		public boolean matches(MountedItemStorageType<?> type) {
			return type.is(tag);
		}

		private static TagKey<MountedItemStorageType<?>> create(String name) {
			return TagKey.create(
				CreateRegistries.MOUNTED_ITEM_STORAGE_TYPE,
				Identifier.fromNamespaceAndPath(Create.ID, name)
			);
		}
	}

	public static TagKey<Block> commonBlockTag(String path) {
		return TagKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("c", path));
	}

	public static TagKey<Item> commonItemTag(String path) {
		return TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("c", path));
	}
}
