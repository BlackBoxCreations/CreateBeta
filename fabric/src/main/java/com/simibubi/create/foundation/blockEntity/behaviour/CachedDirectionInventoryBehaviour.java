package com.simibubi.create.foundation.blockEntity.behaviour;

import java.util.function.BiFunction;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.fabricmc.fabric.api.transfer.v1.item.ContainerStorage;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.minecraft.core.Direction;
import net.minecraft.world.Container;

public class CachedDirectionInventoryBehaviour<T extends SmartBlockEntity> extends BlockEntityBehaviour<T> {
	public static final BehaviourType<CachedDirectionInventoryBehaviour<?>> TYPE = new BehaviourType<>();
	private final BiFunction<T, @Nullable Direction, @Nullable Container> factory;
	@SuppressWarnings("unchecked")
	@Nullable Storage<ItemVariant>[] sides = new Storage[7];

	public CachedDirectionInventoryBehaviour(T be, BiFunction<T, Direction, @Nullable Container> factory) {
		super(be);
		this.factory = factory;
	}

	public static @Nullable <T extends SmartBlockEntity> Storage<ItemVariant> get(T be, @Nullable Direction side) {
		return be.getBehaviour(TYPE).get(side);
	}

	@Nullable
	public Storage<ItemVariant> get(@Nullable Direction side) {
		int i = side == null ? 6 : side.get3DDataValue();
		Storage<ItemVariant> sideStorage = sides[i];
		if (sideStorage == null) {
			Container inventory = factory.apply(blockEntity, side);
			if (inventory != null) {
				sideStorage = sides[i] = ContainerStorage.of(inventory, null);
			}
		}
		return sideStorage;
	}

	@Override
	public BehaviourType<?> getType() {
		return TYPE;
	}
}
