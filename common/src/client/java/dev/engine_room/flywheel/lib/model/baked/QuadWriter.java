package dev.engine_room.flywheel.lib.model.baked;

import org.joml.Vector3fc;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.QuadInstance;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.model.geom.builders.UVPair;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.util.ARGB;

/**
 * Writes block and fluid quads at an offset. 26.4 dropped {@code VertexConsumer#putBlockBakedQuad}, so block
 * quads go through {@code putBakedQuad} with a translated pose, the same way vanilla's moving blocks do it.
 */
public final class QuadWriter {
	private final PoseStack poseStack = new PoseStack();

	public void putBlockQuad(VertexConsumer consumer, float x, float y, float z, BakedQuad quad, QuadInstance instance) {
		poseStack.setIdentity();
		poseStack.translate(x, y, z);
		consumer.putBakedQuad(poseStack.last(), quad, instance);
	}

	/**
	 * Fluid quads carry no material info, so they're written out vertex by vertex.
	 */
	public static void putFluidQuad(
		VertexConsumer consumer,
		float x,
		float y,
		float z,
		BakedQuad quad,
		int tintColor,
		int brightness,
		int lightCoords
	) {
		Vector3fc normal = quad.direction().getUnitVec3f();
		int color = ARGB.scaleRGB(tintColor, brightness);
		for (int vertex = 0; vertex < BakedQuad.VERTEX_COUNT; vertex++) {
			Vector3fc pos = quad.position(vertex);
			long packedUv = quad.packedUV(vertex);
			consumer.addVertex(
				pos.x() + x,
				pos.y() + y,
				pos.z() + z,
				color,
				UVPair.unpackU(packedUv),
				UVPair.unpackV(packedUv),
				OverlayTexture.NO_OVERLAY,
				lightCoords,
				normal.x(),
				normal.y(),
				normal.z()
			);
		}
	}
}
