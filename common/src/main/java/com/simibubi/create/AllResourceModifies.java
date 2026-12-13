package com.simibubi.create;

import static com.simibubi.create.infrastructure.resources.ResourceLoader.registerBlockTransformer;
import static com.simibubi.create.infrastructure.resources.ResourceLoader.registerEnchantment;

import com.simibubi.create.AllTags.AllItemTags;
import com.simibubi.create.infrastructure.resources.AxeModify;
import com.simibubi.create.infrastructure.resources.BlockTransformerModify;
import com.simibubi.create.infrastructure.resources.EnchantmentModify;

import net.minecraft.resources.Identifier;

public class AllResourceModifies {
	public static BlockTransformerModify AXE = registerBlockTransformer(
		Identifier.withDefaultNamespace("axe"),
		new AxeModify()
	);
	public static EnchantmentModify KNOCKBACK = registerEnchantment(
		Identifier.withDefaultNamespace("knockback"),
		EnchantmentModify.allow(AllItemTags.ENCHANTMENT_KNOCKBACK.tag)
	);
	public static EnchantmentModify LOOTING = registerEnchantment(
		Identifier.withDefaultNamespace("looting"),
		EnchantmentModify.allow(AllItemTags.ENCHANTMENT_LOOTING.tag)
	);
	public static EnchantmentModify MENDING = registerEnchantment(
		Identifier.withDefaultNamespace("mending"),
		EnchantmentModify.deny(AllItemTags.ENCHANTMENT_DENY_MENDING.tag)
	);
	public static EnchantmentModify UNBREAKING = registerEnchantment(
		Identifier.withDefaultNamespace("unbreaking"),
		EnchantmentModify.deny(AllItemTags.ENCHANTMENT_DENY_UNBREAKING.tag)
	);
	public static EnchantmentModify INFINITY = registerEnchantment(
		Identifier.withDefaultNamespace("infinity"),
		EnchantmentModify.deny(AllItemTags.ENCHANTMENT_DENY_INFINITY.tag)
	);
	public static EnchantmentModify AQUA_AFFINITY = registerEnchantment(
		Identifier.withDefaultNamespace("aqua_affinity"),
		EnchantmentModify.deny(AllItemTags.ENCHANTMENT_DENY_AQUA_AFFINITY.tag)
	);

	public static void register() {
	}
}
