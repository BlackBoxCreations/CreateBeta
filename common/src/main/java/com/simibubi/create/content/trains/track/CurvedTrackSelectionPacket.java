package com.simibubi.create.content.trains.track;

import org.apache.commons.lang3.mutable.MutableObject;
import org.jspecify.annotations.Nullable;

import com.simibubi.create.AllDataComponents;
import com.simibubi.create.AllItems;
import com.simibubi.create.AllPackets;
import com.simibubi.create.AllSoundEvents;
import com.simibubi.create.content.trains.graph.EdgePointType;
import com.simibubi.create.content.trains.track.TrackTargetingBlockItem.OverlapResult;
import com.simibubi.create.foundation.networking.BlockEntityConfigurationPacket;
import com.simibubi.create.infrastructure.config.AllConfigs;

import io.netty.buffer.ByteBuf;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

public class CurvedTrackSelectionPacket extends BlockEntityConfigurationPacket<TrackBlockEntity> {
	public static final StreamCodec<ByteBuf, CurvedTrackSelectionPacket> STREAM_CODEC = StreamCodec.composite(
		BlockPos.STREAM_CODEC,
		CurvedTrackSelectionPacket::pos,
		BlockPos.STREAM_CODEC,
		CurvedTrackSelectionPacket::targetPos,
		ByteBufCodecs.BOOL,
		CurvedTrackSelectionPacket::front,
		ByteBufCodecs.VAR_INT,
		CurvedTrackSelectionPacket::segment,
		ByteBufCodecs.VAR_INT,
		CurvedTrackSelectionPacket::slot,
		CurvedTrackSelectionPacket::new
	);

	private final BlockPos targetPos;
	private final boolean front;
	private final int segment;
	private final int slot;

	public CurvedTrackSelectionPacket(BlockPos pos, BlockPos targetPos, boolean front, int segment, int slot) {
		super(pos);
		this.targetPos = targetPos;
		this.front = front;
		this.segment = segment;
		this.slot = slot;
	}

	public BlockPos targetPos() {
		return targetPos;
	}

	public boolean front() {
		return front;
	}

	public int segment() {
		return segment;
	}

	public int slot() {
		return slot;
	}

	@Override
	protected int maxRange() {
		return AllConfigs.server().trains.maxTrackPlacementLength.get() + 16;
	}

	@Override
	protected void applySettings(ServerPlayer player, TrackBlockEntity be) {
		ServerLevel world = player.level();
		if (player.getInventory().getSelectedSlot() != this.slot()) {
			return;
		}
		ItemStack stack = player.getInventory().getItem(this.slot());
		if (!(stack.getItem() instanceof TrackTargetingBlockItem)) {
			return;
		}
		if (player.isShiftKeyDown() && stack.has(AllDataComponents.TRACK_TARGETING_ITEM_SELECTED_POS)) {
			player.sendOverlayMessage(Component.translatable("create.track_target.clear"));
			stack.remove(AllDataComponents.TRACK_TARGETING_ITEM_SELECTED_POS);
			stack.remove(AllDataComponents.TRACK_TARGETING_ITEM_SELECTED_DIRECTION);
			stack.remove(AllDataComponents.TRACK_TARGETING_ITEM_BEZIER);
			AllSoundEvents.CONTROLLER_CLICK.play(world, null, pos, 1, 0.5f);
			return;
		}

		EdgePointType<?> type =
			AllItems.TRACK_SIGNAL.isIn(stack) ? EdgePointType.SIGNAL : EdgePointType.STATION;
		MutableObject<@Nullable OverlapResult> result = new MutableObject<>(null);
		BezierTrackPointLocation bezierTrackPointLocation = new BezierTrackPointLocation(
			this.targetPos(),
			this.segment()
		);
		TrackTargetingBlockItem.withGraphLocation(
			world,
			pos,
			this.front(),
			bezierTrackPointLocation,
			type,
			(overlap, location) -> result.setValue(overlap)
		);

		if (result.get().feedback != null) {
			player.sendOverlayMessage(Component.translatable("create." + result.get().feedback)
				.withStyle(ChatFormatting.RED));
			AllSoundEvents.DENY.play(world, null, pos, 0.5f, 1);
			return;
		}

		stack.set(AllDataComponents.TRACK_TARGETING_ITEM_SELECTED_POS, pos);
		stack.set(AllDataComponents.TRACK_TARGETING_ITEM_SELECTED_DIRECTION, this.front());
		stack.set(AllDataComponents.TRACK_TARGETING_ITEM_BEZIER, bezierTrackPointLocation);

		player.sendOverlayMessage(Component.translatable("create.track_target.set"));
		AllSoundEvents.CONTROLLER_CLICK.play(world, null, pos, 1, 1);
	}

	@Override
	public PacketTypeProvider getTypeProvider() {
		return AllPackets.SELECT_CURVED_TRACK;
	}
}
