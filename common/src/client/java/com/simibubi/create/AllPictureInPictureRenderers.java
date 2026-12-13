package com.simibubi.create;

import java.util.function.Supplier;

import com.simibubi.create.foundation.gui.render.BasinBlazeBurnerRenderState;
import com.simibubi.create.foundation.gui.render.BasinBlazeBurnerRenderer;
import com.simibubi.create.foundation.gui.render.BlazeBurnerElementRenderer;
import com.simibubi.create.foundation.gui.render.BlazeBurnerRenderState;
import com.simibubi.create.foundation.gui.render.CrafterRenderState;
import com.simibubi.create.foundation.gui.render.CrafterRenderer;
import com.simibubi.create.foundation.gui.render.CrushWheelRenderState;
import com.simibubi.create.foundation.gui.render.CrushWheelRenderer;
import com.simibubi.create.foundation.gui.render.DeployerRenderState;
import com.simibubi.create.foundation.gui.render.DeployerRenderer;
import com.simibubi.create.foundation.gui.render.DrainRenderState;
import com.simibubi.create.foundation.gui.render.DrainRenderer;
import com.simibubi.create.foundation.gui.render.FanRenderState;
import com.simibubi.create.foundation.gui.render.FanRenderer;
import com.simibubi.create.foundation.gui.render.ManualBlockRenderState;
import com.simibubi.create.foundation.gui.render.ManualBlockRenderer;
import com.simibubi.create.foundation.gui.render.MillstoneRenderState;
import com.simibubi.create.foundation.gui.render.MillstoneRenderer;
import com.simibubi.create.foundation.gui.render.MixingBasinRenderState;
import com.simibubi.create.foundation.gui.render.MixingBasinRenderer;
import com.simibubi.create.foundation.gui.render.PressBasinRenderState;
import com.simibubi.create.foundation.gui.render.PressBasinRenderer;
import com.simibubi.create.foundation.gui.render.PressRenderState;
import com.simibubi.create.foundation.gui.render.PressRenderer;
import com.simibubi.create.foundation.gui.render.SandPaperRenderState;
import com.simibubi.create.foundation.gui.render.SandPaperRenderer;
import com.simibubi.create.foundation.gui.render.SawRenderState;
import com.simibubi.create.foundation.gui.render.SawRenderer;
import com.simibubi.create.foundation.gui.render.SpoutRenderState;
import com.simibubi.create.foundation.gui.render.SpoutRenderer;

import net.createmod.catnip.gui.render.BlockTransformElementRenderer;
import net.createmod.catnip.gui.render.BlockTransformRenderState;
import net.createmod.catnip.gui.render.EntityBlockRenderState;
import net.createmod.catnip.gui.render.EntityBlockRenderer;
import net.createmod.catnip.gui.render.ItemTransformElementRenderer;
import net.createmod.catnip.gui.render.ItemTransformRenderState;
import net.createmod.catnip.gui.render.PartialElementRenderer;
import net.createmod.catnip.gui.render.PartialRenderState;
import net.createmod.ponder.foundation.render.SceneRenderState;
import net.createmod.ponder.foundation.render.SceneRenderer;
import net.createmod.ponder.foundation.render.TitleTextRenderState;
import net.createmod.ponder.foundation.render.TitleTextRenderer;
import net.minecraft.client.gui.render.pip.PictureInPictureRenderer;
import net.minecraft.client.renderer.state.gui.pip.PictureInPictureRenderState;

/**
 * The renderers Create draws its GUI scenes with, such as the ponder scenes and the machines in recipe views.
 */
public class AllPictureInPictureRenderers {
	public static void register(Registrar registrar) {
		registrar.register(ItemTransformRenderState.class, ItemTransformElementRenderer::new);
		registrar.register(BlockTransformRenderState.class, BlockTransformElementRenderer::new);
		registrar.register(EntityBlockRenderState.class, EntityBlockRenderer::new);
		registrar.register(PartialRenderState.class, PartialElementRenderer::new);
		registrar.register(BlazeBurnerRenderState.class, BlazeBurnerElementRenderer::new);
		registrar.register(PressBasinRenderState.class, PressBasinRenderer::new);
		registrar.register(PressRenderState.class, PressRenderer::new);
		registrar.register(MixingBasinRenderState.class, MixingBasinRenderer::new);
		registrar.register(BasinBlazeBurnerRenderState.class, BasinBlazeBurnerRenderer::new);
		registrar.register(MillstoneRenderState.class, MillstoneRenderer::new);
		registrar.register(SawRenderState.class, SawRenderer::new);
		registrar.register(CrushWheelRenderState.class, CrushWheelRenderer::new);
		registrar.register(DeployerRenderState.class, DeployerRenderer::new);
		registrar.register(ManualBlockRenderState.class, ManualBlockRenderer::new);
		registrar.register(SpoutRenderState.class, SpoutRenderer::new);
		registrar.register(CrafterRenderState.class, CrafterRenderer::new);
		registrar.register(DrainRenderState.class, DrainRenderer::new);
		registrar.register(SandPaperRenderState.class, SandPaperRenderer::new);
		registrar.register(TitleTextRenderState.class, TitleTextRenderer::new);
		registrar.register(SceneRenderState.class, SceneRenderer::new);
		registrar.register(FanRenderState.class, FanRenderer::new);
	}

	public interface Registrar {
		<T extends PictureInPictureRenderState> void register(
			Class<T> stateClass,
			Supplier<? extends PictureInPictureRenderer<T>> factory
		);
	}
}
