package com.simibubi.create.datafix;

import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;

import com.mojang.datafixers.DataFixer;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.DoubleTag;
import net.minecraft.nbt.IntArrayTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;

/**
 * Rewrites Create 6's 1.21.1 block entity and entity layouts into Create Beta's, for the fields whose shape changed.
 * Runs once on each Create compound of an old save, after vanilla payloads inside it were fixed.
 */
final class LegacyLayouts {
	private static final Set<String> CONTRAPTION_ENTITIES = Set.of(
		"create:contraption",
		"create:stationary_contraption",
		"create:gantry_contraption",
		"create:carriage_contraption"
	);
	private static final List<String> TANK_LISTS = List.of("Tanks", "InputTanks", "OutputTanks");
	private static final String MINECART_CONTROLLER = "create:minecart_controller";
	private static final int BLUEPRINT_SLOTS = 11;

	private LegacyLayouts() {
	}

	static void convert(DataFixer fixer, CompoundTag tag, int from, int to) {
		String id = tag.getStringOr("id", "");
		LegacyNbt.text(fixer, tag, "CustomName", from, to);
		if (CONTRAPTION_ENTITIES.contains(id)) {
			LegacyNbt.lowercase(tag, "Axis");
			LegacyNbt.lowercase(tag, "InitialOrientation");
			LegacyNbt.lowercase(tag, "GantryAxis");
			tag.getCompound("Contraption").ifPresent(LegacyLayouts::contraption);
			return;
		}
		if (id.equals("create:crafting_blueprint")) {
			blueprint(tag);
			return;
		}
		for (String key : TANK_LISTS) {
			for (CompoundTag tank : LegacyNbt.compounds(tag, key)) {
				tank(tank);
			}
		}
		displayLink(tag);
		if (tag.get("OutputBuffer") instanceof CompoundTag buffer) {
			tag.remove("OutputBuffer");
			tag.put("Inventory", stacks(buffer, false));
		}
		switch (id) {
			case "create:basin" -> basin(tag);
			case "create:millstone" -> millstone(tag);
			case "create:mechanical_crafter" -> crafter(tag);
			case "create:stock_ticker" -> rename(tag, "ReceivedPayments", "Inventory");
			case "create:saw", "create:crushing_wheel_controller" -> processingInventory(tag);
			case "create:chain_conveyor" -> chainConveyor(tag);
			case "create:nixie_tube" -> nixie(fixer, tag, from, to);
			case "create:flap_display" -> flapDisplay(fixer, tag, from, to);
			case "create:track_station" -> LegacyNbt.text(fixer, tag, "PrevTrainName", from, to);
			default -> {
			}
		}
	}

	/**
	 * Create data that original kept on vanilla entities through NeoForge: minecart couplings and a player's toolbox
	 * bindings. Beta keeps both on the entity itself.
	 */
	static void vanillaCompound(CompoundTag entity) {
		minecartController(entity);
		Tag toolboxes = takePersistent(entity, "CreateToolboxData");
		if (toolboxes != null) {
			entity.put("CreateToolboxData", toolboxes);
		}
	}

	/**
	 * Removes and returns a value from NeoForge's persistent entity data, dropping the holder once it is empty.
	 */
	private static Tag takePersistent(CompoundTag entity, String key) {
		if (!(entity.get("NeoForgeData") instanceof CompoundTag forgeData) || forgeData.get(key) == null) {
			return null;
		}
		Tag value = forgeData.get(key);
		forgeData.remove(key);
		if (forgeData.isEmpty()) {
			entity.remove("NeoForgeData");
		}
		return value;
	}

