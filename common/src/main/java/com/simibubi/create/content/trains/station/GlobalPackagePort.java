package com.simibubi.create.content.trains.station;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.simibubi.create.Create;
import com.simibubi.create.infrastructure.items.ItemStackHandler;

import net.minecraft.world.Container;

public class GlobalPackagePort {
	public static final Codec<GlobalPackagePort> CODEC = RecordCodecBuilder.create(instance -> instance.group(
		Codec.STRING.fieldOf("address").forGetter(i -> i.address),
		ItemStackHandler.CODEC.fieldOf("offlineBuffer").forGetter(i -> i.offlineBuffer),
		Codec.BOOL.fieldOf("primed").forGetter(i -> i.primed),
		Codec.BOOL.fieldOf("restoring").forGetter(i -> i.restoring)
	).apply(instance, GlobalPackagePort::new));

	public String address;
	public ItemStackHandler offlineBuffer;
	public boolean primed;
	private boolean restoring;

	public GlobalPackagePort() {
		this("", new ItemStackHandler(18), false, false);
	}

	private GlobalPackagePort(String address, ItemStackHandler offlineBuffer, boolean primed, boolean restoring) {
		this.address = address;
		this.offlineBuffer = offlineBuffer;
		this.primed = primed;
	}

	public void restoreOfflineBuffer(Container inventory) {
		if (!primed) {
			return;
		}

		restoring = true;

		for (int slot = 0, size = offlineBuffer.getContainerSize(); slot < size; slot++) {
			inventory.setItem(slot, offlineBuffer.getItem(slot));
		}

		restoring = false;
		primed = false;
	}

	public void saveOfflineBuffer(Container inventory) {
		if (restoring) {
			return;
		}

		for (int slot = 0, size = inventory.getContainerSize(); slot < size; slot++) {
			offlineBuffer.setItem(slot, inventory.getItem(slot));
		}

		Create.RAILWAYS.markTracksDirty();
	}
}
