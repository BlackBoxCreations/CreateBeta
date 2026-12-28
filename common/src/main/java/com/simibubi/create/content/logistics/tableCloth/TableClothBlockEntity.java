package com.simibubi.create.content.logistics.tableCloth;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.AllBlockEntityTypes;
import com.simibubi.create.AllItems;
import com.simibubi.create.AllSoundEvents;
import com.simibubi.create.AllTags.AllBlockTags;
import com.simibubi.create.api.contraption.transformable.TransformableBlockEntity;
import com.simibubi.create.compat.computercraft.AbstractComputerBehaviour;
import com.simibubi.create.content.contraptions.StructureTransform;
import com.simibubi.create.content.logistics.BigItemStack;
import com.simibubi.create.content.logistics.packager.InventorySummary;
import com.simibubi.create.content.logistics.redstoneRequester.AutoRequestData;
import com.simibubi.create.content.logistics.stockTicker.LogisticalStockRequestPacket;
import com.simibubi.create.content.logistics.stockTicker.StockTickerBlockEntity;
import com.simibubi.create.content.logistics.tableCloth.ShopUpdatePacket;
import com.simibubi.create.foundation.blockEntity.RemoveBlockEntityPacket;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.ServerFilteringBehaviour;
import com.simibubi.create.foundation.codec.CreateCodecs;
import com.simibubi.create.foundation.codec.QuietRead;
import com.simibubi.create.infrastructure.component.ShoppingList;
import com.simibubi.create.infrastructure.component.ShoppingList.Mutable;

import net.createmod.catnip.data.IntAttached;
import net.createmod.catnip.platform.CatnipServices;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.Prediction;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;

public class TableClothBlockEntity extends SmartBlockEntity implements TransformableBlockEntity {

	public AutoRequestData requestData;
	public List<ItemStack> manuallyAddedItems;
	public @Nullable UUID owner;

	public Direction facing;
	public boolean sideOccluded;
	public ServerFilteringBehaviour priceTag;

	private @Nullable List<ItemStack> renderedItemsForShop;

	public TableClothBlockEntity(BlockPos pos, BlockState state) {
		super(AllBlockEntityTypes.TABLE_CLOTH.get(), pos, state);
		manuallyAddedItems = new ArrayList<>();
		requestData = new AutoRequestData();
		owner = null;
		facing = Direction.SOUTH;
	}

	@Override
	public void addBehaviours(List<BlockEntityBehaviour<?>> behaviours) {
		behaviours.add(priceTag = new ServerTableClothFilteringBehaviour(this));
	}

	public List<ItemStack> getShopItemsForRender() {
		if (renderedItemsForShop == null) {
			renderedItemsForShop = requestData.encodedRequest().stacks().stream().map(b -> b.stack).limit(4).toList();
		}
		return renderedItemsForShop;
	}

	public List<ItemStack> getItemsForRender() {
		if (isShop()) {
			if (renderedItemsForShop == null) {
				renderedItemsForShop = requestData.encodedRequest().stacks().stream().map(b -> b.stack).limit(4)
					.toList();
			}
			return renderedItemsForShop;
		}

		return manuallyAddedItems;
	}

	public void invalidateItemsForRender() {
		renderedItemsForShop = null;
	}

	public void notifyShopUpdate() {
		if (level instanceof ServerLevel serverLevel) {
			ShopUpdatePacket packet = new ShopUpdatePacket(worldPosition);
			for (ServerPlayer player : serverLevel.getChunkSource().chunkMap.getPlayers(
				ChunkPos.containing(worldPosition), false)) {
				CatnipServices.NETWORK.sendToClient(player, packet);
			}
		}
	}

	@Override
	public void lazyTick() {
		super.lazyTick();
		BlockPos relativePos = worldPosition.relative(facing);
		sideOccluded = level.getBlockState(relativePos)
			.is(AllBlockTags.TABLE_CLOTHS.tag) || Block.isFaceFull(
			level.getBlockState(relativePos.below())
				.getOcclusionShape(), facing.getOpposite()
		);
	}

	@Override
	protected AABB createRenderBoundingBox() {
		return super.createRenderBoundingBox().inflate(1);
	}

	public boolean isShop() {
		return !requestData.encodedRequest().isEmpty();
	}

