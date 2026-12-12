package com.simibubi.create.content.kinetics.chainConveyor;

import java.util.List;

import com.simibubi.create.AllPackets;
import com.simibubi.create.content.logistics.box.PackageItem;
import com.simibubi.create.foundation.networking.BlockEntityConfigurationPacket;
import com.simibubi.create.infrastructure.config.AllConfigs;

import io.netty.buffer.ByteBuf;
import net.createmod.catnip.codecs.stream.CatnipStreamCodecBuilders;
import net.createmod.catnip.math.AngleHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Prediction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;

public class ChainPackageInteractionPacket extends BlockEntityConfigurationPacket<ChainConveyorBlockEntity> {
	public static final StreamCodec<ByteBuf, ChainPackageInteractionPacket> STREAM_CODEC = StreamCodec.composite(
		BlockPos.STREAM_CODEC,
		ChainPackageInteractionPacket::pos,
		CatnipStreamCodecBuilders.nullable(BlockPos.STREAM_CODEC),
		ChainPackageInteractionPacket::selectedConnection,
		ByteBufCodecs.FLOAT,
		ChainPackageInteractionPacket::chainPosition,
		ByteBufCodecs.BOOL,
		ChainPackageInteractionPacket::removingPackage,
		ChainPackageInteractionPacket::new
	);

	private final BlockPos selectedConnection;
	private final float chainPosition;
	private final boolean removingPackage;

	public ChainPackageInteractionPacket(BlockPos pos, BlockPos selectedConnection, float chainPosition, boolean removingPackage) {
		super(pos);
		this.selectedConnection = selectedConnection;
		this.chainPosition = chainPosition;
		this.removingPackage = removingPackage;
	}

	public BlockPos selectedConnection() {
		return selectedConnection;
	}

	public float chainPosition() {
		return chainPosition;
	}

	public boolean removingPackage() {
		return removingPackage;
	}

	@Override
	protected int maxRange() {
		return AllConfigs.server().kinetics.maxChainConveyorLength.get() + 16;
	}

	@Override
	protected void applySettings(ServerPlayer player, ChainConveyorBlockEntity be) {
		int maxRange = maxRange();
		BlockPos selectedConnection = this.selectedConnection();
		float chainPosition = this.chainPosition();
		if (!Float.isFinite(chainPosition)) {
			return;
		}
		if (this.removingPackage()) {

			float bestDiff = Float.POSITIVE_INFINITY;
			ChainConveyorPackage best = null;
			List<ChainConveyorPackage> list =
				selectedConnection.equals(BlockPos.ZERO) ? be.getLoopingPackages() :
					be.getTravellingPackages().get(selectedConnection);

			if (list == null || list.isEmpty()) {
				return;
			}

			for (ChainConveyorPackage liftPackage : list) {
				float diff = Math.abs(selectedConnection == null ?
					AngleHelper.getShortestAngleDiff(liftPackage.chainPosition, chainPosition) :
					liftPackage.chainPosition - chainPosition);
				if (diff > bestDiff) {
					continue;
				}
				bestDiff = diff;
				best = liftPackage;
			}

			if (player.getMainHandItem().isEmpty()) {
				player.setItemInHand(InteractionHand.MAIN_HAND, best.item.copy());
			} else {
				player.getInventory().placeItemBackInInventory(best.item.copy(), Prediction.SERVER_ONLY);
			}

			list.remove(best);
			be.sendData();
		} else {
			if (!PackageItem.isPackage(player.getMainHandItem())) {
				return;
			}
			ChainConveyorPackage chainConveyorPackage = new ChainConveyorPackage(
				chainPosition,
				player.getMainHandItem().copy()
			);
			if (!be.canAcceptPackagesFor(selectedConnection)) {
				return;
			}

			if (!player.isCreative()) {
				player.getMainHandItem().shrink(1);
				if (player.getMainHandItem().isEmpty()) {
					player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
				}
			}

			if (selectedConnection.equals(BlockPos.ZERO)) {
				be.addLoopingPackage(chainConveyorPackage);
			} else {
				be.addTravellingPackage(chainConveyorPackage, selectedConnection);
			}
		}
	}

	@Override
	public PacketTypeProvider getTypeProvider() {
		return AllPackets.CHAIN_PACKAGE_INTERACTION;
	}
}
