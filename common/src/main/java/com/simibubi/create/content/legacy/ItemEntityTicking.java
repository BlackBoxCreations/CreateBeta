package com.simibubi.create.content.legacy;

import net.minecraft.world.entity.item.ItemEntity;

/**
 * An item that does something every tick while it lies on the ground as an item entity.
 */
public interface ItemEntityTicking {
	void onItemEntityTick(ItemEntity entity);
}
