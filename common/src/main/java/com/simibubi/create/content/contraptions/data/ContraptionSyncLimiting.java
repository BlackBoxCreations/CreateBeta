package com.simibubi.create.content.contraptions.data;

import com.simibubi.create.compat.Mods;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.util.Util;

public class ContraptionSyncLimiting {
	/**
	 * Contraption entity sync is limited by the clientbound custom payload limit, since that's what Forge's
	 * extended spawn packet uses. The NBT limit is irrelevant since it's bypassed on deserialization.
	 */
	public static final int SIZE_LIMIT = 1_048_576;

	public static final int PACKET_FIXER_LIMIT = SIZE_LIMIT * 100;
	public static final int XL_PACKETS_LIMIT = Integer.MAX_VALUE;

	public static final int BUFFER = 20_000;

	public static final int LIMIT = Util.make(() -> {
		if (Mods.PACKETFIXER.isLoaded()) {
			return PACKET_FIXER_LIMIT;
		}

		return SIZE_LIMIT;
	}) - BUFFER;

	public static void writeSafe(CompoundTag compound, FriendlyByteBuf dst) {
		int writerIndexBefore = dst.writerIndex();
		dst.writeNbt(compound);

		if (dst.writerIndex() - writerIndexBefore > LIMIT) {
			dst.writerIndex(writerIndexBefore);
			dst.writeNbt(null);
		}
	}
}