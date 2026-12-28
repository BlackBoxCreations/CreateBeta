package com.simibubi.create.compat.fabric;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.AllDataComponents;
import com.simibubi.create.AllFluidConfigs;
import com.simibubi.create.AllFluids;
import com.simibubi.create.content.fluids.potion.PotionFluidHandler;
import com.simibubi.create.infrastructure.component.BottleType;
import com.simibubi.create.infrastructure.fluid.FluidTintSource;

import net.fabricmc.fabric.api.transfer.v1.client.fluid.FluidVariantRenderHandler;
import net.fabricmc.fabric.api.transfer.v1.client.fluid.FluidVariantRendering;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariantAttributeHandler;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariantAttributes;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.alchemy.PotionContents;

public record PotionRenderHandler(
	FluidTintSource source) implements FluidVariantRenderHandler, FluidVariantAttributeHandler {
	public static final PotionRenderHandler INSTANCE = new PotionRenderHandler(AllFluidConfigs.TINT.get(AllFluids.POTION));

	@Override
	public Component getName(FluidVariant fluidVariant) {
		DataComponentMap components = fluidVariant.getComponents();
		PotionContents contents = components.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY);
		BottleType bottleType = components.getOrDefault(AllDataComponents.POTION_FLUID_BOTTLE_TYPE, BottleType.REGULAR);
		return contents.getName(PotionFluidHandler.itemFromBottleType(bottleType).getDescriptionId() + ".effect.");
	}

	@Override
	public int getColor(FluidVariant fluidVariant, @Nullable BlockAndTintGetter level, @Nullable BlockPos pos) {
		return source.get(fluidVariant.getFluid(), fluidVariant.getComponentsPatch());
	}

	public static void register() {
		FluidVariantRendering.register(AllFluids.POTION, INSTANCE);
		FluidVariantAttributes.register(AllFluids.POTION, INSTANCE);
	}
}
