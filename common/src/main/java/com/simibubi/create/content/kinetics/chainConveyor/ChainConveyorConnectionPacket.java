package com.simibubi.create.content.kinetics.chainConveyor;

import com.simibubi.create.AllPackets;
import com.simibubi.create.foundation.networking.BlockEntityConfigurationPacket;
import com.simibubi.create.infrastructure.config.AllConfigs;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Prediction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class ChainConveyorConnectionPacket extends BlockEntityConfigurationPacket<ChainConveyorBlockEntity> {
	public static final StreamCodec<RegistryFriendlyByteBuf, ChainConveyorConnectionPacket> STREAM_CODEC = StreamCodec.composite(
		BlockPos.STREAM_CODEC,
		ChainConveyorConnectionPacket::pos,
		BlockPos.STREAM_CODEC,
		ChainConveyorConnectionPacket::targetPos,
		ItemStack.STREAM_CODEC,
		ChainConveyorConnectionPacket::chain,
		ByteBufCodecs.BOOL,
		ChainConveyorConnectionPacket::connect,
		ChainConveyorConnectionPacket::new
	);

	private final BlockPos targetPos;
	private final ItemStack chain;
	private final boolean connect;

	public ChainConveyorConnectionPacket(BlockPos pos, BlockPos targetPos, ItemStack chain, boolean connect) {
		super(pos);
		this.targetPos = targetPos;
		this.chain = chain;
		this.connect = connect;
	}

	public BlockPos targetPos() {
		return targetPos;
	}

	public ItemStack chain() {
		return chain;
	}

	public boolean connect() {
		return connect;
	}

	@Override
	protected int maxRange() {
		return AllConfigs.server().kinetics.maxChainConveyorLength.get() + 16;
	}

	@Override
	protected void applySettings(ServerPlayer player, ChainConveyorBlockEntity be) {
		ServerLevel world = player.level();
		int maxRange = maxRange();
		BlockPos targetPos = this.targetPos();
		boolean connect = this.connect();
		if (!be.getBlockPos().closerThan(targetPos, maxRange - 16 + 1)) {
			return;
		}
		if (!(world.getBlockEntity(targetPos) instanceof ChainConveyorBlockEntity clbe)) {
			return;
		}
		if (!connect && !be.connections.contains(targetPos.subtract(be.getBlockPos()))) {
			return;
		}

		if (connect && !player.isCreative()) {
			int chainCost = ChainConveyorBlockEntity.getChainCost(targetPos.subtract(be.getBlockPos()));
			boolean hasEnough = ChainConveyorBlockEntity.getChainsFromInventory(
				player,
				this.chain(),
				chainCost,
				true
			);
			if (!hasEnough) {
				return;
			}
			ChainConveyorBlockEntity.getChainsFromInventory(player, this.chain(), chainCost, false);
		}

		if (!connect) {
			if (!player.isCreative()) {
				int chainCost = ChainConveyorBlockEntity.getChainCost(targetPos.subtract(this.pos()));
				while (chainCost > 0) {
					player.getInventory().placeItemBackInInventory(
						new ItemStack(Items.IRON_CHAIN, Math.min(chainCost, 64)),
						Prediction.SERVER_ONLY
					);
					chainCost -= 64;
				}
			}
			be.chainDestroyed(targetPos.subtract(be.getBlockPos()), false, true);
			world.playSound(null, player.blockPosition(), SoundEvents.CHAIN.breakSound().orElseThrow(), SoundSource.BLOCKS);
		}

		if (connect) {
			if (!clbe.addConnectionTo(be.getBlockPos())) {
				return;
			}
		} else {
			clbe.removeConnectionTo(be.getBlockPos());
		}

		if (connect) {
			if (!be.addConnectionTo(targetPos)) {
				clbe.removeConnectionTo(be.getBlockPos());
			}
		} else {
			be.removeConnectionTo(targetPos);
		}
	}

	@Override
	public PacketTypeProvider getTypeProvider() {
		return AllPackets.CHAIN_CONVEYOR_CONNECT;
	}
}
