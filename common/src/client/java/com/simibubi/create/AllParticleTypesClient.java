package com.simibubi.create;

import static com.simibubi.create.AllParticleTypes.*;

import com.simibubi.create.content.fluids.particle.BasinFluidParticle;
import com.simibubi.create.content.kinetics.base.RotationIndicatorParticle;
import com.simibubi.create.content.kinetics.fan.AirFlowParticle;
import com.simibubi.create.content.kinetics.steamEngine.SteamJetParticle;
import com.simibubi.create.content.trains.CubeParticle;
import com.simibubi.create.foundation.particle.AirParticle;
import com.simibubi.create.infrastructure.particle.BasicParticleFactory;
import com.simibubi.create.infrastructure.particle.FluidParticle;

import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleResources;
import net.minecraft.core.WritableRegistry;

public class AllParticleTypesClient {
	/**
	 * Adds Create's particle providers to the client registry. Goes through vanilla's own helper so sprite based
	 * particles get their sprite sets loaded like vanilla ones.
	 */
	@SuppressWarnings("unchecked")
	public static void register() {
		WritableRegistry<ParticleProvider<?>> particle = (WritableRegistry<ParticleProvider<?>>) BuiltInClientRegistries.PARTICLE_PROVIDER;
		ParticleResources.register(particle, ROTATION_INDICATOR, RotationIndicatorParticle.Factory::new);
		ParticleResources.register(particle, AIR_FLOW, AirFlowParticle.Factory::new);
		ParticleResources.register(particle, AIR, AirParticle.Factory::new);
		ParticleResources.register(particle, STEAM_JET, SteamJetParticle.Factory::new);
		ParticleResources.register(particle, CUBE, new CubeParticle.Factory());
		ParticleResources.register(particle, FLUID_PARTICLE, new FluidParticle.Factory());
		ParticleResources.register(particle, BASIN_FLUID, new BasinFluidParticle.Factory());
		ParticleResources.register(particle, WIFI, BasicParticleFactory::wifi);
		ParticleResources.register(particle, SOUL, BasicParticleFactory::soul);
		ParticleResources.register(particle, SOUL_BASE, BasicParticleFactory::soulBase);
		ParticleResources.register(particle, SOUL_PERIMETER, BasicParticleFactory::soul);
		ParticleResources.register(particle, SOUL_EXPANDING_PERIMETER, BasicParticleFactory::soul);
	}
}
