package dev.engine_room.flywheel.lib.model.baked;

import java.util.Arrays;

import org.jetbrains.annotations.UnknownNullability;

import com.google.common.collect.ImmutableList;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;

import dev.engine_room.flywheel.api.material.Material;
import dev.engine_room.flywheel.api.model.Mesh;
import dev.engine_room.flywheel.api.model.Model;

class MeshEmitter {
	private static final int INITIAL_CAPACITY = 1;

	private final ByteBufferBuilderStack byteBufferBuilderStack;

	private Material @UnknownNullability [] materials = new Material[INITIAL_CAPACITY];
	private BufferBuilder @UnknownNullability [] bufferBuilders = new BufferBuilder[INITIAL_CAPACITY];

	private int numBufferBuildersPopulated;

	private int currentIndex;

	MeshEmitter(ByteBufferBuilderStack byteBufferBuilderStack) {
		this.byteBufferBuilderStack = byteBufferBuilderStack;
	}

	public void prepareForBlock() {
		currentIndex = 0;
	}

	public void end(ImmutableList.Builder<Model.ConfiguredMesh> out) {
		for (int index = 0; index < numBufferBuildersPopulated; index++) {
			var renderedBuffer = bufferBuilders[index].build();

			if (renderedBuffer != null) {
				Material material = materials[index];
				Mesh mesh = MeshHelper.blockVerticesToMesh(
					renderedBuffer,
					"source=ModelBuilder" + ",material=" + material
				);
				out.add(new Model.ConfiguredMesh(material, mesh));
				renderedBuffer.close();
			}
		}

		Arrays.fill(bufferBuilders, 0, numBufferBuildersPopulated, null);
		Arrays.fill(materials, 0, numBufferBuildersPopulated, null);

		currentIndex = 0;
		numBufferBuildersPopulated = 0;
	}

	public BufferBuilder getBuffer(Material material) {
		while (currentIndex < numBufferBuildersPopulated) {
			if (material.equals(materials[currentIndex])) {
				return bufferBuilders[currentIndex];
			}
			++currentIndex;
		}

		if (currentIndex >= materials.length) {
			resize(materials.length * 2);
		}

		ByteBufferBuilder byteBufferBuilder = byteBufferBuilderStack.nextOrCreate();

		BufferBuilder bufferBuilder = new BufferBuilder(
			byteBufferBuilder,
			PrimitiveTopology.QUADS,
			DefaultVertexFormat.ENTITY
		);

		materials[currentIndex] = material;
		bufferBuilders[currentIndex] = bufferBuilder;

		++numBufferBuildersPopulated;

		return bufferBuilder;
	}

	private void resize(int capacity) {
		BufferBuilder[] newBufferBuilders = new BufferBuilder[capacity];
		Material[] newMaterials = new Material[capacity];

		System.arraycopy(bufferBuilders, 0, newBufferBuilders, 0, numBufferBuildersPopulated);
		System.arraycopy(materials, 0, newMaterials, 0, numBufferBuildersPopulated);

		bufferBuilders = newBufferBuilders;
		materials = newMaterials;
	}
}