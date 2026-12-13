package com.simibubi.create.content.fluids.tank;

import java.util.List;

import com.simibubi.create.AllCTBehaviours;
import com.simibubi.create.api.connectivity.ConnectivityHandler;
import com.simibubi.create.foundation.block.connected.CTModel;
import com.simibubi.create.foundation.block.connected.ConnectedTextureBehaviour;
import com.simibubi.create.foundation.model.SimpleModelPart;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.createmod.catnip.data.Iterate;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.geometry.QuadCollection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;

public class FluidTankModel extends CTModel {
	public FluidTankModel(BlockState state, UnbakedRoot unbaked, ConnectedTextureBehaviour behaviour) {
		super(state, unbaked, behaviour);
	}

	public static FluidTankModel standard(BlockState state, UnbakedRoot unbaked) {
		return new FluidTankModel(state, unbaked, AllCTBehaviours.FLUID_TANK);
	}

	public static FluidTankModel creative(BlockState state, UnbakedRoot unbaked) {
		return new FluidTankModel(state, unbaked, AllCTBehaviours.CREATIVE_FLUID_TANK);
	}

	@Override
	public void addPartsWithInfo(
		BlockAndTintGetter world,
		BlockPos pos,
		BlockState state,
		RandomSource random,
		List<BlockStateModelPart> parts
	) {
		int[] indices = createCTData(world, pos, state);
		boolean[] culls = createCullData(world, pos);
		List<BlockStateModelPart> modelParts = new ObjectArrayList<>();
		model.collectParts(random, modelParts);
		for (BlockStateModelPart part : modelParts) {
			QuadCollection.Builder builder = new QuadCollection.Builder();
			for (BakedQuad quad : part.getQuads(null)) {
				builder.addUnculledFace(replaceQuad(state, random, indices[quad.direction().get3DDataValue()], quad));
			}
			for (Direction direction : Iterate.directions) {
				int i = direction.get2DDataValue();
				if (i != -1 && culls[i]) {
					continue;
				}
				for (BakedQuad quad : part.getQuads(direction)) {
					builder.addCulledFace(
						direction,
						replaceQuad(state, random, indices[quad.direction().get3DDataValue()], quad)
					);
				}
			}
			parts.add(new SimpleModelPart(builder.build(), part.useAmbientOcclusion(), part.particleMaterial()));
		}
	}

	protected boolean[] createCullData(BlockAndTintGetter world, BlockPos pos) {
		boolean[] culledFaces = new boolean[4];
		for (Direction face : Iterate.horizontalDirections) {
			culledFaces[face.get2DDataValue()] = ConnectivityHandler.isConnected(world, pos, pos.relative(face));
		}
		return culledFaces;
	}
}