	/**
	 * A blueprint kept its wall block as TileX/Y/Z, which vanilla only renames to block_pos for its own hanging entities.
	 * It also kept each section's recipe grid as an item handler in NeoForge's persistent data, with one icon
	 * flag for all of them; Beta keeps every section as its full slot list plus its own flag.
	 */
	private static void blueprint(CompoundTag tag) {
		LegacyNbt.direction3D(tag, "Orientation");
		if (tag.contains("TileX") && !tag.contains("block_pos")) {
			int[] pos = {tag.getIntOr("TileX", 0), tag.getIntOr("TileY", 0), tag.getIntOr("TileZ", 0)};
			tag.remove("TileX");
			tag.remove("TileY");
			tag.remove("TileZ");
			tag.put("block_pos", new IntArrayTag(pos));
		}
		if (!(takePersistent(tag, "Recipes") instanceof CompoundTag old)) {
			return;
		}
		boolean inferredIcon = old.getBooleanOr("InferredIcon", false);
		CompoundTag recipes = new CompoundTag();
		for (String key : old.keySet()) {
			if (old.get(key) instanceof CompoundTag handler) {
				CompoundTag section = new CompoundTag();
				ListTag slots = stacks(handler, true);
				while (slots.size() < BLUEPRINT_SLOTS) {
					slots.add(new CompoundTag());
				}
				section.put("Inventory", slots);
				section.putBoolean("InferredIcon", inferredIcon);
				recipes.put(key, section);
			}
		}
		tag.put("Recipes", recipes);
	}

	private static void minecartController(CompoundTag entity) {
		Optional<CompoundTag> attachments = entity.getCompound("neoforge:attachments");
		if (attachments.isEmpty() || !(attachments.get().get(MINECART_CONTROLLER) instanceof CompoundTag old)) {
			return;
		}
		attachments.get().remove(MINECART_CONTROLLER);
		if (attachments.get().isEmpty()) {
			entity.remove("neoforge:attachments");
		}
		CompoundTag stallData = new CompoundTag();
		old.getCompound("InternalStallData").ifPresent(data -> stallData.put("first", stall(data)));
		old.getCompound("StallData").ifPresent(data -> stallData.put("second", stall(data)));
		CompoundTag couplings = new CompoundTag();
		old.getCompound("MainCoupling").ifPresent(data -> couplings.put("first", coupling(data)));
		old.getCompound("ConnectedCoupling").ifPresent(data -> couplings.put("second", coupling(data)));
		CompoundTag controller = new CompoundTag();
		controller.put("stallData", stallData);
		controller.put("couplings", couplings);
		entity.put(MINECART_CONTROLLER, controller);
	}

	private static CompoundTag stall(CompoundTag old) {
		CompoundTag stall = new CompoundTag();
		copy(old, "Pos", stall, "position");
		copy(old, "Motion", stall, "motion");
		stall.putFloat("yaw", old.getFloatOr("Yaw", 0));
		stall.putFloat("pitch", old.getFloatOr("Pitch", 0));
		return stall;
	}

	private static CompoundTag coupling(CompoundTag old) {
		CompoundTag coupling = new CompoundTag();
		copy(old, "Main", coupling, "mainCartID");
		copy(old, "Connected", coupling, "connectedCartID");
		coupling.putFloat("length", old.getFloatOr("Length", 0));
		coupling.putBoolean("contraption", old.getBooleanOr("Contraption", false));
		return coupling;
	}

