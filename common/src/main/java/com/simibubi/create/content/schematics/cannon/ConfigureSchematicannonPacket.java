package com.simibubi.create.content.schematics.cannon;

import com.simibubi.create.AllPackets;

import io.netty.buffer.ByteBuf;
import net.createmod.catnip.codecs.stream.CatnipStreamCodecBuilders;
import net.createmod.catnip.net.base.ServerboundPacketPayload;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;

public record ConfigureSchematicannonPacket(Option option, boolean set) implements ServerboundPacketPayload {
	public static final StreamCodec<RegistryFriendlyByteBuf, ConfigureSchematicannonPacket> STREAM_CODEC = StreamCodec.composite(
		Option.CODEC,
		ConfigureSchematicannonPacket::option,
		ByteBufCodecs.BOOL,
		ConfigureSchematicannonPacket::set,
		ConfigureSchematicannonPacket::new
	);

	@Override
	public void handle(ServerPlayer player) {
		if (!(player.containerMenu instanceof SchematicannonMenu menu)) {
			return;
		}

		SchematicannonBlockEntity be = menu.contentHolder;
		ConfigureSchematicannonPacket.Option option = this.option();
		switch (option) {
			case DONT_REPLACE:
			case REPLACE_ANY:
			case REPLACE_EMPTY:
			case REPLACE_SOLID:
				be.replaceMode = option.ordinal();
				break;
			case SKIP_MISSING:
				be.skipMissing = this.set();
				break;
			case SKIP_BLOCK_ENTITIES:
				be.replaceBlockEntities = this.set();
				break;

			case PLAY:
				be.state = SchematicannonBlockEntity.State.RUNNING;
				be.statusMsg = "running";
				break;
			case PAUSE:
				be.state = SchematicannonBlockEntity.State.PAUSED;
				be.statusMsg = "paused";
				break;
			case STOP:
				be.state = SchematicannonBlockEntity.State.STOPPED;
				be.statusMsg = "stopped";
				break;
			default:
				break;
		}

		be.sendUpdate = true;
	}

	@Override
	public PacketTypeProvider getTypeProvider() {
		return AllPackets.CONFIGURE_SCHEMATICANNON;
	}

	public enum Option {
		DONT_REPLACE, REPLACE_SOLID, REPLACE_ANY, REPLACE_EMPTY, SKIP_MISSING, SKIP_BLOCK_ENTITIES, PLAY, PAUSE, STOP;

		public static final StreamCodec<ByteBuf, Option> CODEC = CatnipStreamCodecBuilders.ofEnum(Option.class);
	}
}
