package com.simibubi.create.content.logistics.factoryBoard;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.AllPackets;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelPosition;
import com.simibubi.create.foundation.networking.BlockEntityConfigurationPacket;

import net.createmod.catnip.codecs.stream.CatnipLargerStreamCodecs;
import net.createmod.catnip.codecs.stream.CatnipStreamCodecBuilders;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

public class FactoryPanelConfigurationPacket extends BlockEntityConfigurationPacket<FactoryPanelBlockEntity> {
	@SuppressWarnings("DataFlowIssue")
	public static final StreamCodec<RegistryFriendlyByteBuf, FactoryPanelConfigurationPacket> STREAM_CODEC = CatnipLargerStreamCodecs.composite(
		FactoryPanelPosition.PACKET_CODEC,
		FactoryPanelConfigurationPacket::position,
		ByteBufCodecs.STRING_UTF8,
		FactoryPanelConfigurationPacket::address,
		ByteBufCodecs.map(HashMap::new, FactoryPanelPosition.PACKET_CODEC, ByteBufCodecs.INT),
		FactoryPanelConfigurationPacket::inputAmounts,
		ItemStack.OPTIONAL_LIST_STREAM_CODEC,
		FactoryPanelConfigurationPacket::craftingArrangement,
		ByteBufCodecs.VAR_INT,
		FactoryPanelConfigurationPacket::outputAmount,
		ByteBufCodecs.VAR_INT,
		FactoryPanelConfigurationPacket::promiseClearingInterval,
		CatnipStreamCodecBuilders.nullable(FactoryPanelPosition.PACKET_CODEC),
		FactoryPanelConfigurationPacket::removeConnection,
		ByteBufCodecs.BOOL,
		FactoryPanelConfigurationPacket::clearPromises,
		ByteBufCodecs.BOOL,
		FactoryPanelConfigurationPacket::reset,
		ByteBufCodecs.BOOL,
		FactoryPanelConfigurationPacket::redstoneReset,
		FactoryPanelConfigurationPacket::new
	);

	private final FactoryPanelPosition position;
	private final String address;
	private final Map<FactoryPanelPosition, Integer> inputAmounts;
	private final List<ItemStack> craftingArrangement;
	private final int outputAmount;
	private final int promiseClearingInterval;
	private final @Nullable FactoryPanelPosition removeConnection;
	private final boolean clearPromises;
	private final boolean reset;
	private final boolean redstoneReset;

	public FactoryPanelConfigurationPacket(FactoryPanelPosition position, String address, Map<FactoryPanelPosition, Integer> inputAmounts, List<ItemStack> craftingArrangement, int outputAmount, int promiseClearingInterval, @Nullable FactoryPanelPosition removeConnection, boolean clearPromises, boolean reset, boolean redstoneReset) {
		super(position.pos());
		this.position = position;
		this.address = address;
		this.inputAmounts = inputAmounts;
		this.craftingArrangement = craftingArrangement;
		this.outputAmount = outputAmount;
		this.promiseClearingInterval = promiseClearingInterval;
		this.removeConnection = removeConnection;
		this.clearPromises = clearPromises;
		this.reset = reset;
		this.redstoneReset = redstoneReset;
	}

	public FactoryPanelPosition position() {
		return position;
	}

	public String address() {
		return address;
	}

	public Map<FactoryPanelPosition, Integer> inputAmounts() {
		return inputAmounts;
	}

	public List<ItemStack> craftingArrangement() {
		return craftingArrangement;
	}

	public int outputAmount() {
		return outputAmount;
	}

	public int promiseClearingInterval() {
		return promiseClearingInterval;
	}

	public @Nullable FactoryPanelPosition removeConnection() {
		return removeConnection;
	}

	public boolean clearPromises() {
		return clearPromises;
	}

	public boolean reset() {
		return reset;
	}

	public boolean redstoneReset() {
		return redstoneReset;
	}

	@Override
	protected void applySettings(ServerPlayer player, FactoryPanelBlockEntity be) {
		ServerFactoryPanelBehaviour behaviour = be.panels.get(this.position().slot());
		if (behaviour == null) {
			return;
		}

		boolean reset = this.reset();
		behaviour.recipeAddress = reset ? "" : this.address();
		behaviour.recipeOutput = reset ? 1 : this.outputAmount();
		behaviour.promiseClearingInterval = reset ? -1 : this.promiseClearingInterval();
		behaviour.activeCraftingArrangement = reset ? List.of() : this.craftingArrangement();

		if (reset) {
			behaviour.forceClearPromises = true;
			behaviour.disconnectAll();
			behaviour.setFilter(ItemStack.EMPTY);
			behaviour.count = 0;
			be.redraw = true;
			return;
		}

		if (this.redstoneReset()) {
			behaviour.disconnectAllLinks();
			return;
		}

		for (Map.Entry<FactoryPanelPosition, Integer> entry : this.inputAmounts().entrySet()) {
			FactoryPanelPosition key = entry.getKey();
			FactoryPanelConnection connection = behaviour.targetedBy.get(key);
			if (connection != null) {
				connection.amount = entry.getValue();
			}
		}

		FactoryPanelPosition removeConnection = this.removeConnection();
		if (removeConnection != null) {
			behaviour.targetedBy.remove(removeConnection);
			behaviour.searchForCraftingRecipe();
			ServerFactoryPanelBehaviour source = ServerFactoryPanelBehaviour.at(
				be.getLevel(),
				removeConnection
			);
			if (source != null) {
				source.targeting.remove(behaviour.getPanelPosition());
				source.blockEntity.sendData();
			}
		}

		if (this.clearPromises()) {
			behaviour.forceClearPromises = true;
		}
	}

	@Override
	public PacketTypeProvider getTypeProvider() {
		return AllPackets.CONFIGURE_FACTORY_PANEL;
	}
}
