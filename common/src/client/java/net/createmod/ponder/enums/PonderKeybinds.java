package net.createmod.ponder.enums;

import static net.createmod.ponder.Ponder.MOD_ID;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.InputConstants.Key;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.KeyMapping.Category;
import net.minecraft.resources.Identifier;

public class PonderKeybinds {
	/**
	 * A compile-time constant, so reading it never loads this class. Loading it creates key mappings, which must not
	 * happen while vanilla loops over them.
	 */
	public static final String PONDER_NAME = "key.ponder.ponder";
	public static final Category CATEGORY = Category.register(Identifier.fromNamespaceAndPath(MOD_ID, "binding"));
	public static final KeyMapping PONDER = register(PONDER_NAME, InputConstants.KEY_W);

	private static KeyMapping register(String name, int defaultKey) {
		KeyMapping keyBinding = new KeyMapping(
			name,
			InputConstants.UNKNOWN.getValue(),
			CATEGORY
		);
		Key key = InputConstants.Type.KEYBOARD.getOrCreate(defaultKey);
		keyBinding.defaultKey = key;
		keyBinding.setKey(key);
		return keyBinding;
	}

	public static void register() {
	}
}
