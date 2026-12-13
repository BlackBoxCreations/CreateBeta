package com.simibubi.create.content.equipment.wrench;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.kinetics.base.DirectionalKineticBlock;
import com.simibubi.create.content.kinetics.base.HorizontalAxisKineticBlock;
import com.simibubi.create.content.kinetics.base.HorizontalKineticBlock;
import com.simibubi.create.content.kinetics.base.RotatedPillarKineticBlock;
import com.simibubi.create.content.kinetics.transmission.sequencer.SequencedGearshiftBlock;
import com.simibubi.create.content.redstone.DirectedDirectionalBlock;

import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.HopperBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;

/**
 * Which block properties the radial wrench menu may change, and which blocks it leaves alone.
 * <p>
 * Lives on both sides: the menu reads it to build its options, and the server checks submitted states against it so
 * a modified client can't use the menu to set arbitrary block states.
 */
public class RadialWrenchRules {
	public static final Map<Property<?>, String> VALID_PROPERTIES = new HashMap<>();
	public static final Set<Identifier> BLOCK_BLACKLIST = new HashSet<>();

	static {
		registerRotationProperty(RotatedPillarKineticBlock.AXIS, "Axis");
		registerRotationProperty(DirectionalKineticBlock.FACING, "Facing");
		registerRotationProperty(HorizontalAxisKineticBlock.HORIZONTAL_AXIS, "Axis");
		registerRotationProperty(HorizontalKineticBlock.HORIZONTAL_FACING, "Facing");
		registerRotationProperty(HopperBlock.FACING, "Facing");
		registerRotationProperty(DirectedDirectionalBlock.TARGET, "Target");
		registerRotationProperty(SequencedGearshiftBlock.VERTICAL, "Vertical");

		registerBlacklistedBlock(BuiltInRegistries.BLOCK.getKey(AllBlocks.LARGE_WATER_WHEEL.get()));
		registerBlacklistedBlock(BuiltInRegistries.BLOCK.getKey(AllBlocks.WATER_WHEEL_STRUCTURAL.get()));
	}

	public static void registerRotationProperty(Property<?> property, String label) {
		VALID_PROPERTIES.putIfAbsent(property, label);
	}

	public static void registerBlacklistedBlock(Identifier location) {
		BLOCK_BLACKLIST.add(location);
	}

	/**
	 * True when the menu could have produced {@code requested} from {@code current}: same block, not blacklisted, and
	 * only one rotation-like property changed. Properties registered from client-only code are still accepted if they
	 * hold a direction or an axis.
	 */
	public static boolean isAllowedChange(BlockState current, BlockState requested) {
		if (current.getBlock() != requested.getBlock()) {
			return false;
		}
		if (BLOCK_BLACKLIST.contains(BuiltInRegistries.BLOCK.getKey(current.getBlock()))) {
			return false;
		}
		Property<?> changed = null;
		for (Property<?> property : current.getProperties()) {
			if (current.getValue(property).equals(requested.getValue(property))) {
				continue;
			}
			if (changed != null) {
				return false;
			}
			changed = property;
		}
		if (changed == null) {
			return true;
		}
		Class<?> type = changed.getValueClass();
		return VALID_PROPERTIES.containsKey(changed) || type == Direction.class || type == Direction.Axis.class;
	}
}
