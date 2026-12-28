package dev.engine_room.flywheel.backend.engine;

import java.util.Comparator;

import org.jspecify.annotations.Nullable;
import org.lwjgl.opengl.GL11;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.textures.FilterMode;
import com.mojang.renderpearl.api.textures.GpuSampler;
import com.mojang.renderpearl.backend.opengl.GlConst;
import com.mojang.renderpearl.backend.opengl.GlStateManager;

import dev.engine_room.flywheel.api.material.DepthTest;
import dev.engine_room.flywheel.api.material.Material;
import dev.engine_room.flywheel.api.material.Transparency;
import dev.engine_room.flywheel.api.material.WriteMask;
import dev.engine_room.flywheel.backend.Samplers;
import dev.engine_room.flywheel.backend.gl.GlStateTracker;
import net.minecraft.client.renderer.texture.TextureHandle;

public final class MaterialRenderState {
	public static final Comparator<Material> COMPARATOR = MaterialRenderState::compare;

	private MaterialRenderState() {
	}

	public static void setup(Material material) {
		GlStateManager gl = GlStateTracker.stateManager();
		setupTexture(material);
		setupBackfaceCulling(gl, material.backfaceCulling());
		setupPolygonOffset(gl, material.polygonOffset());
		setupDepthTest(gl, material.depthTest());
		setupTransparency(gl, material.transparency());
		setupWriteMask(gl, material.writeMask());
	}

	public static void setupOit(Material material) {
		GlStateManager gl = GlStateTracker.stateManager();
		setupTexture(material);
		setupBackfaceCulling(gl, material.backfaceCulling());
		setupPolygonOffset(gl, material.polygonOffset());
		setupDepthTest(gl, material.depthTest());
		gl._colorMask(material.writeMask().color());
	}

	private static void setupTexture(Material material) {
		TextureHandle texture = material.gpuTexture();
		GpuSampler textureSampler = texture.sampler();
		FilterMode filterMode = material.blur() ? FilterMode.LINEAR : FilterMode.NEAREST;
		GpuSampler sampler = RenderSystem.getSamplerCache().getSampler(
			textureSampler.getAddressModeU(),
			textureSampler.getAddressModeV(),
			filterMode,
			filterMode,
			material.mipmap()
		);
		TextureBinder.setupTexture(Samplers.DIFFUSE, texture.textureView(), sampler);
	}

	private static void setupBackfaceCulling(GlStateManager gl, boolean backfaceCulling) {
		if (backfaceCulling) {
			gl._enableCull();
		} else {
			gl._disableCull();
		}
	}

	private static void setupPolygonOffset(GlStateManager gl, boolean polygonOffset) {
		if (polygonOffset) {
			gl._polygonOffset(1.0F, 10.0F);
			gl._enablePolygonOffset();
		} else {
			gl._polygonOffset(0.0F, 0.0F);
			gl._disablePolygonOffset();
		}
	}

	private static void setupDepthTest(GlStateManager gl, DepthTest depthTest) {
		if (depthTest == DepthTest.OFF) {
			gl._disableDepthTest();
			return;
		}
		gl._enableDepthTest();
		gl._depthFunc(switch (depthTest) {
			case NEVER -> GL11.GL_NEVER;
			case LESS -> GL11.GL_LESS;
			case EQUAL -> GL11.GL_EQUAL;
			case LEQUAL -> GL11.GL_LEQUAL;
			case GREATER -> GL11.GL_GREATER;
			case NOTEQUAL -> GL11.GL_NOTEQUAL;
			case GEQUAL -> GL11.GL_GEQUAL;
			case ALWAYS, OFF -> GL11.GL_ALWAYS;
		});
	}

