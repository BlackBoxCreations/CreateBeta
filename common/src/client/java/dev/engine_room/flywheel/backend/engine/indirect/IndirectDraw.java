package dev.engine_room.flywheel.backend.engine.indirect;

import org.lwjgl.system.MemoryUtil;

import dev.engine_room.flywheel.api.material.Material;
import dev.engine_room.flywheel.backend.engine.AbstractDraw;
import dev.engine_room.flywheel.backend.engine.GpuTextureManager;
import dev.engine_room.flywheel.backend.engine.MaterialEncoder;
import dev.engine_room.flywheel.backend.engine.MeshPool;
import dev.engine_room.flywheel.backend.engine.embed.EmbeddedEnvironment;

public class IndirectDraw implements AbstractDraw {
	private final IndirectInstancer<?> instancer;
	private final GpuTextureManager textureManager;
	private final Material material;
	private final MeshPool.PooledMesh mesh;
	private final int bias;
	private final int indexOfMeshInModel;

	private final int packedFogAndCutout;
	private final int packedMaterialProperties;
	private boolean deleted;

	public IndirectDraw(
		IndirectInstancer<?> instancer,
		GpuTextureManager textureManager,
		Material material,
		MeshPool.PooledMesh mesh,
		int bias,
		int indexOfMeshInModel
	) {
		this.instancer = instancer;
		this.textureManager = textureManager;
		this.material = material;
		this.mesh = mesh;
		this.bias = bias;
		this.indexOfMeshInModel = indexOfMeshInModel;

		mesh.acquire();
		textureManager.add(material);

		packedFogAndCutout = MaterialEncoder.packUberShader(material);
		packedMaterialProperties = MaterialEncoder.packProperties(material);
	}

	public boolean deleted() {
		return deleted;
	}

	@Override
	public Material material() {
		return material;
	}

	public boolean isEmbedded() {
		return instancer.environment instanceof EmbeddedEnvironment;
	}

	public MeshPool.PooledMesh mesh() {
		return mesh;
	}

	public int bias() {
		return bias;
	}

	public int indexOfMeshInModel() {
		return indexOfMeshInModel;
	}

	public void write(long ptr) {
		MemoryUtil.memPutInt(ptr, mesh.indexCount());
		MemoryUtil.memPutInt(ptr + 4, 0);
		MemoryUtil.memPutInt(ptr + 8, mesh.firstIndex());
		MemoryUtil.memPutInt(ptr + 12, mesh.baseVertex());
		MemoryUtil.memPutInt(ptr + 16, instancer.baseInstance());

		MemoryUtil.memPutInt(ptr + 20, instancer.modelIndex());

		MemoryUtil.memPutInt(ptr + 24, instancer.environment.matrixIndex());

		MemoryUtil.memPutInt(ptr + 28, packedFogAndCutout);
		MemoryUtil.memPutInt(ptr + 32, packedMaterialProperties);
	}

	public void writeWithOverrides(long ptr, int instanceIndex, Material materialOverride) {
		MemoryUtil.memPutInt(ptr, mesh.indexCount());
		MemoryUtil.memPutInt(ptr + 4, 1);
		MemoryUtil.memPutInt(ptr + 8, mesh.firstIndex());
		MemoryUtil.memPutInt(ptr + 12, mesh.baseVertex());
		MemoryUtil.memPutInt(ptr + 16, instancer.local2GlobalInstanceIndex(instanceIndex));

		MemoryUtil.memPutInt(ptr + 20, instancer.modelIndex());

		MemoryUtil.memPutInt(ptr + 24, instancer.environment.matrixIndex());

		MemoryUtil.memPutInt(ptr + 28, MaterialEncoder.packUberShader(materialOverride));
		MemoryUtil.memPutInt(ptr + 32, MaterialEncoder.packProperties(materialOverride));
	}

	public void delete() {
		if (deleted) {
			return;
		}

		mesh.release();
		textureManager.remove(material);

		deleted = true;
	}
}
