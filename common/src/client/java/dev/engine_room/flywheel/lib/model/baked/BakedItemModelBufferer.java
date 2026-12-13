package dev.engine_room.flywheel.lib.model.baked;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.renderpearl.api.pipeline.BlendFunction;

import dev.engine_room.flywheel.api.material.Material;
import dev.engine_room.flywheel.api.material.Transparency;
import dev.engine_room.flywheel.api.model.Mesh;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class BakedItemModelBufferer {
	static final Map<BlendFunction, Transparency> TRANSPARENCY = Map.of(
		BlendFunction.ADDITIVE,
		Transparency.ADDITIVE,
		BlendFunction.LIGHTNING,
		Transparency.LIGHTNING,
		BlendFunction.GLINT,
		Transparency.GLINT,
		BlendFunction.TRANSLUCENT,
		Transparency.TRANSLUCENT
	);
	static final List<RenderType> CHUNK_LAYERS = List.of(
		Sheets.cutoutBlockItemSheet(),
		Sheets.translucentItemSheet(),
		RenderTypes.glint(),
		RenderTypes.glintTranslucent(),
		RenderTypes.entityGlint()
	);

	public static void bufferItemStack(
		ItemStack stack,
		BlockAndTintGetter level,
		ItemDisplayContext displayContext,
		ResultConsumer resultConsumer,
		MeshResultConsumer meshResultConsumer
	) {
	}

	public interface ResultConsumer {
		void accept(RenderType renderType, boolean shaded, MeshData data);
	}

	public interface MeshResultConsumer {
		void accept(RenderType renderType, Material material, Mesh mesh, boolean translucent);
	}

	private static final ThreadLocal<ThreadLocalObjects> THREAD_LOCAL_OBJECTS = ThreadLocal.withInitial(
		ThreadLocalObjects::new);

	public static Map<RenderType, Integer> getChunkLayers() {
		return THREAD_LOCAL_OBJECTS.get().chunkLayers;
	}

	private static class ThreadLocalObjects {
		public final PoseStack identityPoseStack = new PoseStack();
		public final ItemStackRenderState state = new ItemStackRenderState();
		public final Map<RenderType, Material> materials = new HashMap<>();
		public final Map<RenderType, Integer> chunkLayers = new HashMap<>();
		public final List<ItemMeshEmitter> emitters = new ArrayList<>();

		{
			Minecraft mc = Minecraft.getInstance();
			for (int i = 0, size = CHUNK_LAYERS.size(); i < size; i++) {
				RenderType renderType = CHUNK_LAYERS.get(i);
				chunkLayers.put(renderType, i);
				emitters.add(new ItemMeshEmitter(renderType));
			}
		}
	}

}
