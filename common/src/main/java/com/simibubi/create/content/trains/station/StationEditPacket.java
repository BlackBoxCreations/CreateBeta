package com.simibubi.create.content.trains.station;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.AllPackets;
import com.simibubi.create.content.decoration.slidingDoor.DoorControl;
import com.simibubi.create.foundation.networking.BlockEntityConfigurationPacket;

import io.netty.buffer.ByteBuf;
import net.createmod.catnip.codecs.stream.CatnipStreamCodecBuilders;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class StationEditPacket extends BlockEntityConfigurationPacket<StationBlockEntity> {
	@SuppressWarnings("DataFlowIssue")
	public static final StreamCodec<ByteBuf, StationEditPacket> STREAM_CODEC = StreamCodec.composite(
		BlockPos.STREAM_CODEC,
		StationEditPacket::pos,
		ByteBufCodecs.BOOL,
		StationEditPacket::dropSchedule,
		ByteBufCodecs.BOOL,
		StationEditPacket::assemblyMode,
		CatnipStreamCodecBuilders.nullable(ByteBufCodecs.BOOL),
		StationEditPacket::tryAssemble,
		CatnipStreamCodecBuilders.nullable(DoorControl.STREAM_CODEC),
		StationEditPacket::doorControl,
		CatnipStreamCodecBuilders.nullable(ByteBufCodecs.stringUtf8(256)),
		StationEditPacket::name,
		StationEditPacket::new
	);

	public static StationEditPacket dropSchedule(BlockPos pos) {
		return new StationEditPacket(pos, true, false, false, null, null);
	}

	public static StationEditPacket tryAssemble(BlockPos pos) {
		return new StationEditPacket(pos, false, false, true, null, null);
	}

	public static StationEditPacket tryDisassemble(BlockPos pos) {
		return new StationEditPacket(pos, false, false, false, null, null);
	}

	public static StationEditPacket configure(
		BlockPos pos,
		boolean assemble,
		String name,
		@Nullable DoorControl doorControl
	) {
		return new StationEditPacket(pos, false, assemble, null, doorControl, name);
	}

	private final boolean dropSchedule;
	private final boolean assemblyMode;
	private final @Nullable Boolean tryAssemble;
	private final @Nullable DoorControl doorControl;
	private final @Nullable String name;

	public StationEditPacket(BlockPos pos, boolean dropSchedule, boolean assemblyMode, @Nullable Boolean tryAssemble, @Nullable DoorControl doorControl, @Nullable String name) {
		super(pos);
		this.dropSchedule = dropSchedule;
		this.assemblyMode = assemblyMode;
		this.tryAssemble = tryAssemble;
		this.doorControl = doorControl;
		this.name = name;
	}

	public boolean dropSchedule() {
		return dropSchedule;
	}

	public boolean assemblyMode() {
		return assemblyMode;
	}

	public @Nullable Boolean tryAssemble() {
		return tryAssemble;
	}

	public @Nullable DoorControl doorControl() {
		return doorControl;
	}

	public @Nullable String name() {
		return name;
	}

	@Override
	protected void applySettings(ServerPlayer player, StationBlockEntity be) {
		Level level = be.getLevel();
		BlockPos blockPos = be.getBlockPos();
		BlockState blockState = level.getBlockState(blockPos);
		GlobalStation station = be.getStation();

		if (this.dropSchedule()) {
			if (station == null) {
				return;
			}
			be.dropSchedule(player, station.getPresentTrain());
			return;
		}

		if (this.doorControl() != null) {
			be.doorControls.set(this.doorControl());
		}

		if (this.name() != null && !this.name().isBlank()) {
			be.updateName(this.name());
		}

		if (!(blockState.getBlock() instanceof StationBlock)) {
			return;
		}

		Boolean isAssemblyMode = blockState.getValue(StationBlock.ASSEMBLING);
		boolean assemblyComplete = false;

		if (this.tryAssemble() != null) {
			if (!isAssemblyMode) {
				return;
			}
			if (this.tryAssemble()) {
				be.assemble(player.getUUID());
				assemblyComplete = station != null && station.getPresentTrain() != null;
			} else {
				if (be.tryDisassembleTrain(player) && be.tryEnterAssemblyMode()) {
					be.refreshAssemblyInfo();
				}
			}
			if (!assemblyComplete) {
				return;
			}
		}

		if (this.assemblyMode()) {
			be.enterAssemblyMode(player);
		} else {
			be.exitAssemblyMode();
		}
	}

	@Override
	public PacketTypeProvider getTypeProvider() {
		return AllPackets.CONFIGURE_STATION;
	}
}
