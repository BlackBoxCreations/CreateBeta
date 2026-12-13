package dev.engine_room.flywheel.backend;

import java.util.List;

import org.jetbrains.annotations.Unmodifiable;

import dev.engine_room.flywheel.api.material.CutoutShader;
import dev.engine_room.flywheel.api.material.FogShader;
import dev.engine_room.flywheel.backend.compile.FlwPrograms;
import dev.engine_room.flywheel.backend.compile.PipelineCompiler;
import dev.engine_room.flywheel.lib.material.CutoutShaders;
import dev.engine_room.flywheel.lib.material.FogShaders;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectList;
import net.minecraft.resources.Identifier;

/**
 * Numbers the fog and cutout shader sources for the uber shaders. Flywheel's own sources are numbered up front in a
 * fixed order, so the generated shader text is the same every session and placing a block never forces a relink.
 */
public final class MaterialShaderIndices {
	private static final Index fogSources = new Index();
	private static final Index cutoutSources = new Index();

	static {
		for (FogShader fog : List.of(FogShaders.NONE, FogShaders.LINEAR, FogShaders.LINEAR_FADE)) {
			fogSources.add(fog.source());
		}
		for (CutoutShader cutout : List.of(CutoutShaders.OFF, CutoutShaders.EPSILON, CutoutShaders.ONE_TENTH, CutoutShaders.HALF)) {
			cutoutSources.add(cutout.source());
		}
	}

	private MaterialShaderIndices() {
	}

	public static Index fogSources() {
		return fogSources;
	}

	public static Index cutoutSources() {
		return cutoutSources;
	}

	public static int fogIndex(FogShader fogShader) {
		return fogSources().index(fogShader.source());
	}

	public static int cutoutIndex(CutoutShader cutoutShader) {
		return cutoutSources().index(cutoutShader.source());
	}

	public static class Index {
		private final Object2IntMap<Identifier> sources2Index;
		private final ObjectList<Identifier> sources;

		private Index() {
			sources2Index = new Object2IntOpenHashMap<>();
			sources2Index.defaultReturnValue(-1);
			sources = new ObjectArrayList<>();
		}

		public Identifier get(int index) {
			return sources.get(index);
		}

		public int index(Identifier source) {
			var out = sources2Index.getInt(source);

			if (out == -1) {
				add(source);
				FlwPrograms.LOGGER.debug("New material shader source {}, relinking every pipeline program", source);
				PipelineCompiler.deleteAll();
				return sources2Index.getInt(source);
			}

			return out;
		}

		@Unmodifiable
		public List<Identifier> all() {
			return sources;
		}

		private void add(Identifier source) {
			if (sources2Index.putIfAbsent(source, sources.size()) == -1) {
				sources.add(source);
			}
		}
	}
}
