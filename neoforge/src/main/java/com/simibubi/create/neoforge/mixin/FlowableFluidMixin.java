package com.simibubi.create.neoforge.mixin;

import org.spongepowered.asm.mixin.Mixin;

import com.simibubi.create.infrastructure.fluids.FlowableFluid;
import com.simibubi.create.neoforge.NeoForgeFluidTypes;

import net.minecraft.world.level.material.WaterFluid;

import net.neoforged.neoforge.fluids.FluidType;

@Mixin(FlowableFluid.class)
public abstract class FlowableFluidMixin extends WaterFluid {
	@Override
	public FluidType getFluidType() {
		return NeoForgeFluidTypes.of(this);
	}
}
