package com.simibubi.create.foundation;

import com.simibubi.create.CreateClient;
import com.simibubi.create.content.contraptions.wrench.RadialWrenchHandler;
import com.simibubi.create.content.equipment.toolbox.ToolboxHandlerClient;

import net.minecraft.client.Minecraft;
import net.minecraft.client.input.KeyEvent;

/**
 * Key presses and releases Create reacts to while no screen is open, after the game has updated its key mappings.
 */
public class KeyInputHandler {
	public static void onKey(Minecraft minecraft, KeyEvent input, boolean pressed) {
		if (minecraft.gui.screen() != null) {
			return;
		}
		if (CreateClient.SCHEMATIC_HANDLER.onKeyInput(input, pressed)) {
			return;
		}
		if (ToolboxHandlerClient.onKeyInput(minecraft, input)) {
			return;
		}
		RadialWrenchHandler.onKeyInput(minecraft, input, pressed);
	}
}
