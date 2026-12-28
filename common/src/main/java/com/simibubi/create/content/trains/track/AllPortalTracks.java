package com.simibubi.create.content.trains.track;

import com.simibubi.create.Create;
import com.simibubi.create.api.contraption.train.PortalTrackProvider;
import com.simibubi.create.content.contraptions.glue.SuperGlueEntity;

import net.createmod.catnip.math.BlockFace;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Portal;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.AABB;

public class AllPortalTracks {
	public static void tryRegisterIntegration(Identifier id, PortalTrackProvider provider) {
		if (BuiltInRegistries.BLOCK.containsKey(id)) {
			Block block = BuiltInRegistries.BLOCK.getValue(id);
			PortalTrackProvider.REGISTRY.register(block, provider);
		} else {
			Create.LOGGER.warn("Portal for integration wasn't found: {}. Compat outdated?", id);
		}
	}

	private static void tryRegisterSimpleInteraction(Identifier portalBlockId, Identifier dimensionId) {
		ResourceKey<Level> levelKey = ResourceKey.create(Registries.DIMENSION, dimensionId);
		tryRegisterSimpleInteraction(portalBlockId, levelKey);
	}

	private static void tryRegisterSimpleInteraction(Identifier portalBlockId, ResourceKey<Level> levelKey) {
		tryRegisterSimpleInteraction(BuiltInRegistries.BLOCK.getValue(portalBlockId), levelKey);
	}

	private static void tryRegisterSimpleInteraction(Block portalBlock, ResourceKey<Level> levelKey) {
		PortalTrackProvider p = (level, face) -> PortalTrackProvider.fromPortal(
			level,
			face,
			Level.OVERWORLD,
			levelKey,
			(Portal) portalBlock
		);
		PortalTrackProvider.REGISTRY.register(portalBlock, p);
	}

	public static void register() {
		tryRegisterSimpleInteraction(Blocks.NETHER_PORTAL, Level.NETHER);

	}

	public static PortalTrackProvider.Exit fromPortal(
		ServerLevel level,
		BlockFace inboundTrack,
		ResourceKey<Level> firstDimension,
		ResourceKey<Level> secondDimension,
		Portal portal
	) {
		ResourceKey<Level> resourceKey = level.dimension() == secondDimension ? firstDimension : secondDimension;

		MinecraftServer minecraftServer = level.getServer();
		ServerLevel otherLevel = minecraftServer.getLevel(resourceKey);

		if (otherLevel == null) {
			return null;
		}

		BlockPos portalPos = inboundTrack.getConnectedPos();
		BlockState portalState = level.getBlockState(portalPos);

		SuperGlueEntity probe = new SuperGlueEntity(level, new AABB(portalPos));
		probe.setYRot(inboundTrack.getFace().toYRot());

		TeleportTransition dimensiontransition = portal.getPortalDestination(level, probe, probe.blockPosition());
		if (dimensiontransition == null) {
			return null;
		}

		if (!level.isAllowedToEnterPortal(dimensiontransition.newLevel())) {
			return null;
		}

		BlockPos otherPortalPos = BlockPos.containing(dimensiontransition.position());
		BlockState otherPortalState = otherLevel.getBlockState(otherPortalPos);
		if (!otherPortalState.is(portalState.getBlock())) {
			return null;
		}

		Direction targetDirection = inboundTrack.getFace();
		if (targetDirection.getAxis() == otherPortalState.getValue(BlockStateProperties.HORIZONTAL_AXIS)) {
			targetDirection = targetDirection.getClockWise();
		}
		BlockPos otherPos = otherPortalPos.relative(targetDirection);
		return new PortalTrackProvider.Exit(otherLevel, new BlockFace(otherPos, targetDirection.getOpposite()));
	}
}
