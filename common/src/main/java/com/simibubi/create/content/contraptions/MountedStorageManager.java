package com.simibubi.create.content.contraptions;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;

import org.jspecify.annotations.Nullable;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Sets;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.ListBuilder;
import com.mojang.serialization.MapLike;
import com.mojang.serialization.RecordBuilder;
import com.simibubi.create.AllTags.AllMountedItemStorageTypeTags;
import com.simibubi.create.Create;
import com.simibubi.create.api.contraption.storage.SyncedMountedStorage;
import com.simibubi.create.api.contraption.storage.fluid.MountedFluidStorage;
import com.simibubi.create.api.contraption.storage.fluid.MountedFluidStorageType;
import com.simibubi.create.api.contraption.storage.fluid.MountedFluidStorageWrapper;
import com.simibubi.create.api.contraption.storage.item.MountedItemStorage;
import com.simibubi.create.api.contraption.storage.item.MountedItemStorageType;
import com.simibubi.create.api.contraption.storage.item.MountedItemStorageWrapper;
import com.simibubi.create.content.contraptions.MountedStorageSyncPacket;
import com.simibubi.create.foundation.codec.CreateCodecs;
import com.simibubi.create.infrastructure.items.CombinedInvWrapper;

import net.createmod.catnip.platform.CatnipServices;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public class MountedStorageManager {
	private Map<BlockPos, MountedItemStorage> itemsBuilder;
	private Map<BlockPos, MountedFluidStorage> fluidsBuilder;
	private Map<BlockPos, SyncedMountedStorage> syncedItemsBuilder;
	private Map<BlockPos, SyncedMountedStorage> syncedFluidsBuilder;

	private ImmutableMap<BlockPos, MountedItemStorage> allItemStorages;
	protected MountedItemStorageWrapper items;
	@Nullable
	protected MountedItemStorageWrapper fuelItems;
	protected MountedFluidStorageWrapper fluids;

	private ImmutableMap<BlockPos, SyncedMountedStorage> syncedItems;
	private ImmutableMap<BlockPos, SyncedMountedStorage> syncedFluids;

	private List<Container> externalHandlers;
	protected CombinedInvWrapper allItems;

	private int syncCooldown;

	private Set<BlockPos> interactablePositions;

	public MountedStorageManager() {
		reset();
	}

	public void initialize() {
		if (isInitialized()) {
			return;
		}

		allItemStorages = ImmutableMap.copyOf(itemsBuilder);

		items = new MountedItemStorageWrapper(subMap(allItemStorages, this::isExposed));

		allItems = items;
		itemsBuilder = null;

		ImmutableMap<BlockPos, MountedItemStorage> fuelMap = subMap(allItemStorages, this::canUseForFuel);
		fuelItems = fuelMap.isEmpty() ? null : new MountedItemStorageWrapper(fuelMap);

		ImmutableMap<BlockPos, MountedFluidStorage> fluids = ImmutableMap.copyOf(fluidsBuilder);
		this.fluids = new MountedFluidStorageWrapper(fluids);
		fluidsBuilder = null;

		syncedItems = ImmutableMap.copyOf(syncedItemsBuilder);
		syncedItemsBuilder = null;
		syncedFluids = ImmutableMap.copyOf(syncedFluidsBuilder);
		syncedFluidsBuilder = null;
	}

	private boolean isExposed(MountedItemStorage storage) {
		return !storage.type.is(AllMountedItemStorageTypeTags.INTERNAL.tag);
	}

	private boolean canUseForFuel(MountedItemStorage storage) {
		return isExposed(storage) && !storage.type.is(AllMountedItemStorageTypeTags.FUEL_BLACKLIST.tag);
	}

	private boolean isInitialized() {
		return itemsBuilder == null;
	}

	private void assertInitialized() {
		if (!isInitialized()) {
			throw new IllegalStateException("MountedStorageManager is uninitialized");
		}
	}

	protected void reset() {
		allItemStorages = null;
		items = null;
		fuelItems = null;
		fluids = null;
		externalHandlers = new ArrayList<>();
		allItems = null;
		itemsBuilder = new HashMap<>();
		fluidsBuilder = new HashMap<>();
		syncedItemsBuilder = new HashMap<>();
		syncedFluidsBuilder = new HashMap<>();
	}

	public void addBlock(
		Level level,
		BlockState state,
		BlockPos globalPos,
		BlockPos localPos,
		@Nullable BlockEntity be
	) {
		MountedItemStorageType<?> itemType = MountedItemStorageType.REGISTRY.get(state.getBlock());
		if (itemType != null) {
			MountedItemStorage storage = itemType.mount(level, state, globalPos, be);
			if (storage != null) {
				addStorage(storage, localPos);
			}
		}

		MountedFluidStorageType<?> fluidType = MountedFluidStorageType.REGISTRY.get(state.getBlock());
		if (fluidType != null) {
			MountedFluidStorage storage = fluidType.mount(level, state, globalPos, be);
			if (storage != null) {
				addStorage(storage, localPos);
			}
		}
	}

	public void unmount(Level level, StructureBlockInfo info, BlockPos globalPos, @Nullable BlockEntity be) {
		BlockPos localPos = info.pos();
		BlockState state = info.state();

		MountedItemStorage itemStorage = getAllItemStorages().get(localPos);
		if (itemStorage != null) {
			MountedItemStorageType<?> expectedType = MountedItemStorageType.REGISTRY.get(state.getBlock());
			if (itemStorage.type == expectedType) {
				itemStorage.unmount(level, state, globalPos, be);
			}
		}

		MountedFluidStorage fluidStorage = getFluids().storages.get(localPos);
		if (fluidStorage != null) {
			MountedFluidStorageType<?> expectedType = MountedFluidStorageType.REGISTRY.get(state.getBlock());
			if (fluidStorage.type == expectedType) {
				fluidStorage.unmount(level, state, globalPos, be);
			}
		}
	}

	public void tick(AbstractContraptionEntity entity) {
		if (syncCooldown > 0) {
			syncCooldown--;
			return;
		}

		Map<BlockPos, MountedItemStorage> items = new HashMap<>();
		Map<BlockPos, MountedFluidStorage> fluids = new HashMap<>();
		syncedItems.forEach((pos, storage) -> {
			if (storage.isDirty()) {
				items.put(pos, (MountedItemStorage) storage);
				storage.markClean();
			}
		});
		syncedFluids.forEach((pos, storage) -> {
			if (storage.isDirty()) {
				fluids.put(pos, (MountedFluidStorage) storage);
				storage.markClean();
			}
		});

		if (!items.isEmpty() || !fluids.isEmpty()) {
			MountedStorageSyncPacket packet = new MountedStorageSyncPacket(entity.getId(), items, fluids);
			CatnipServices.NETWORK.sendToClientsTrackingEntity(entity, packet);
			syncCooldown = 8;
		}
	}

	public void handleSync(MountedStorageSyncPacket packet, AbstractContraptionEntity entity) {
		ImmutableMap<BlockPos, MountedItemStorage> items = getAllItemStorages();
		MountedFluidStorageWrapper fluids = getFluids();
		reset();

		Map<SyncedMountedStorage, BlockPos> syncedStorages = new IdentityHashMap<>();

		try {
			itemsBuilder.putAll(items);
			fluidsBuilder.putAll(fluids.storages);
			packet.items().forEach((pos, storage) -> {
				itemsBuilder.put(pos, storage);
				syncedStorages.put((SyncedMountedStorage) storage, pos);
			});
			packet.fluids().forEach((pos, storage) -> {
				fluidsBuilder.put(pos, storage);
				syncedStorages.put((SyncedMountedStorage) storage, pos);
			});
		} catch (Throwable t) {
			Create.LOGGER.error("An error occurred while syncing a MountedStorageManager", t);
		}

		initialize();

		Contraption contraption = entity.getContraption();
		syncedStorages.forEach((storage, pos) -> storage.afterSync(contraption, pos));
	}

	public void read(ValueInput view, boolean clientPacket, @Nullable Contraption contraption) {
		reset();

		try {
			view.childrenListOrEmpty("items").forEach(item -> {
				BlockPos pos = item.read("pos", CreateCodecs.LENIENT_BLOCK_POS).orElseThrow();
				MountedItemStorage storage = item.read("storage", MountedItemStorage.CODEC).orElseThrow();
				addStorage(storage, pos);
			});

			view.childrenListOrEmpty("fluids").forEach(fluid -> {
				BlockPos pos = fluid.read("pos", CreateCodecs.LENIENT_BLOCK_POS).orElseThrow();
				MountedFluidStorage storage = fluid.read("storage", MountedFluidStorage.CODEC).orElseThrow();
				addStorage(storage, pos);
			});

			view.read("interactable_positions", CreateCodecs.BLOCK_POS_LIST_CODEC)
				.ifPresent(list -> interactablePositions = new HashSet<>(list));
		} catch (Throwable t) {
			Create.LOGGER.error("Error deserializing mounted storage", t);
		}

		initialize();
		afterSync(clientPacket, contraption);
	}

	public <T> void read(
		final DynamicOps<T> ops,
		MapLike<T> map,
		boolean clientPacket,
		@Nullable Contraption contraption
	) {
		reset();

		try {
			ops.getList(map.get("items")).ifSuccess(items -> items.accept(item -> {
				MapLike<T> data = ops.getMap(item).getOrThrow();
				BlockPos pos = CreateCodecs.LENIENT_BLOCK_POS.parse(ops, data.get("pos")).getOrThrow();
				MountedItemStorage storage = MountedItemStorage.CODEC.parse(ops, data.get("storage")).getOrThrow();
				addStorage(storage, pos);
			}));

			ops.getList(map.get("fluids")).ifSuccess(fluids -> fluids.accept(fluid -> {
				MapLike<T> data = ops.getMap(fluid).getOrThrow();
				BlockPos pos = CreateCodecs.LENIENT_BLOCK_POS.parse(ops, data.get("pos")).getOrThrow();
				MountedFluidStorage storage = MountedFluidStorage.CODEC.parse(ops, data.get("storage")).getOrThrow();
				addStorage(storage, pos);
			}));

			CreateCodecs.BLOCK_POS_LIST_CODEC.parse(ops, map.get("interactable_positions"))
				.ifSuccess(list -> interactablePositions = new HashSet<>(list));
		} catch (Throwable t) {
			Create.LOGGER.error("Error deserializing mounted storage", t);
		}

		initialize();
		afterSync(clientPacket, contraption);
	}

	private void afterSync(boolean clientPacket, @Nullable Contraption contraption) {
		if (!clientPacket || contraption == null) {
			return;
		}

		getAllItemStorages().forEach((pos, storage) -> {
			if (storage instanceof SyncedMountedStorage synced) {
				synced.afterSync(contraption, pos);
			}
		});
		getFluids().storages.forEach((pos, storage) -> {
			if (storage instanceof SyncedMountedStorage synced) {
				synced.afterSync(contraption, pos);
			}
		});
	}

	public void write(ValueOutput view, boolean clientPacket) {
		ValueOutput.ValueOutputList items = view.childrenList("items");
		getAllItemStorages().forEach((pos, storage) -> {
			if (!clientPacket || storage instanceof SyncedMountedStorage) {
				ValueOutput item = items.addChild();
				item.store("pos", BlockPos.CODEC, pos);
				item.store("storage", MountedItemStorage.CODEC, storage);
			}
		});

		ValueOutput.ValueOutputList fluids = view.childrenList("fluids");
		getFluids().storages.forEach((pos, storage) -> {
			if (!clientPacket || storage instanceof SyncedMountedStorage) {
				ValueOutput fluid = fluids.addChild();
				fluid.store("pos", BlockPos.CODEC, pos);
				fluid.store("storage", MountedFluidStorage.CODEC, storage);
			}
		});

		if (clientPacket) {
			List<BlockPos> list = Sets.union(getAllItemStorages().keySet(), getFluids().storages.keySet()).stream()
				.toList();
			view.store("interactable_positions", CreateCodecs.BLOCK_POS_LIST_CODEC, list);
		}
	}

	public <T> void write(final DynamicOps<T> ops, final T empty, RecordBuilder<T> map, boolean clientPacket) {
		ListBuilder<T> items = ops.listBuilder();
		getAllItemStorages().forEach((pos, storage) -> {
			if (!clientPacket || storage instanceof SyncedMountedStorage) {
				RecordBuilder<T> item = ops.mapBuilder();
				item.add("pos", pos, BlockPos.CODEC);
				item.add("storage", storage, MountedItemStorage.CODEC);
				items.add(item.build(empty));
			}
		});
		map.add("items", items.build(empty));

		ListBuilder<T> fluids = ops.listBuilder();
		getFluids().storages.forEach((pos, storage) -> {
			if (!clientPacket || storage instanceof SyncedMountedStorage) {
				RecordBuilder<T> fluid = ops.mapBuilder();
				fluid.add("pos", pos, BlockPos.CODEC);
				fluid.add("storage", storage, MountedFluidStorage.CODEC);
				fluids.add(fluid.build(empty));
			}
		});
		map.add("fluids", fluids.build(empty));

		if (clientPacket) {
			List<BlockPos> list = Sets.union(getAllItemStorages().keySet(), getFluids().storages.keySet()).stream()
				.toList();
			map.add("interactable_positions", list, CreateCodecs.BLOCK_POS_LIST_CODEC);
		}
	}

	public void attachExternal(Container externalStorage) {
		externalHandlers.add(externalStorage);
		int size = externalHandlers.size();
		Container[] all = new Container[size + 1];
		all[0] = items;
		for (int i = 0; i < size; i++) {
			all[i + 1] = externalHandlers.get(i);
		}

		allItems = new CombinedInvWrapper(all);
	}

	/**
	 * The primary way to access a contraption's inventory. Includes all
	 * non-internal mounted storages as well as all external storage.
	 */
	public CombinedInvWrapper getAllItems() {
		assertInitialized();
		return allItems;
	}

	/**
	 * Gets a map of all MountedItemStorages in the contraption, irrelevant of them being internal or providing fuel.
	 */
	public ImmutableMap<BlockPos, MountedItemStorage> getAllItemStorages() {
		assertInitialized();
		return allItemStorages;
	}

	/**
	 * Gets an item handler wrapping all non-internal mounted storages. This is not
	 * the whole contraption inventory as it does not include external storages.
	 * Most often, you want {@link #getAllItems()}, which does.
	 */
	public MountedItemStorageWrapper getMountedItems() {
		assertInitialized();
		return items;
	}

	/**
	 * Gets an item handler wrapping all non-internal mounted storages that provide fuel.
	 * May be null if none are present.
	 */
	@Nullable
	public MountedItemStorageWrapper getFuelItems() {
		assertInitialized();
		return fuelItems;
	}

	/**
	 * Gets a fluid handler wrapping all mounted fluid storages.
	 */
	public MountedFluidStorageWrapper getFluids() {
		assertInitialized();
		return fluids;
	}

	public boolean handlePlayerStorageInteraction(Contraption contraption, Player player, BlockPos localPos) {
		if (!(player instanceof ServerPlayer serverPlayer)) {
			return interactablePositions != null && interactablePositions.contains(localPos);
		}

		StructureBlockInfo info = contraption.getBlocks().get(localPos);
		if (info == null) {
			return false;
		}

		MountedStorageManager storageManager = contraption.getStorage();
		MountedItemStorage storage = storageManager.getAllItemStorages().get(localPos);

		if (storage != null) {
			return storage.handleInteraction(serverPlayer, contraption, info);
		}
		return false;
	}

	private void addStorage(MountedItemStorage storage, BlockPos pos) {
		itemsBuilder.put(pos, storage);
		if (storage instanceof SyncedMountedStorage synced) {
			syncedItemsBuilder.put(pos, synced);
		}
	}

	private void addStorage(MountedFluidStorage storage, BlockPos pos) {
		fluidsBuilder.put(pos, storage);
		if (storage instanceof SyncedMountedStorage synced) {
			syncedFluidsBuilder.put(pos, synced);
		}
	}

	private static <K, V> ImmutableMap<K, V> subMap(Map<K, V> map, Predicate<V> predicate) {
		ImmutableMap.Builder<K, V> builder = ImmutableMap.builder();
		map.forEach((key, value) -> {
			if (predicate.test(value)) {
				builder.put(key, value);
			}
		});
		return builder.build();
	}
}
