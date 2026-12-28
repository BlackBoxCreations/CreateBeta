package dev.engine_room.flywheel.api.backend;

import org.joml.Matrix4fc;

import dev.engine_room.flywheel.api.visualization.VisualizationManager;
import net.minecraft.client.renderer.state.level.LevelRenderState;

public interface RenderContext {
	LevelRenderState levelRenderState();

	Matrix4fc projection();

	Matrix4fc viewProjection();

	float partialTick();

	VisualizationManager visualizationManager();

	boolean useClassicTransparency();
}