	public InteractionResult use(Player player, BlockHitResult ray) {
		if (isShop()) {
			return useShop(player);
		}

		ItemStack heldItem = player.getItemInHand(InteractionHand.MAIN_HAND);

		if (heldItem.isEmpty()) {
			if (manuallyAddedItems.isEmpty()) {
				return InteractionResult.SUCCESS;
			}
			player.setItemInHand(InteractionHand.MAIN_HAND, manuallyAddedItems.remove(manuallyAddedItems.size() - 1));
			level.playSound(null, worldPosition, SoundEvents.ITEM_FRAME_REMOVE_ITEM, SoundSource.BLOCKS, 0.5f, 1.0f);

			if (manuallyAddedItems.isEmpty() && !AbstractComputerBehaviour.contains(this)) {
				level.setBlock(
					worldPosition,
					getBlockState().setValue(TableClothBlock.HAS_BE, false),
					Block.UPDATE_ALL
				);
				if (level instanceof ServerLevel serverLevel) {
					RemoveBlockEntityPacket packet = new RemoveBlockEntityPacket(worldPosition);
					for (ServerPlayer serverPlayer : serverLevel.getChunkSource().chunkMap.getPlayers(
						ChunkPos.containing(worldPosition), false)) {
						CatnipServices.NETWORK.sendToClient(serverPlayer, packet);
					}
				}
			} else {
				notifyUpdate();
			}

			return InteractionResult.SUCCESS;
		}

		if (manuallyAddedItems.size() >= 4) {
			return InteractionResult.SUCCESS;
		}

		level.playSound(null, worldPosition, SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.BLOCKS, 0.5f, 1.0f);
		manuallyAddedItems.add(heldItem.copyWithCount(1));
		facing = player.getDirection().getOpposite();
		heldItem.shrink(1);
		if (heldItem.isEmpty()) {
			player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
		}
		notifyUpdate();
		return InteractionResult.SUCCESS;
	}

	public InteractionResult useShop(Player player) {
		ItemStack itemInHand = player.getItemInHand(InteractionHand.MAIN_HAND);
		ItemStack prevListItem = ItemStack.EMPTY;
		boolean addOntoList = false;

		for (int i = 0; i < 9; i++) {
			ItemStack item = player.getInventory().getItem(i);
			if (!AllItems.SHOPPING_LIST.isIn(item)) {
				continue;
			}
			prevListItem = item;
			addOntoList = true;
			player.getInventory().setItem(i, ItemStack.EMPTY);
		}

		if (AllItems.SHOPPING_LIST.isIn(itemInHand)) {
			prevListItem = itemInHand;
			addOntoList = true;
		}

		if (!itemInHand.isEmpty() && !addOntoList) {
			player.sendOverlayMessage(Component.translatable("create.stock_keeper.shopping_list_empty_hand"));
			AllSoundEvents.DENY.playOnServer(level, worldPosition, 0.5f, 1);
			return InteractionResult.SUCCESS;
		}

		if (getPaymentItem().isEmpty()) {
			player.sendOverlayMessage(Component.translatable("create.stock_keeper.no_price_set"));
			AllSoundEvents.DENY.playOnServer(level, worldPosition, 0.5f, 1);
			return InteractionResult.SUCCESS;
		}

		UUID tickerID = null;
		BlockPos tickerPos = requestData.targetOffset().offset(worldPosition);
		if (level.getBlockEntity(tickerPos) instanceof StockTickerBlockEntity stbe && stbe.isKeeperPresent()) {
			tickerID = stbe.behaviour.freqId;
		}

		int stockLevel = getStockLevelForTrade(ShoppingListItem.getList(prevListItem));

		if (tickerID == null) {
			player.sendOverlayMessage(Component.translatable("create.stock_keeper.keeper_missing")
				.withStyle(ChatFormatting.RED));
			AllSoundEvents.DENY.playOnServer(level, worldPosition, 0.5f, 1);
			return InteractionResult.SUCCESS;
		}

		if (stockLevel == 0) {
			player.sendOverlayMessage(Component.translatable("create.stock_keeper.out_of_stock")
				.withStyle(ChatFormatting.RED));
			AllSoundEvents.DENY.playOnServer(level, worldPosition, 0.5f, 1);
			if (!prevListItem.isEmpty()) {
				if (player.getItemInHand(InteractionHand.MAIN_HAND).isEmpty()) {
					player.setItemInHand(InteractionHand.MAIN_HAND, prevListItem);
				} else {
					player.getInventory().placeItemBackInInventory(prevListItem, Prediction.SERVER_ONLY);
				}
			}

			return InteractionResult.SUCCESS;
		}

		ShoppingList list = new ShoppingList(new ArrayList<>(), owner, tickerID);

		if (addOntoList) {
			ShoppingList prevList = ShoppingListItem.getList(prevListItem).duplicate();
			if (owner.equals(prevList.shopOwner()) && tickerID.equals(prevList.shopNetwork())) {
				list = prevList;
			} else {
				addOntoList = false;
			}
		}

		if (list.getPurchases(worldPosition) >= stockLevel) {
			for (IntAttached<BlockPos> entry : list.purchases()) {
				if (worldPosition.equals(entry.getValue())) {
					entry.setFirst(Math.min(stockLevel, entry.getFirst()));
				}
			}

			player.sendOverlayMessage(Component.translatable("create.stock_keeper.limited_stock")
				.withStyle(ChatFormatting.RED));
		} else {
			AllSoundEvents.CONFIRM_2.playOnServer(level, worldPosition, 0.5f, 1.0f);

			Mutable mutable = new Mutable(list);
			mutable.addPurchases(worldPosition, 1);
			list = mutable.toImmutable();

			if (!addOntoList) {
				player.sendOverlayMessage(Component.translatable("create.stock_keeper.use_list_to_add_purchases")
					.withColor(0xeeeeee));
			}
			if (!addOntoList) {
				level.playSound(null, worldPosition, SoundEvents.BOOK_PAGE_TURN, SoundSource.BLOCKS, 1, 1.5f);
			}
		}

		ItemStack newListItem = ShoppingListItem.saveList(
			AllItems.SHOPPING_LIST.get().getDefaultInstance(),
			list,
			requestData.encodedTargetAddress()
		);

		if (player.getItemInHand(InteractionHand.MAIN_HAND).isEmpty()) {
			player.setItemInHand(InteractionHand.MAIN_HAND, newListItem);
		} else {
			player.getInventory().placeItemBackInInventory(newListItem, Prediction.SERVER_ONLY);
		}

		return InteractionResult.SUCCESS;
	}

