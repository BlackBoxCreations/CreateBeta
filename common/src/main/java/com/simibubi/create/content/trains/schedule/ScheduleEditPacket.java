package com.simibubi.create.content.trains.schedule;

import com.simibubi.create.AllDataComponents;
import com.simibubi.create.AllItems;
import com.simibubi.create.AllPackets;
import com.simibubi.create.Create;
import com.simibubi.create.content.trains.schedule.Schedule;

import net.createmod.catnip.net.base.ServerboundPacketPayload;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.TagValueOutput;

public record ScheduleEditPacket(Schedule schedule) implements ServerboundPacketPayload {
	public static final StreamCodec<RegistryFriendlyByteBuf, ScheduleEditPacket> STREAM_CODEC = Schedule.STREAM_CODEC.map(ScheduleEditPacket::new,
		ScheduleEditPacket::schedule
	);

	@Override
	public void handle(ServerPlayer player) {
		ServerPlayer sender = player;
		ItemStack mainHandItem = sender.getMainHandItem();
		if (!AllItems.SCHEDULE.isIn(mainHandItem)) {
			return;
		}

		if (this.schedule().entries.isEmpty()) {
			mainHandItem.remove(AllDataComponents.TRAIN_SCHEDULE);
		} else {
			try (ProblemReporter.ScopedCollector logging = new ProblemReporter.ScopedCollector(
				() -> "ScheduleEdit",
				Create.LOGGER
			)) {
				TagValueOutput view = TagValueOutput.createWithContext(logging, sender.registryAccess());
				this.schedule().write(view);
				mainHandItem.set(AllDataComponents.TRAIN_SCHEDULE, view.buildResult());
			}
		}

		sender.getCooldowns().addCooldown(mainHandItem, 5);
	}

	@Override
	public PacketTypeProvider getTypeProvider() {
		return AllPackets.CONFIGURE_SCHEDULE;
	}
}
