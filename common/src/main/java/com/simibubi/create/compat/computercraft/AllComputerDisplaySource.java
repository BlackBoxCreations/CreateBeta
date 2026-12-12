package com.simibubi.create.compat.computercraft;

import java.util.List;

import com.simibubi.create.Create;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.api.registry.CreateBuiltInRegistries;
import com.simibubi.create.compat.Mods;
import com.simibubi.create.content.redstone.displayLink.source.ComputerDisplaySource;

import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;


public class AllComputerDisplaySource {
	public static final ComputerDisplaySource COMPUTER = registerDisplay();
	public static final List<Identifier> SUPPORT_BLOCK = List.of(
		Mods.COMPUTERCRAFT.rl("wired_modem_full"),
		Mods.COMPUTERCRAFT.rl("computer_normal"),
		Mods.COMPUTERCRAFT.rl("computer_advanced"),
		Mods.COMPUTERCRAFT.rl("computer_command")
	);

	private static ComputerDisplaySource registerDisplay() {
		return Registry.register(
			CreateBuiltInRegistries.DISPLAY_SOURCE,
			Identifier.fromNamespaceAndPath(Create.ID, "computer"),
			new ComputerDisplaySource()
		);
	}

	public static void register() {
	}

	/**
	 * Lets a CC: Tweaked block act as a display source. Each loader calls this for every block once it exists, as
	 * CC: Tweaked may register its blocks after Create.
	 */
	public static void onBlockRegistered(Identifier id, Block block) {
		if (SUPPORT_BLOCK.contains(id)) {
			DisplaySource.BY_BLOCK.add(block, COMPUTER);
		}
	}
}
