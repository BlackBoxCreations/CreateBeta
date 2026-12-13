package com.simibubi.create.foundation.blockEntity.behaviour;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.AllPackets;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlockEntity;
import com.simibubi.create.content.logistics.factoryBoard.ServerFactoryPanelBehaviour;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.ServerFilteringBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.ServerScrollValueBehaviour;
import com.simibubi.create.foundation.networking.BlockEntityConfigurationPacket;

import net.createmod.catnip.codecs.stream.CatnipLargerStreamCodecs;
import net.createmod.catnip.codecs.stream.CatnipStreamCodecBuilders;
import net.createmod.catnip.codecs.stream.CatnipStreamCodecs;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.BlockHitResult;

public class ValueSettingsPacket extends BlockEntityConfigurationPacket<SmartBlockEntity> {
	@SuppressWarnings("DataFlowIssue")
	public static final StreamCodec<RegistryFriendlyByteBuf, ValueSettingsPacket> STREAM_CODEC = CatnipLargerStreamCodecs.composite(
		BlockPos.STREAM_CODEC,
		ValueSettingsPacket::pos,
		ByteBufCodecs.VAR_INT,
		ValueSettingsPacket::row,
		ByteBufCodecs.VAR_INT,
		ValueSettingsPacket::value,
		CatnipStreamCodecBuilders.nullable(CatnipStreamCodecs.HAND),
		ValueSettingsPacket::interactHand,
		CatnipStreamCodecBuilders.nullable(CatnipStreamCodecs.BLOCK_HIT_RESULT),
		ValueSettingsPacket::hitResult,
		Direction.STREAM_CODEC,
		ValueSettingsPacket::side,
		ByteBufCodecs.BOOL,
		ValueSettingsPacket::ctrlDown,
		ByteBufCodecs.VAR_INT,
		ValueSettingsPacket::behaviourIndex,
		ValueSettingsPacket::new
	);

	private final int row;
	private final int value;
	private final @Nullable InteractionHand interactHand;
	private final @Nullable BlockHitResult hitResult;
	private final Direction side;
	private final boolean ctrlDown;
	private final int behaviourIndex;

	public ValueSettingsPacket(BlockPos pos, int row, int value, @Nullable InteractionHand interactHand, @Nullable BlockHitResult hitResult, Direction side, boolean ctrlDown, int behaviourIndex) {
		super(pos);
		this.row = row;
		this.value = value;
		this.interactHand = interactHand;
		this.hitResult = hitResult;
		this.side = side;
		this.ctrlDown = ctrlDown;
		this.behaviourIndex = behaviourIndex;
	}

	public int row() {
		return row;
	}

	public int value() {
		return value;
	}

	public @Nullable InteractionHand interactHand() {
		return interactHand;
	}

	public @Nullable BlockHitResult hitResult() {
		return hitResult;
	}

	public Direction side() {
		return side;
	}

	public boolean ctrlDown() {
		return ctrlDown;
	}

	public int behaviourIndex() {
		return behaviourIndex;
	}

	@Override
	protected void applySettings(ServerPlayer player, SmartBlockEntity be) {
		if (be instanceof FactoryPanelBlockEntity fpbe) {
			for (ServerFactoryPanelBehaviour behaviour : fpbe.panels.values()) {
				if (handleValueSettings(player, behaviour, this)) {
					break;
				}
			}
		} else {
			ServerScrollValueBehaviour scrollValueBehaviour = be.getBehaviour(ServerScrollValueBehaviour.TYPE);
			if (!handleValueSettings(player, scrollValueBehaviour, this)) {
				ServerFilteringBehaviour filteringBehaviour = be.getBehaviour(ServerFilteringBehaviour.TYPE);
				handleValueSettings(player, filteringBehaviour, this);
			}
		}
	}

	private static boolean handleValueSettings(
		ServerPlayer player,
		@Nullable ValueSettingsHandleBehaviour handle,
		ValueSettingsPacket packet
	) {
		if (handle == null || !handle.acceptsValueSettings() || packet.behaviourIndex() != handle.netId()) {
			return false;
		}
		if (packet.interactHand() != null) {
			handle.onShortInteract(player, packet.interactHand(), packet.side(), packet.hitResult());
			return true;
		}
		handle.setValueSettings(player, new ValueSettings(packet.row(), packet.value()), packet.ctrlDown());
		return true;
	}

	@Override
	public PacketTypeProvider getTypeProvider() {
		return AllPackets.VALUE_SETTINGS;
	}
}