	public int getStockLevelForTrade(@Nullable ShoppingList otherPurchases) {
		BlockPos tickerPos = requestData.targetOffset().offset(worldPosition);
		if (!(level.getBlockEntity(tickerPos) instanceof StockTickerBlockEntity stbe)) {
			return 0;
		}

		InventorySummary recentSummary;

		if (level.isClientSide()) {
			if (stbe.getTicksSinceLastUpdate() > 15) {
				stbe.resetTicksSinceLastUpdate();
				CatnipServices.NETWORK.sendToServer(new LogisticalStockRequestPacket(stbe.getBlockPos()));
			}
			recentSummary = stbe.getLastClientsideStockSnapshotAsSummary();
		} else {
			recentSummary = stbe.getRecentSummary();
		}

		if (recentSummary == null) {
			return 0;
		}

		InventorySummary modifierSummary = new InventorySummary();
		if (otherPurchases != null) {
			modifierSummary = otherPurchases.bakeEntries(level, worldPosition).getFirst();
		}

		int smallestQuotient = Integer.MAX_VALUE;
		for (BigItemStack entry : requestData.encodedRequest().stacks()) {
			if (entry.count > 0) {
				smallestQuotient = Math.min(
					smallestQuotient,
					(recentSummary.getCountOf(entry.stack) - modifierSummary.getCountOf(entry.stack)) / entry.count
				);
			}
		}

		return smallestQuotient;
	}

	@Override
	protected void write(ValueOutput view, boolean clientPacket) {
		super.write(view, clientPacket);
		view.store("Items", CreateCodecs.ITEM_LIST_CODEC, manuallyAddedItems);
		view.store("Facing", Direction.CODEC, facing);
		view.store("RequestData", AutoRequestData.CODEC, requestData);
		if (owner != null) {
			view.store("OwnerUUID", UUIDUtil.CODEC, owner);
		}
	}

	@Override
	protected void read(ValueInput view, boolean clientPacket) {
		super.read(view, clientPacket);
		manuallyAddedItems.clear();
		view.read("Items", CreateCodecs.ITEM_LIST_CODEC).ifPresent(list -> manuallyAddedItems.addAll(list));
		requestData = view.read("RequestData", AutoRequestData.CODEC).orElseGet(AutoRequestData::new);
		owner = view.read("OwnerUUID", UUIDUtil.CODEC).orElse(null);
		facing = QuietRead.read(view, "Facing", Direction.CODEC)
			.or(() -> view.getInt("Facing").map(value -> Direction.from2DDataValue(Mth.positiveModulo(value, 4))))
			.orElse(Direction.DOWN);
	}

	@Override
	public void destroy() {
		super.destroy();
		manuallyAddedItems.forEach(stack -> Containers.dropItemStack(
			level,
			worldPosition.getX(),
			worldPosition.getY(),
			worldPosition.getZ(),
			stack
		));
		manuallyAddedItems.clear();
	}

	public ItemStack getPaymentItem() {
		return priceTag.getFilter();
	}

	public int getPaymentAmount() {
		return priceTag.getFilter().isEmpty() ? 1 : priceTag.count;
	}

	@Override
	public void transform(BlockEntity blockEntity, StructureTransform transform) {
		facing = transform.mirrorFacing(facing);
		if (transform.rotationAxis == Axis.Y) {
			facing = transform.rotateFacing(facing);
		}
		notifyUpdate();
	}
}
