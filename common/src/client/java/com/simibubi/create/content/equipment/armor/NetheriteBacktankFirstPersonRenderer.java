package com.simibubi.create.content.equipment.armor;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.AllItems;
import com.simibubi.create.CreateClient;

import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.resources.Identifier;

public class NetheriteBacktankFirstPersonRenderer {
	private static final Identifier BACKTANK_ARMOR_LOCATION = CreateClient.asResource(
		"textures/models/armor/netherite_diving_arm.png");

	@Nullable
	public static Identifier getHandTexture(AvatarRenderState state) {
		if (AllItems.NETHERITE_BACKTANK.isIn(state.chestEquipment)) {
			return BACKTANK_ARMOR_LOCATION;
		}
		return null;
	}
}
