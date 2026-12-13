package com.simibubi.create;

import java.util.Map;
import java.util.function.Supplier;

import com.simibubi.create.api.behaviour.display.DisplayTarget;
import com.simibubi.create.api.registry.CreateBuiltInRegistries;
import com.simibubi.create.content.redstone.displayLink.target.DisplayBoardTarget;
import com.simibubi.create.content.redstone.displayLink.target.LecternDisplayTarget;
import com.simibubi.create.content.redstone.displayLink.target.NixieTubeDisplayTarget;
import com.simibubi.create.content.redstone.displayLink.target.SignDisplayTarget;

import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.BlockEntityTypes;


public class AllDisplayTargets {
	public static final SignDisplayTarget SIGN = register("sign", SignDisplayTarget::new);
	public static final LecternDisplayTarget LECTERN = register("lectern", LecternDisplayTarget::new);
	public static final DisplayBoardTarget DISPLAY_BOARD = register("display_board", DisplayBoardTarget::new);
	public static final NixieTubeDisplayTarget NIXIE_TUBE = register("nixie_tube", NixieTubeDisplayTarget::new);

	public static final Map<String, DisplayTarget> LEGACY_NAMES = Map.of(
		"sign_display_target", SIGN,
		"lectern_display_target", LECTERN,
		"display_board_target", DISPLAY_BOARD,
		"nixie_tube_target", NIXIE_TUBE
	);

	private static <T extends DisplayTarget> T register(String id, Supplier<T> factory) {
		return Registry.register(
			CreateBuiltInRegistries.DISPLAY_TARGET,
			Identifier.fromNamespaceAndPath(Create.ID, id),
			factory.get()
		);
	}

	public static void register(DisplayTarget display, Block... blocks) {
		for (Block block : blocks) {
			DisplayTarget.BY_BLOCK.register(block, display);
		}
	}

	public static void register(DisplayTarget display, BlockEntityType<?> type) {
		DisplayTarget.BY_BLOCK_ENTITY.register(type, display);
	}

	public static void register() {
		register(SIGN, BlockEntityTypes.SIGN);
		register(LECTERN, BlockEntityTypes.LECTERN);
		register(DISPLAY_BOARD, AllBlocks.DISPLAY_BOARD.get());
		register(NIXIE_TUBE, AllBlockEntityTypes.NIXIE_TUBE.get());
	}
}
