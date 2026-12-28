package com.simibubi.create;

import com.simibubi.create.AllEntityTypes;
import com.simibubi.create.content.contraptions.actors.seat.SeatRenderer;
import com.simibubi.create.content.contraptions.glue.SuperGlueRenderer;
import com.simibubi.create.content.contraptions.render.ContraptionEntityRenderer;
import com.simibubi.create.content.contraptions.render.ContraptionVisual;
import com.simibubi.create.content.contraptions.render.ControlledContraptionEntityRenderer;
import com.simibubi.create.content.contraptions.render.ControlledContraptionVisual;
import com.simibubi.create.content.contraptions.render.OrientedContraptionEntityRenderer;
import com.simibubi.create.content.contraptions.render.OrientedContraptionVisual;
import com.simibubi.create.content.equipment.blueprint.BlueprintRenderer;
import com.simibubi.create.content.equipment.potatoCannon.PotatoProjectileRenderer;
import com.simibubi.create.content.logistics.box.PackageRenderer;
import com.simibubi.create.content.logistics.box.PackageVisual;
import com.simibubi.create.content.logistics.depot.EjectorItemEntityRenderer;
import com.simibubi.create.content.trains.entity.CarriageContraptionEntityRenderer;
import com.simibubi.create.content.trains.entity.CarriageContraptionVisual;

import dev.engine_room.flywheel.lib.visualization.SimpleEntityVisualizer;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;

public class AllEntityRenders {
	private static <T extends Entity, P extends T> void visual(
		EntityType<P> type,
		EntityRendererProvider<T> rendererFactory,
		SimpleEntityVisualizer.Factory<P> visualizerFactory
	) {
		render(type, rendererFactory);
		SimpleEntityVisualizer.builder(type).factory(visualizerFactory).skipVanillaRender(blockEntity -> false).apply();
	}

	public static <T extends Entity> void render(EntityType<? extends T> type, EntityRendererProvider<T> factory) {
		Registry.register(BuiltInClientRegistries.ENTITY_RENDERER, BuiltInRegistries.ENTITY_TYPE.getKey(type), factory);
	}

	public static void register() {
		render(AllEntityTypes.EJECTOR_ITEM.get(), EjectorItemEntityRenderer::new);
		visual(
			AllEntityTypes.ORIENTED_CONTRAPTION.get(),
			OrientedContraptionEntityRenderer::new,
			OrientedContraptionVisual::new
		);
		visual(
			AllEntityTypes.CONTROLLED_CONTRAPTION.get(),
			ControlledContraptionEntityRenderer::new,
			ControlledContraptionVisual::new
		);
		visual(
			AllEntityTypes.CARRIAGE_CONTRAPTION.get(),
			CarriageContraptionEntityRenderer::new,
			CarriageContraptionVisual::new
		);
		render(AllEntityTypes.SUPER_GLUE.get(), SuperGlueRenderer::new);
		visual(AllEntityTypes.GANTRY_CONTRAPTION.get(), ContraptionEntityRenderer::new, ContraptionVisual::new);
		render(AllEntityTypes.SEAT.get(), SeatRenderer::new);
		render(AllEntityTypes.POTATO_PROJECTILE.get(), PotatoProjectileRenderer::new);
		visual(AllEntityTypes.PACKAGE.get(), PackageRenderer::new, PackageVisual::new);
		render(AllEntityTypes.CRAFTING_BLUEPRINT.get(), BlueprintRenderer::new);
	}
}
