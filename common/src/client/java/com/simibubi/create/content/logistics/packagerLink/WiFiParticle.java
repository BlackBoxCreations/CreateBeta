package com.simibubi.create.content.logistics.packagerLink;

import org.joml.Quaternionf;

import com.simibubi.create.content.equipment.bell.CustomRotationParticle;

import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

public class WiFiParticle extends CustomRotationParticle {
	private final boolean downward;

	public WiFiParticle(
		SimpleParticleType type,
		SpriteSet spriteSet,
		ClientLevel worldIn,
		double x,
		double y,
		double z,
		double vx,
		double vy,
		double vz,
		RandomSource random
	) {
		super(worldIn, x, y + (vy < 0 ? -1 : 1), z, spriteSet, 0);
		quadSize = 0.5f;
		setSize(quadSize, quadSize);
		loopLength = 16;
		lifetime = 16;
		setSpriteFromAge(spriteSet);
		stoppedByCollision = true;
		downward = vy < 0;
	}

	@Override
	public void tick() {
		setSpriteFromAge(sprites);
		if (age++ >= lifetime) {
			remove();
		}
	}

	@Override
	public Quaternionf getCustomRotation(Camera camera, float partialTicks) {
		Quaternionf rotation = camera.rotation();
		Quaternionf quaternionf = new Quaternionf(0, rotation.y, 0, rotation.w);
		if (downward) {
			quaternionf.rotateZ(Mth.PI);
		}
		return quaternionf;
	}
}
