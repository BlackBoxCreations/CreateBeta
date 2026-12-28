package com.simibubi.create.infrastructure.component;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.jetbrains.annotations.Unmodifiable;
import org.jspecify.annotations.Nullable;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.simibubi.create.content.logistics.BigItemStack;
import com.simibubi.create.content.logistics.packager.InventorySummary;
import com.simibubi.create.content.logistics.tableCloth.TableClothBlockEntity;

import net.createmod.catnip.codecs.stream.CatnipStreamCodecBuilders;
import net.createmod.catnip.data.Couple;
import net.createmod.catnip.data.IntAttached;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.level.LevelAccessor;

public record ShoppingList(@Unmodifiable List<IntAttached<BlockPos>> purchases, UUID shopOwner, UUID shopNetwork) {
	public static final Codec<ShoppingList> CODEC = RecordCodecBuilder.create(instance -> instance.group(
		IntAttached.codec(BlockPos.CODEC).listOf().fieldOf("purchases").forGetter(ShoppingList::purchases),
		UUIDUtil.CODEC.fieldOf("shop_owner").forGetter(ShoppingList::shopOwner),
		UUIDUtil.CODEC.fieldOf("shop_network").forGetter(ShoppingList::shopNetwork)
	).apply(instance, ShoppingList::new));

	public static final StreamCodec<FriendlyByteBuf, ShoppingList> STREAM_CODEC = StreamCodec.composite(
		CatnipStreamCodecBuilders.list(IntAttached.streamCodec(BlockPos.STREAM_CODEC)),
		ShoppingList::purchases,
		UUIDUtil.STREAM_CODEC,
		ShoppingList::shopOwner,
		UUIDUtil.STREAM_CODEC,
		ShoppingList::shopNetwork,
		ShoppingList::new
	);

	public ShoppingList duplicate() {
		return new ShoppingList(
			new ArrayList<>(purchases.stream().map(ia -> IntAttached.with(ia.getFirst(), ia.getSecond())).toList()),
			shopOwner,
			shopNetwork
		);
	}

	public int getPurchases(BlockPos clothPos) {
		for (IntAttached<BlockPos> entry : purchases) {
			if (clothPos.equals(entry.getValue())) {
				return entry.getFirst();
			}
		}
		return 0;
	}

	public Couple<InventorySummary> bakeEntries(LevelAccessor level, @Nullable BlockPos clothPosToIgnore) {
		InventorySummary input = new InventorySummary();
		InventorySummary output = new InventorySummary();

		for (IntAttached<BlockPos> entry : purchases) {
			if (clothPosToIgnore != null && clothPosToIgnore.equals(entry.getValue())) {
				continue;
			}
			if (!(level.getBlockEntity(entry.getValue()) instanceof TableClothBlockEntity dcbe)) {
				continue;
			}
			input.add(dcbe.getPaymentItem(), dcbe.getPaymentAmount() * entry.getFirst());
			for (BigItemStack stackEntry : dcbe.requestData.encodedRequest().stacks()) {
				output.add(stackEntry.stack, stackEntry.count * entry.getFirst());
			}
		}

		return Couple.create(output, input);
	}

	public static class Mutable {
		private final List<IntAttached<BlockPos>> purchases = new ArrayList<>();
		private final UUID shopOwner;
		private final UUID shopNetwork;

		public Mutable(ShoppingList list) {
			purchases.addAll(list.purchases);
			shopOwner = list.shopOwner;
			shopNetwork = list.shopNetwork;
		}

		public void addPurchases(BlockPos clothPos, int amount) {
			for (IntAttached<BlockPos> entry : purchases) {
				if (clothPos.equals(entry.getValue())) {
					entry.setFirst(entry.getFirst() + amount);
					return;
				}
			}
			purchases.add(IntAttached.with(amount, clothPos));
		}

		public ShoppingList toImmutable() {
			return new ShoppingList(purchases, shopOwner, shopNetwork);
		}
	}
}
