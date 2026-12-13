package com.simibubi.create.content.legacy;

import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

import net.createmod.catnip.math.VecHelper;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Floats instead of falling, and puts on a little show when it first appears.
 */
public class NoGravMagicalDohickyItem extends Item implements ItemEntityTicking {
	private static final Set<ItemEntity> SHOWN = Collections.newSetFromMap(new WeakHashMap<>());

	public NoGravMagicalDohickyItem(Properties properties) {
		super(properties);
	}

	@Override
	public void onItemEntityTick(ItemEntity entity) {
		Level world = entity.level();
		Vec3 pos = entity.position();
		if (world.isClientSide()) {
			if (world.getRandom().nextFloat() < getIdleParticleChance(entity)) {
				Vec3 ppos = VecHelper.offsetRandomly(pos, world.getRandom(), .5f);
				world.addParticle(ParticleTypes.END_ROD, ppos.x, pos.y, ppos.z, 0, -.1f, 0);
			}
			if (entity.isSilent() && SHOWN.add(entity)) {
				Vec3 basemotion = new Vec3(0, 1, 0);
				world.addParticle(ColorParticleOption.create(ParticleTypes.FLASH, -1), pos.x, pos.y, pos.z, 0, 0, 0);
				for (int i = 0; i < 20; i++) {
					Vec3 motion = VecHelper.offsetRandomly(basemotion, world.getRandom(), 1);
					world.addParticle(ParticleTypes.WITCH, pos.x, pos.y, pos.z, motion.x, motion.y, motion.z);
					world.addParticle(ParticleTypes.END_ROD, pos.x, pos.y, pos.z, motion.x, motion.y, motion.z);
				}
			}
			return;
		}
		entity.setNoGravity(true);
	}

	protected float getIdleParticleChance(ItemEntity entity) {
		return Math.clamp(entity.getItem().getCount() - 10, 5, 100) / 64f;
	}

	/**
	 * Called on the server right after an item entity turned into this item. Silence tells clients to play the
	 * arrival effect.
	 */
	public void onCreated(ItemEntity entity) {
		entity.setSilent(true);
	}
}
