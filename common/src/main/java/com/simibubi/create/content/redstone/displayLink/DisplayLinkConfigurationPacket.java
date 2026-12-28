package com.simibubi.create.content.redstone.displayLink;

import com.simibubi.create.AllPackets;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.foundation.networking.BlockEntityConfigurationPacket;

import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;

public class DisplayLinkConfigurationPacket extends BlockEntityConfigurationPacket<DisplayLinkBlockEntity> {
	public static final StreamCodec<ByteBuf, DisplayLinkConfigurationPacket> STREAM_CODEC = StreamCodec.composite(
		BlockPos.STREAM_CODEC,
		DisplayLinkConfigurationPacket::pos,
		ByteBufCodecs.COMPOUND_TAG,
		DisplayLinkConfigurationPacket::configData,
		ByteBufCodecs.VAR_INT,
		DisplayLinkConfigurationPacket::targetLine,
		DisplayLinkConfigurationPacket::new
	);

	private final CompoundTag configData;
	private final int targetLine;

	public DisplayLinkConfigurationPacket(BlockPos pos, CompoundTag configData, int targetLine) {
		super(pos);
		this.configData = configData;
		this.targetLine = targetLine;
	}

	public CompoundTag configData() {
		return configData;
	}

	public int targetLine() {
		return targetLine;
	}

	@Override
	protected void applySettings(ServerPlayer player, DisplayLinkBlockEntity be) {
		be.targetLine = this.targetLine();

		CompoundTag configData = this.configData();
		Identifier id = configData.read("Id", Identifier.CODEC).orElse(null);
		if (id == null) {
			be.notifyUpdate();
			return;
		}

		DisplaySource source = DisplaySource.get(id);
		if (source == null) {
			be.notifyUpdate();
			return;
		}

		if (be.activeSource == null || be.activeSource != source) {
			be.activeSource = source;
			be.setSourceConfig(configData.copy());
		} else {
			be.getSourceConfig().merge(configData);
		}

		be.updateGatheredData();
		be.notifyUpdate();
	}

	@Override
	public PacketTypeProvider getTypeProvider() {
		return AllPackets.CONFIGURE_DATA_GATHERER;
	}
}
