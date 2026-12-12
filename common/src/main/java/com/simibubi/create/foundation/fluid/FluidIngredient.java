package com.simibubi.create.foundation.fluid;

import java.util.List;
import java.util.function.Predicate;

import com.mojang.serialization.Codec;
import com.simibubi.create.infrastructure.fluids.FluidStack;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.level.material.Fluid;

public interface FluidIngredient extends Predicate<FluidStack> {
	Codec<FluidIngredient> CODEC = FluidIngredientSerializer.CODEC.dispatch(
		FluidIngredient::getSerializer,
		FluidIngredientSerializer::codec
	);
	StreamCodec<RegistryFriendlyByteBuf, FluidIngredient> PACKET_CODEC = FluidIngredientSerializer.PACKET_CODEC.dispatch(FluidIngredient::getSerializer,
		FluidIngredientSerializer::packetCodec
	);

	int amount();

	@Override
	boolean test(FluidStack stack);

	List<Fluid> getMatchingFluids();

	List<FluidStack> getMatchingFluidStacks();

	FluidIngredientSerializer getSerializer();
}