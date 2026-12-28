package com.simibubi.create.content.kinetics.transmission.sequencer;

import java.util.Vector;

import com.simibubi.create.AllPackets;
import com.simibubi.create.compat.computercraft.AbstractComputerBehaviour;
import com.simibubi.create.content.kinetics.transmission.sequencer.Instruction;
import com.simibubi.create.foundation.codec.CreateStreamCodecs;
import com.simibubi.create.foundation.networking.BlockEntityConfigurationPacket;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;

public class ConfigureSequencedGearshiftPacket extends BlockEntityConfigurationPacket<SequencedGearshiftBlockEntity> {
	@SuppressWarnings("removal")
	public static final StreamCodec<RegistryFriendlyByteBuf, ConfigureSequencedGearshiftPacket> STREAM_CODEC = StreamCodec.composite(
		BlockPos.STREAM_CODEC,
		ConfigureSequencedGearshiftPacket::pos,
		Instruction.STREAM_CODEC.apply(CreateStreamCodecs.vector()),
		ConfigureSequencedGearshiftPacket::instructions,
		ConfigureSequencedGearshiftPacket::new
	);

	private final Vector<Instruction> instructions;

	public ConfigureSequencedGearshiftPacket(BlockPos pos, Vector<Instruction> instructions) {
		super(pos);
		this.instructions = instructions;
	}

	public Vector<Instruction> instructions() {
		return instructions;
	}

	@Override
	protected void applySettings(ServerPlayer player, SequencedGearshiftBlockEntity be) {
		if (!(!AbstractComputerBehaviour.contains(be))) {
			return;
		}
		be.run(-1);
		be.instructions = this.instructions();
	}

	@Override
	public PacketTypeProvider getTypeProvider() {
		return AllPackets.CONFIGURE_SEQUENCER;
	}
}
