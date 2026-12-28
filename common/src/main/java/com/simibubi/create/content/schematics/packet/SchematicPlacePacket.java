package com.simibubi.create.content.schematics.packet;

import com.simibubi.create.AllPackets;
import com.simibubi.create.content.schematics.SchematicPrinter;
import com.simibubi.create.foundation.utility.BlockHelper;
import com.simibubi.create.infrastructure.config.AllConfigs;

import net.createmod.catnip.net.base.ServerboundPacketPayload;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

public record SchematicPlacePacket(ItemStack stack) implements ServerboundPacketPayload {
	public static final StreamCodec<RegistryFriendlyByteBuf, SchematicPlacePacket> STREAM_CODEC = ItemStack.STREAM_CODEC.map(SchematicPlacePacket::new,
		SchematicPlacePacket::stack
	);

	@Override
	public void handle(ServerPlayer player) {
		if (!player.isCreative()) {
			return;
		}
		ServerLevel world = player.level();
		SchematicPrinter printer = new SchematicPrinter();
		printer.loadSchematic(this.stack(), world, !player.canUseGameMasterBlocks());
		if (!printer.isLoaded() || printer.isErrored()) {
			return;
		}

		boolean includeAir = AllConfigs.server().schematics.creativePrintIncludesAir.get();

		while (printer.advanceCurrentPos()) {
			if (!printer.shouldPlaceCurrent(world)) {
				continue;
			}

			printer.handleCurrentTarget(
				(pos, state, blockEntity) -> {
					boolean placingAir = state.isAir();
					if (placingAir && !includeAir) {
						return;
					}

					CompoundTag data = BlockHelper.prepareBlockEntityData(world, state, blockEntity);
					BlockHelper.placeSchematicBlock(world, state, pos, null, data);
				}, (pos, entity) -> {
					world.addFreshEntity(entity);
				}
			);
		}
	}

	@Override
	public PacketTypeProvider getTypeProvider() {
		return AllPackets.PLACE_SCHEMATIC;
	}
}
