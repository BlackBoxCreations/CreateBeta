package com.simibubi.create.content.redstone.thresholdSwitch;

import com.simibubi.create.AllPackets;
import com.simibubi.create.foundation.networking.BlockEntityConfigurationPacket;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;

public class ConfigureThresholdSwitchPacket extends BlockEntityConfigurationPacket<ThresholdSwitchBlockEntity> {
	public static final StreamCodec<RegistryFriendlyByteBuf, ConfigureThresholdSwitchPacket> STREAM_CODEC = StreamCodec.composite(
		BlockPos.STREAM_CODEC,
		ConfigureThresholdSwitchPacket::pos,
		ByteBufCodecs.INT,
		ConfigureThresholdSwitchPacket::offBelow,
		ByteBufCodecs.INT,
		ConfigureThresholdSwitchPacket::onAbove,
		ByteBufCodecs.BOOL,
		ConfigureThresholdSwitchPacket::invert,
		ByteBufCodecs.BOOL,
		ConfigureThresholdSwitchPacket::inStacks,
		ConfigureThresholdSwitchPacket::new
	);

	private final int offBelow;
	private final int onAbove;
	private final boolean invert;
	private final boolean inStacks;

	public ConfigureThresholdSwitchPacket(BlockPos pos, int offBelow, int onAbove, boolean invert, boolean inStacks) {
		super(pos);
		this.offBelow = offBelow;
		this.onAbove = onAbove;
		this.invert = invert;
		this.inStacks = inStacks;
	}

	public int offBelow() {
		return offBelow;
	}

	public int onAbove() {
		return onAbove;
	}

	public boolean invert() {
		return invert;
	}

	public boolean inStacks() {
		return inStacks;
	}

	@Override
	protected void applySettings(ServerPlayer player, ThresholdSwitchBlockEntity be) {
		be.offWhenBelow = this.offBelow();
		be.onWhenAbove = this.onAbove();
		be.setInverted(this.invert());
		be.inStacks = this.inStacks();
	}

	@Override
	public PacketTypeProvider getTypeProvider() {
		return AllPackets.CONFIGURE_STOCKSWITCH;
	}
}
