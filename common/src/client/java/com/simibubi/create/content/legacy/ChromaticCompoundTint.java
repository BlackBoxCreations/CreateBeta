package com.simibubi.create.content.legacy;

import org.jspecify.annotations.Nullable;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.createmod.catnip.animation.AnimationTickHolder;
import net.createmod.catnip.theme.Color;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * The shimmer on chromatic compound: each of its three layers drifts between two colours as time passes and the
 * player turns.
 */
public record ChromaticCompoundTint(int layer) implements ItemTintSource {
	public static final Identifier ID = Identifier.fromNamespaceAndPath("create", "chromatic_compound");
	public static final MapCodec<ChromaticCompoundTint> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
		Codec.INT.fieldOf("layer").forGetter(ChromaticCompoundTint::layer)
	).apply(i, ChromaticCompoundTint::new));

	@Override
	public int calculate(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity owner) {
		Player player = Minecraft.getInstance().player;
		float pt = AnimationTickHolder.getPartialTicks();
		float yaw = player == null ? 0 : player.getViewYRot(pt);
		float progress = (float) (yaw / 180 * Math.PI) + (AnimationTickHolder.getRenderTime() / 10f);
		int color = switch (layer) {
			case 0 -> Color.mixColors(ARGB.color(110, 87, 115), ARGB.color(107, 48, 116), (Mth.sin(progress) + 1) / 2);
			case 1 -> Color.mixColors(
				ARGB.color(212, 93, 121),
				ARGB.color(110, 87, 115),
				(Mth.sin((float) (progress + Math.PI)) + 1) / 2
			);
			default -> Color.mixColors(
				ARGB.color(234, 144, 133),
				ARGB.color(212, 93, 121),
				(Mth.sin((float) (progress * 1.5f + Math.PI)) + 1) / 2
			);
		};
		return ARGB.opaque(color);
	}

	@Override
	public MapCodec<ChromaticCompoundTint> type() {
		return CODEC;
	}
}
