package com.simibubi.create;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Supplier;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.content.contraptions.minecart.capability.MinecartController;
import com.simibubi.create.content.kinetics.deployer.CaptureDropsSerializer;
import com.simibubi.create.content.trains.entity.CarriageSyncData;
import com.simibubi.create.content.trains.entity.CarriageSyncDataSerializer;

import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SyncedDataHolder;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.SynchedEntityData.DataValue;
import net.minecraft.util.ClassTreeIdRegistry;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.equine.Horse;
import net.minecraft.world.entity.animal.parrot.Parrot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public class AllSynchedDatas {
	private static final Object LOCK = new Object();
	private static final Map<Class<?>, List<Entry<?>>> DECLARED = new IdentityHashMap<>();
	private static final ClassValue<SynchedData> TABLES = new ClassValue<>() {
		@Override
		protected SynchedData computeValue(Class<?> type) {
			return new SynchedData(type);
		}
	};
	/**
	 * Create's own entity data serializers by name, in the order they were made.
	 */
	public static final Map<String, EntityDataSerializer<?>> HANDLERS = new LinkedHashMap<>();
	public static final EntityDataSerializer<Optional<MinecartController>> MINECART_CONTROLLER_HANDLER = register("minecart_controller",
		MinecartController.PACKET_CODEC.apply(ByteBufCodecs::optional));
	public static final EntityDataSerializer<Optional<UUID>> OPTIONAL_UUID_HANDLER = register("optional_uuid", UUIDUtil.STREAM_CODEC.apply(
		ByteBufCodecs::optional));
	public static final EntityDataSerializer<Optional<List<ItemStack>>> CAPTURE_DROPS_HANDLER = register("capture_drops",
		CaptureDropsSerializer::new);
	public static final EntityDataSerializer<CarriageSyncData> CARRIAGE_DATA_HANDLER = register("carriage_data",
		CarriageSyncDataSerializer::new);
	public static final EntityDataSerializer<Optional<Vec3>> OPTIONAL_VEC3D_HANDLER = register("optional_vec3", Vec3.STREAM_CODEC.apply(
		ByteBufCodecs::optional));
	public static final EntityDataSerializer<CompoundTag> NBT_COMPOUND_HANDLER = register("compound_tag", ByteBufCodecs.TRUSTED_COMPOUND_TAG);
	public static final Entry<Integer> HAUNTING = register(Horse.class, EntityDataSerializers.INT, 0);
	public static final Entry<String> ITEM_TYPE = register(ItemEntity.class, EntityDataSerializers.STRING, "");
	public static final Entry<Integer> ITEM_TIME = register(ItemEntity.class, EntityDataSerializers.INT, 0);
	public static final Entry<Optional<BlockPos>> BYPASS_CRUSHING_WHEEL = register(
		ItemEntity.class,
		EntityDataSerializers.OPTIONAL_BLOCK_POS,
		Optional.empty()
	);
	public static final Entry<Optional<MinecartController>> MINECART_CONTROLLER = register(
		AbstractMinecart.class,
		MINECART_CONTROLLER_HANDLER,
		Optional.empty(),
		(entity, value) -> value.ifPresent(controller -> controller.setCart(entity))
	);
	public static final Entry<Integer> VISUAL_BACKTANK_AIR = register(Player.class, EntityDataSerializers.INT, 0);
	public static final Entry<Boolean> FIRE_IMMUNE = register(Player.class, EntityDataSerializers.BOOLEAN, false);
	public static final Entry<Boolean> HEAVY_BOOTS = register(Player.class, EntityDataSerializers.BOOLEAN, false);
	public static final Entry<Boolean> CRUSH_DROP = register(Entity.class, EntityDataSerializers.BOOLEAN, false);
	public static final Entry<Optional<List<ItemStack>>> CAPTURE_DROPS = register(
		Entity.class,
		CAPTURE_DROPS_HANDLER,
		Optional.empty()
	);
	public static final Entry<Boolean> CONTRAPTION_GROUNDED = register(
		Entity.class,
		EntityDataSerializers.BOOLEAN,
		false
	);
	public static final Entry<Optional<Vec3>> CONTRAPTION_DISMOUNT_LOCATION = register(
		LivingEntity.class,
		OPTIONAL_VEC3D_HANDLER,
		Optional.empty()
	);
	public static final Entry<Optional<Vec3>> CONTRAPTION_MOUNT_LOCATION = register(
		Player.class,
		OPTIONAL_VEC3D_HANDLER,
		Optional.empty()
	);
	public static final Entry<Boolean> IS_USING_LECTERN_CONTROLLER = register(
		Player.class,
		EntityDataSerializers.BOOLEAN,
		false
	);
	public static final Entry<CompoundTag> TOOLBOX = register(Player.class, NBT_COMPOUND_HANDLER, new CompoundTag());
	public static final Entry<Integer> LAST_OVERRIDE_LIMB_SWING_UPDATE = register(
		Player.class,
		EntityDataSerializers.INT,
		-1
	);
	public static final Entry<Float> OVERRIDE_LIMB_SWING = register(Player.class, EntityDataSerializers.FLOAT, 0.0F);
	public static final Entry<Boolean> PARROT_TRAIN_HAT = register(Parrot.class, EntityDataSerializers.BOOLEAN, false);

	private static <T> Entry<T> register(
		Class<? extends SyncedDataHolder> type,
		EntityDataSerializer<T> handler,
		T def
	) {
		return register(type, handler, def, null);
	}

	private static <E extends SyncedDataHolder, T> Entry<T> register(
		Class<E> type,
		EntityDataSerializer<T> handler,
		T def,
		@Nullable BiConsumer<E, T> onData
	) {
		Entry<T> entry = new Entry<>(handler, def, onData);
		DECLARED.computeIfAbsent(type, key -> new ArrayList<>()).add(entry);
		return entry;
	}

	private static <T> EntityDataSerializer<T> register(String name, StreamCodec<? super RegistryFriendlyByteBuf, T> codec) {
		EntityDataSerializer<T> handler = EntityDataSerializer.forValueType(codec);
		HANDLERS.put(name, handler);
		return handler;
	}

	private static <T> EntityDataSerializer<T> register(String name, Supplier<EntityDataSerializer<T>> factory) {
		EntityDataSerializer<T> handler = factory.get();
		HANDLERS.put(name, handler);
		return handler;
	}

	public static SynchedData get(Class<?> type) {
		return TABLES.get(type);
	}

	public static void onData(SyncedDataHolder entity, DataValue<?> entry) {
		TABLES.get(entity.getClass()).onData(entity, entry);
	}

	public static void register() {
	}

	/**
	 * Create's extra data slots for one entity class. Built once under a lock the first time the class is
	 * constructed, then only read, so entities can be made on any thread.
	 */
	public static class SynchedData {
		private final Class<?> type;
		private List<Consumer<SynchedEntityData.DataItem<?>[]>> actions = List.of();
		private @Nullable Int2ObjectMap<BiConsumer<? extends SyncedDataHolder, ?>> listeners;
		private volatile int size = -1;

		private SynchedData(Class<?> type) {
			this.type = type;
		}

		public int preparse(ClassTreeIdRegistry map, BiFunction<ClassTreeIdRegistry, Class<?>, Integer> factory) {
			int known = size;
			if (known >= 0) {
				return known;
			}
			synchronized (LOCK) {
				if (size < 0) {
					build(factory.apply(map, type));
				}
				return size;
			}
		}

		private void build(int index) {
			Deque<List<Entry<?>>> chain = new ArrayDeque<>();
			for (Class<?> key = type; key != null; key = key.getSuperclass()) {
				List<Entry<?>> declared = DECLARED.get(key);
				if (declared != null) {
					chain.addFirst(declared);
				}
			}
			List<Consumer<SynchedEntityData.DataItem<?>[]>> parsed = new ArrayList<>();
			Int2ObjectMap<BiConsumer<? extends SyncedDataHolder, ?>> found = null;
			for (List<Entry<?>> declared : chain) {
				for (Entry<?> entry : declared) {
					if (entry.listener != null) {
						if (found == null) {
							found = new Int2ObjectOpenHashMap<>();
						}
						found.put(index, entry.listener);
					}
					parsed.add(entry.add(type, index++));
				}
			}
			actions = parsed;
			listeners = found;
			size = index;
		}

		public void register(SynchedEntityData.DataItem<?>[] entries) {
			actions.forEach(action -> action.accept(entries));
		}

		@SuppressWarnings("unchecked")
		protected <E extends SyncedDataHolder, T> void onData(E entity, DataValue<T> serializedEntry) {
			if (size < 0 || listeners == null) {
				return;
			}
			BiConsumer<E, T> callback = (BiConsumer<E, T>) listeners.get(serializedEntry.id());
			if (callback != null) {
				callback.accept(entity, serializedEntry.value());
			}
		}
	}

	/**
	 * One extra data slot. Each entity class gets its own id for it, kept in a map that is replaced, never changed.
	 */
	public static class Entry<T> {
		private final EntityDataSerializer<T> handler;
		private final Supplier<T> def;
		private final @Nullable BiConsumer<? extends SyncedDataHolder, T> listener;
		private volatile Map<Class<?>, EntityDataAccessor<T>> accessors = Map.of();

		@SuppressWarnings("unchecked")
		private Entry(
			EntityDataSerializer<T> handler,
			T def,
			@Nullable BiConsumer<? extends SyncedDataHolder, T> listener
		) {
			this.handler = handler;
			if (def instanceof CompoundTag nbt) {
				this.def = () -> (T) nbt.copy();
			} else {
				this.def = () -> def;
			}
			this.listener = listener;
		}

		private Consumer<SynchedEntityData.DataItem<?>[]> add(Class<?> type, int id) {
			EntityDataAccessor<T> accessor = handler.createAccessor(id);
			Map<Class<?>, EntityDataAccessor<T>> next = new IdentityHashMap<>(accessors);
			next.put(type, accessor);
			accessors = next;
			return entries -> entries[id] = new SynchedEntityData.DataItem<>(accessor, def.get());
		}

		private EntityDataAccessor<T> accessor(Entity target) {
			return accessors.get(target.getClass());
		}

		public T get(Entity target) {
			return target.getEntityData().get(accessor(target));
		}

		public void set(Entity target, T value) {
			set(target, value, false);
		}

		public void set(Entity target, T value, boolean force) {
			target.getEntityData().set(accessor(target), value, force);
		}
	}
}
