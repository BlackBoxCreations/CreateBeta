package com.simibubi.create.content.legacy;

import net.minecraft.world.entity.item.ItemEntity;

public class ShadowSteelItem extends NoGravMagicalDohickyItem {
	public ShadowSteelItem(Properties properties) {
		super(properties);
	}

	@Override
	public void onCreated(ItemEntity entity) {
		super.onCreated(entity);
		float yMotion = (float) (entity.fallDistance + 3) / 50f;
		entity.setDeltaMovement(0, yMotion, 0);
	}

	@Override
	protected float getIdleParticleChance(ItemEntity entity) {
		return (float) (Math.clamp(
			entity.getItem().getCount() - 10,
			Math.clamp(entity.getDeltaMovement().y * 20, 5, 20),
			100
		) / 64f);
	}
}
