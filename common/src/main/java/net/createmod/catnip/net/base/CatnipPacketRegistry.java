package net.createmod.catnip.net.base;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import io.netty.handler.codec.DecoderException;
import net.createmod.catnip.platform.CatnipServices;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public class CatnipPacketRegistry {
	/**
	 * The most a client may send in one packet. Bigger ones are refused before their lists and maps get decoded.
	 */
	public static final int MAX_SERVERBOUND_BYTES = 262144;

	public final String modId;
	public final String networkVersion;

	private final Set<PacketType<?>> packets = new HashSet<>();
	public final Set<PacketType<?>> packetsView = Collections.unmodifiableSet(packets);

	private boolean packetsRegistered = false;

	public CatnipPacketRegistry(String modId, int networkVersion) {
		this(modId, String.valueOf(networkVersion));
	}

	public CatnipPacketRegistry(String modId, String networkVersion) {
		this.modId = modId;
		this.networkVersion = networkVersion;
	}

	public void registerPacket(PacketType<?> packetType) {
		if (packetsRegistered)
			throw new IllegalStateException("Cannot register more packets after registerAllPackets() has been called!");

		packets.add(packetType);
	}

	public void registerAllPackets() {
		if (packetsRegistered)
			throw new IllegalStateException("Cannot call registerAllPackets() more than once!");

		CatnipServices.NETWORK.registerPackets(this);
		packetsRegistered = true;
	}

	/**
	 * Wraps a serverbound codec so it refuses packets over {@link #MAX_SERVERBOUND_BYTES}.
	 */
	public static <T> StreamCodec<RegistryFriendlyByteBuf, T> limited(CustomPacketPayload.Type<?> type, StreamCodec<? super RegistryFriendlyByteBuf, T> codec) {
		return StreamCodec.of(codec::encode, buf -> {
			if (buf.readableBytes() > MAX_SERVERBOUND_BYTES) {
				throw new DecoderException("Packet " + type.id() + " has " + buf.readableBytes() + " bytes, the limit is " + MAX_SERVERBOUND_BYTES);
			}
			return codec.decode(buf);
		});
	}

	public record PacketType<T extends BasePacketPayload>(CustomPacketPayload.Type<T> type, Class<T> clazz,
														  StreamCodec<? super RegistryFriendlyByteBuf, T> codec) {
	}
}
