package com.simibubi.create.infrastructure.debugInfo;

import java.util.List;

import com.simibubi.create.AllHandleClient;
import com.simibubi.create.AllPackets;
import com.simibubi.create.infrastructure.debugInfo.DebugInformation;
import com.simibubi.create.infrastructure.debugInfo.element.DebugInfoSection;

import io.netty.buffer.ByteBuf;
import net.createmod.catnip.net.base.ClientboundPacketPayload;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.player.Player;

public record ServerDebugInfoPacket(String serverInfo) implements ClientboundPacketPayload {
	public static final StreamCodec<ByteBuf, ServerDebugInfoPacket> STREAM_CODEC = ByteBufCodecs.STRING_UTF8.map(ServerDebugInfoPacket::new,
		ServerDebugInfoPacket::serverInfo
	);

	public ServerDebugInfoPacket(Player target) {
		this(printServerInfo(target));
	}

	private static String printServerInfo(Player player) {
		List<DebugInfoSection> sections = DebugInformation.getServerInfo();
		StringBuilder output = new StringBuilder();
		printInfo("Server", player, sections, output);
		return output.toString();
	}

	public static void printInfo(String side, Player player, List<DebugInfoSection> sections, StringBuilder output) {
		output.append("<details>");
		output.append('\n');
		output.append("<summary>").append(side).append(" Info").append("</summary>");
		output.append('\n').append('\n');
		output.append("```");
		output.append('\n');

		for (int i = 0; i < sections.size(); i++) {
			if (i != 0) {
				output.append('\n');
			}
			sections.get(i).print(player, line -> output.append(line).append('\n'));
		}

		output.append("```");
		output.append('\n').append('\n');
		output.append("</details>");
		output.append('\n');
	}

	@Override
	public void handle(LocalPlayer player) {
		AllHandleClient.onServerDebugInfo(this);
	}

	@Override
	public PacketTypeProvider getTypeProvider() {
		return AllPackets.SERVER_DEBUG_INFO;
	}
}
