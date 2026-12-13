package com.simibubi.create.content.logistics.packager;

import java.util.function.Supplier;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.api.packager.unpacking.UnpackingHandler;
import com.simibubi.create.api.packager.unpacking.VoidingUnpackingHandler;
import com.simibubi.create.impl.unpacking.BasinUnpackingHandler;
import com.simibubi.create.impl.unpacking.CrafterUnpackingHandler;
import com.simibubi.create.impl.unpacking.DefaultUnpackingHandler;

import net.minecraft.world.level.block.Block;

public class AllUnpackingHandlers {
	public static final UnpackingHandler DEFAULT = new DefaultUnpackingHandler();
	public static final UnpackingHandler BASIN = register(AllBlocks.BASIN.get(), BasinUnpackingHandler::new);
	public static final UnpackingHandler CREATIVE_CRATE = register(
		AllBlocks.CREATIVE_CRATE.get(),
		VoidingUnpackingHandler::new
	);
	public static final UnpackingHandler MECHANICAL_CRAFTER = register(
		AllBlocks.MECHANICAL_CRAFTER.get(),
		CrafterUnpackingHandler::new
	);

	public static UnpackingHandler register(Block block, Supplier<UnpackingHandler> factory) {
		UnpackingHandler handler = factory.get();
		UnpackingHandler.REGISTRY.register(block, handler);
		return handler;
	}

	public static void register() {
	}
}