	private static void setupTransparency(GlStateManager gl, Transparency transparency) {
		switch (transparency) {
			case OPAQUE -> {
				gl._disableBlend(0);
			}
			case ADDITIVE -> {
				gl._enableBlend(0);
				gl._blendFuncSeparate(GlConst.GL_ONE, GlConst.GL_ONE, GlConst.GL_ONE, GlConst.GL_ONE);
			}
			case LIGHTNING -> {
				gl._enableBlend(0);
				gl._blendFuncSeparate(GlConst.GL_SRC_ALPHA, GlConst.GL_ONE, GlConst.GL_SRC_ALPHA, GlConst.GL_ONE);
			}
			case GLINT -> {
				gl._enableBlend(0);
				gl._blendFuncSeparate(GlConst.GL_SRC_COLOR, GlConst.GL_ONE, GlConst.GL_ZERO, GlConst.GL_ONE);
			}
			case CRUMBLING -> {
				gl._enableBlend(0);
				gl._blendFuncSeparate(GlConst.GL_DST_COLOR, GlConst.GL_SRC_COLOR, GlConst.GL_ONE, GlConst.GL_ZERO);
			}
			case TRANSLUCENT -> {
				gl._enableBlend(0);
				gl._blendFuncSeparate(
					GlConst.GL_SRC_ALPHA,
					GlConst.GL_ONE_MINUS_SRC_ALPHA,
					GlConst.GL_ONE,
					GlConst.GL_ONE_MINUS_SRC_ALPHA
				);
			}
		}
	}

	private static void setupWriteMask(GlStateManager gl, WriteMask mask) {
		gl._depthMask(mask.depth());
		gl._colorMask(mask.color());
	}

	public static boolean materialEquals(Material lhs, Material rhs) {
		if (lhs == rhs) {
			return true;
		}

		return lhs.blur() == rhs.blur()
			&& lhs.mipmap() == rhs.mipmap()
			&& lhs.backfaceCulling() == rhs.backfaceCulling()
			&& lhs.polygonOffset() == rhs.polygonOffset()
			&& lhs.depthTest() == rhs.depthTest()
			&& lhs.transparency() == rhs.transparency()
			&& lhs.writeMask() == rhs.writeMask()
			&& lhs.light().source().equals(rhs.light().source())
			&& lhs.texture().equals(rhs.texture())
			&& lhs.cutout().source().equals(rhs.cutout().source())
			&& lhs.shaders().fragmentSource().equals(rhs.shaders().fragmentSource())
			&& lhs.shaders().vertexSource().equals(rhs.shaders().vertexSource());
	}

	public static boolean materialIsAllNonNull(@Nullable Material material) {
		return material != null &&
			material.shaders() != null &&
			material.shaders().fragmentSource() != null &&
			material.shaders().vertexSource() != null &&
			material.fog() != null &&
			material.fog().source() != null &&
			material.cutout() != null &&
			material.cutout().source() != null &&
			material.light() != null &&
			material.light().source() != null &&
			material.texture() != null &&
			material.depthTest() != null &&
			material.transparency() != null &&
			material.writeMask() != null &&
			material.cardinalLightingMode() != null;
	}

	public static int compare(Material lhs, Material rhs) {
		if (lhs == rhs) {
			return 0;
		}

		int cmp;
		cmp = lhs.transparency().compareTo(rhs.transparency());
		if (cmp != 0) {
			return cmp;
		}
		cmp = lhs.light().source().compareTo(rhs.light().source());
		if (cmp != 0) {
			return cmp;
		}
		cmp = lhs.cutout().source().compareTo(rhs.cutout().source());
		if (cmp != 0) {
			return cmp;
		}
		cmp = lhs.shaders().fragmentSource().compareTo(rhs.shaders().fragmentSource());
		if (cmp != 0) {
			return cmp;
		}
		cmp = lhs.shaders().vertexSource().compareTo(rhs.shaders().vertexSource());
		if (cmp != 0) {
			return cmp;
		}
		cmp = lhs.texture().compareTo(rhs.texture());
		if (cmp != 0) {
			return cmp;
		}
		cmp = Boolean.compare(lhs.blur(), rhs.blur());
		if (cmp != 0) {
			return cmp;
		}
		cmp = Boolean.compare(lhs.mipmap(), rhs.mipmap());
		if (cmp != 0) {
			return cmp;
		}
		cmp = Boolean.compare(lhs.backfaceCulling(), rhs.backfaceCulling());
		if (cmp != 0) {
			return cmp;
		}
		cmp = Boolean.compare(lhs.polygonOffset(), rhs.polygonOffset());
		if (cmp != 0) {
			return cmp;
		}
		cmp = lhs.depthTest().compareTo(rhs.depthTest());
		if (cmp != 0) {
			return cmp;
		}
		cmp = lhs.writeMask().compareTo(rhs.writeMask());
		if (cmp != 0) {
			return cmp;
		}
		return 0;
	}
}