	private static void contraption(CompoundTag contraption) {
		if (contraption.get("Passengers") instanceof ListTag passengers) {
			CompoundTag seats = new CompoundTag();
			for (Tag entry : passengers) {
				if (entry instanceof CompoundTag passenger) {
					LegacyNbt.uuidString(passenger.get("Id")).ifPresent(id -> seats.putInt(id, passenger.getIntOr("Seat", 0)));
				}
			}
			contraption.put("Passengers", seats);
		}
		if (contraption.get("SubContraptions") instanceof ListTag subContraptions) {
			CompoundTag stabilized = new CompoundTag();
			for (Tag entry : subContraptions) {
				if (!(entry instanceof CompoundTag sub)) {
					continue;
				}
				CompoundTag location = sub.getCompoundOrEmpty("Location");
				Optional<String> id = LegacyNbt.uuidString(sub.get("Id"));
				if (id.isEmpty() || location.get("Pos") == null) {
					continue;
				}
				CompoundTag face = new CompoundTag();
				face.put("pos", location.get("Pos"));
				face.putString("direction", location.getStringOr("Face", "DOWN").toLowerCase(Locale.ROOT));
				stabilized.put(id.get(), face);
			}
			contraption.put("SubContraptions", stabilized);
		}
		LegacyNbt.mapList(contraption, "Superglue", LegacyLayouts::box);
		LegacyNbt.direction3D(contraption, "Orientation");
		LegacyNbt.lowercase(contraption, "AssemblyDirection");
		LegacyNbt.direction3D(contraption, "facing");
		if (contraption.get("Column") instanceof CompoundTag column && column.get("X") != null) {
			CompoundTag coords = new CompoundTag();
			coords.putInt("x", column.getIntOr("X", 0));
			coords.putInt("z", column.getIntOr("Z", 0));
			coords.putString("side", column.getStringOr("Side", "north").toLowerCase(Locale.ROOT));
			contraption.put("Column", coords);
		}
	}

	/**
	 * A minecart contraption picked up as an item keeps its whole contraption in a component, oriented like the
	 * entity it came from.
	 */
	static void minecartContraptionItem(CompoundTag data) {
		LegacyNbt.lowercase(data, "InitialOrientation");
		contraption(data);
	}

	private static Tag box(Tag entry) {
		if (!(entry instanceof CompoundTag glue) || !(glue.get("From") instanceof ListTag from) || !(glue.get("To") instanceof ListTag to)) {
			return entry;
		}
		ListTag box = new ListTag();
		for (ListTag corner : List.of(from, to)) {
			for (int i = 0; i < 3; i++) {
				box.add(DoubleTag.valueOf(corner.getDoubleOr(i, 0)));
			}
		}
		return box;
	}

	/**
	 * Create 6 nested a tank's fluid as {@code TankContent:{Fluid:..}} and its level animation as {@code Level:{..}}.
	 */
	private static void tank(CompoundTag tank) {
		if (tank.get("TankContent") instanceof CompoundTag content && content.get("Fluid") instanceof CompoundTag fluid) {
			tank.put("TankContent", fluid);
		}
		if (tank.get("Level") instanceof CompoundTag level) {
			tank.remove("Level");
			for (String key : level.keySet()) {
				tank.put(key, level.get(key));
			}
		}
	}

	/**
	 * The old processing inventory was one compound holding slot-tagged stacks and the recipe timers; Beta keeps a
	 * plain list of every slot and the timers next to it.
	 */
	private static void processingInventory(CompoundTag tag) {
		if (!(tag.get("Inventory") instanceof CompoundTag old)) {
			return;
		}
		tag.put("Inventory", stacks(old, true));
		for (String key : List.of("ProcessingTime", "RecipeTime", "AppliedRecipe")) {
			copy(old, key, tag, key);
		}
	}

	/**
	 * The stacks of an old item handler compound ({@code Items} with slot numbers, and {@code Size}) in slot order,
	 * with empty slots kept as empty compounds or left out.
	 */
	private static ListTag stacks(CompoundTag handler, boolean keepEmpty) {
		int size = Math.max(handler.getIntOr("Size", 0), 0);
		CompoundTag[] slots = new CompoundTag[size];
		for (CompoundTag item : LegacyNbt.compounds(handler, "Items")) {
			int slot = item.getIntOr("Slot", -1);
			if (slot >= 0 && slot < size) {
				CompoundTag stack = item.copy();
				stack.remove("Slot");
				slots[slot] = stack;
			}
		}
		ListTag list = new ListTag();
		for (CompoundTag slot : slots) {
			if (slot != null) {
				list.add(slot);
			} else if (keepEmpty) {
				list.add(new CompoundTag());
			}
		}
		return list;
	}

