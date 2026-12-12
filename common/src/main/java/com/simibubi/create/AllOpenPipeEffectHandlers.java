package com.simibubi.create;

import com.simibubi.create.AllTags.AllFluidTags;
import com.simibubi.create.api.effect.OpenPipeEffectHandler;
import com.simibubi.create.api.registry.SimpleRegistry;
import com.simibubi.create.impl.effect.LavaEffectHandler;
import com.simibubi.create.impl.effect.MilkEffectHandler;
import com.simibubi.create.impl.effect.PotionEffectHandler;
import com.simibubi.create.impl.effect.TeaEffectHandler;
import com.simibubi.create.impl.effect.WaterEffectHandler;

import net.minecraft.tags.FluidTags;

public class AllOpenPipeEffectHandlers {
	public static void register() {
		OpenPipeEffectHandler.REGISTRY.registerProvider(SimpleRegistry.Provider.forFluidTag(
			FluidTags.WATER,
			new WaterEffectHandler()
		));
		OpenPipeEffectHandler.REGISTRY.registerProvider(SimpleRegistry.Provider.forFluidTag(
			FluidTags.LAVA,
			new LavaEffectHandler()
		));
		OpenPipeEffectHandler.REGISTRY.registerProvider(SimpleRegistry.Provider.forFluidTag(
			AllFluidTags.MILK.tag,
			new MilkEffectHandler()
		));
		OpenPipeEffectHandler.REGISTRY.register(AllFluids.POTION, new PotionEffectHandler());
		OpenPipeEffectHandler.REGISTRY.register(AllFluids.TEA, new TeaEffectHandler());
	}
}
