package com.simibubi.create.infrastructure.transfer;

import java.util.Map;
import java.util.Objects;

import com.google.common.collect.MapMaker;
import com.simibubi.create.AllDataComponents;
import com.simibubi.create.infrastructure.fluids.FluidStack;

import it.unimi.dsi.fastutil.objects.Reference2ObjectMap;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.PatchedDataComponentMap;

import net.neoforged.neoforge.transfer.fluid.FluidResource;

/**
 * Going between NeoForge fluid resources and Create's fluid stacks. Create stacks may carry their tank's capacity as
 * a component, which never counts when comparing fluids.
 */
public final class FluidResources {
	private static final Map<FluidResource, FluidStack> CACHE = new MapMaker().weakKeys().makeMap();

	private FluidResources() {
	}

	/**
	 * A one unit stack of the resource, shared and never to be changed.
	 */
	public static FluidStack cachedStack(FluidResource resource) {
		return CACHE.computeIfAbsent(resource, FluidResources::toStack);
	}

	public static FluidStack toStack(FluidResource resource) {
		return new FluidStack(resource.value(), 1, resource.getComponentsPatch());
	}

	public static FluidResource toResource(FluidStack stack) {
		return stack.isEmpty() ? FluidResource.EMPTY : FluidResource.of(stack.getFluid(), stack.getComponentChanges());
	}

	public static boolean matches(FluidResource resource, FluidStack stack) {
		if (resource.isEmpty() || resource.value() != stack.getFluid()) {
			return false;
		}
		PatchedDataComponentMap stackComponents = stack.directComponents();
		if (resource.getComponentsPatch().isEmpty()) {
			Reference2ObjectMap<DataComponentType<?>, Object> patch = stackComponents.patch;
			int size = patch.size();
			return size == 0 || size == 1 && patch.containsKey(AllDataComponents.FLUID_MAX_CAPACITY);
		}
		DataComponentMap resourceComponents = resource.getComponents();
		if (resourceComponents instanceof PatchedDataComponentMap patched) {
			return FluidStack.areFluidsAndComponentsEqualIgnoreCapacity(stackComponents, patched);
		}
		FluidStack plain = stack.copy();
		plain.remove(AllDataComponents.FLUID_MAX_CAPACITY);
		return Objects.equals(plain.getComponentChanges(), resource.getComponentsPatch());
	}
}