	private static void basin(CompoundTag tag) {
		if (!(tag.get("InputItems") instanceof CompoundTag input) || !(tag.get("OutputItems") instanceof CompoundTag output)) {
			return;
		}
		tag.remove("InputItems");
		tag.remove("OutputItems");
		CompoundTag inventory = new CompoundTag();
		inventory.put("Input", stacks(input, false));
		inventory.put("Output", stacks(output, false));
		tag.put("Inventory", inventory);
	}

	/**
	 * Beta keeps the millstone's input slot first (even when empty), then the filled output slots.
	 */
	private static void millstone(CompoundTag tag) {
		if (!(tag.get("InputInventory") instanceof CompoundTag input) || !(tag.get("OutputInventory") instanceof CompoundTag output)) {
			return;
		}
		tag.remove("InputInventory");
		tag.remove("OutputInventory");
		ListTag inventory = new ListTag();
		ListTag first = stacks(input, true);
		inventory.add(first.isEmpty() ? new CompoundTag() : first.get(0));
		inventory.addAll(stacks(output, false));
		tag.put("Inventory", inventory);
	}

	private static void crafter(CompoundTag tag) {
		if (tag.get("Inventory") instanceof CompoundTag old) {
			tag.remove("Inventory");
			ListTag stacks = stacks(old, false);
			if (!stacks.isEmpty()) {
				tag.put("Stack", stacks.get(0));
			}
		}
	}

	private static void rename(CompoundTag tag, String from, String to) {
		Tag value = tag.get(from);
		if (value != null && tag.get(to) == null) {
			tag.remove(from);
			tag.put(to, value);
		}
	}

	/**
	 * Display targets kept which link owns each line in NeoForge's persistent data, as packed positions; Beta keeps
	 * them on the block entity itself.
	 */
	private static void displayLink(CompoundTag tag) {
		if (!(tag.get("NeoForgeData") instanceof CompoundTag forgeData) || !(forgeData.get("DisplayLink") instanceof CompoundTag old)) {
			return;
		}
		forgeData.remove("DisplayLink");
		if (forgeData.isEmpty()) {
			tag.remove("NeoForgeData");
		}
		CompoundTag lines = new CompoundTag();
		for (String key : old.keySet()) {
			old.getLong(key).ifPresent(packed -> {
				BlockPos pos = BlockPos.of(packed);
				lines.putIntArray(key, new int[]{pos.getX(), pos.getY(), pos.getZ()});
			});
		}
		if (!lines.isEmpty()) {
			tag.put("DisplayLink", lines);
		}
	}

	private static void chainConveyor(CompoundTag tag) {
		if (!(tag.get("TravellingPackages") instanceof ListTag travelling)) {
			return;
		}
		ListTag keys = new ListTag();
		ListTag values = new ListTag();
		for (Tag entry : travelling) {
			if (entry instanceof CompoundTag target && target.get("Target") != null) {
				keys.add(target.get("Target"));
				values.add(target.get("Packages") instanceof ListTag packages ? packages : new ListTag());
			}
		}
		tag.put("TravellingPackages", LegacyNbt.keyValues(keys, values));
	}

	/**
	 * Old nixie tubes kept the raw JSON (which may hold placeholders) beside a parsed copy; Beta parses on display.
	 */
	private static void nixie(DataFixer fixer, CompoundTag tag, int from, int to) {
		if (tag.get("RawCustomText") instanceof Tag raw) {
			tag.put("CustomText", raw);
			tag.remove("RawCustomText");
		}
		LegacyNbt.text(fixer, tag, "CustomText", from, to);
	}

	private static void flapDisplay(DataFixer fixer, CompoundTag tag, int from, int to) {
		for (String key : List.copyOf(tag.keySet())) {
			if (key.startsWith("Display") && tag.get(key) instanceof CompoundTag display) {
				for (CompoundTag section : LegacyNbt.compounds(display, "Sections")) {
					LegacyNbt.text(fixer, section, "Text", from, to);
				}
			}
		}
	}

	private static void copy(CompoundTag from, String fromKey, CompoundTag to, String toKey) {
		Tag value = from.get(fromKey);
		if (value != null) {
			to.put(toKey, value);
		}
	}
}
