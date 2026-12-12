package com.simibubi.create;

import java.util.ArrayList;
import java.util.List;

import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.KeyMapping.Category;
import net.minecraft.resources.Identifier;


public class AllKeys {
	public static final List<KeyMapping> ALL = new ArrayList<>();
	public static final Category CATEGORY = Category.register(Identifier.fromNamespaceAndPath(Create.ID, "binding"));
	public static final KeyMapping TOOL_MENU = register("toolmenu", InputConstants.KEY_LALT);
	public static final KeyMapping TOOLBELT = register("toolbelt", InputConstants.KEY_LALT);
	public static final KeyMapping ROTATE_MENU = register("rotate_menu", InputConstants.UNKNOWN.getValue());
	public static final KeyMapping SHIFT_MODIFIER = register("shift_modifier", InputConstants.KEY_LSHIFT);
	public static final KeyMapping CTRL_MODIFIER = register("ctrl_modifier", InputConstants.KEY_LCONTROL);
	public static final KeyMapping ALT_MODIFIER = register("alt_modifier", InputConstants.KEY_LALT);

	private static KeyMapping register(String name, int code) {
		KeyMapping key = new KeyMapping("create.keyinfo." + name, code, CATEGORY);
		ALL.add(key);
		return key;
	}

	public static void register() {
	}

	/**
	 * Whether the key bound to Create's shift modifier is held. Players can move it off shift, for keyboards where
	 * that is awkward.
	 */
	public static boolean shiftDown() {
		return isModifierDown(SHIFT_MODIFIER);
	}

	public static boolean ctrlDown() {
		return isModifierDown(CTRL_MODIFIER);
	}

	public static boolean altDown() {
		return isModifierDown(ALT_MODIFIER);
	}

	/**
	 * Reads the bound key itself rather than the mapping's state, which the game stops updating while a screen is
	 * open.
	 */
	private static boolean isModifierDown(KeyMapping mapping) {
		if (mapping.isUnbound()) {
			return false;
		}
		InputConstants.Key key = InputConstants.getKey(mapping.saveString());
		if (key.getType() == InputConstants.Type.KEYBOARD) {
			return InputConstants.isKeyDown(key.getValue());
		}
		return mapping.isDown();
	}
}
