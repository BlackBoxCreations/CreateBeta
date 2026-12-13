package com.simibubi.create.infrastructure.command;

import java.util.List;

import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

import com.google.common.collect.Lists;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.Dynamic2CommandExceptionType;
import com.mojang.logging.LogUtils;
import com.simibubi.create.content.contraptions.glue.SuperGlueEntity;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.Clearable;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.commands.CommandPermissionLevels;

/**
 * Like vanilla's clone, but it brings the super glue along. With {@code skipBlocks} it only copies the glue.
 */
public class CloneCommand {
	private static final Logger LOGGER = LogUtils.getLogger();
	private static final Dynamic2CommandExceptionType CLONE_TOO_BIG_EXCEPTION = new Dynamic2CommandExceptionType(
		(limit, count) -> Component.translatable("commands.clone.toobig", limit, count)
	);

	public static ArgumentBuilder<CommandSourceStack, ?> register() {
		return Commands.literal("clone").requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS))
			.then(Commands.argument("begin", BlockPosArgument.blockPos())
				.then(Commands.argument("end", BlockPosArgument.blockPos())
					.then(Commands.argument("destination", BlockPosArgument.blockPos())
						.then(Commands.literal("skipBlocks").executes(ctx -> doClone(
							ctx.getSource(),
							BlockPosArgument.getLoadedBlockPos(ctx, "begin"),
							BlockPosArgument.getLoadedBlockPos(ctx, "end"),
							BlockPosArgument.getLoadedBlockPos(ctx, "destination"),
							false
						))).executes(ctx -> doClone(
							ctx.getSource(),
							BlockPosArgument.getLoadedBlockPos(ctx, "begin"),
							BlockPosArgument.getLoadedBlockPos(ctx, "end"),
							BlockPosArgument.getLoadedBlockPos(ctx, "destination"),
							true
						))))).executes(ctx -> {
				ctx.getSource().sendSuccess(
					() -> Component.literal(
						"Clones all blocks as well as super glue from the specified area to the target destination"),
					true
				);
				return Command.SINGLE_SUCCESS;
			});
	}

	private static int doClone(
		CommandSourceStack source,
		BlockPos begin,
		BlockPos end,
		BlockPos destination,
		boolean cloneBlocks
	) throws CommandSyntaxException {
		BoundingBox sourceArea = BoundingBox.fromCorners(begin, end);
		BlockPos destinationEnd = destination.offset(sourceArea.getLength());
		BoundingBox destinationArea = BoundingBox.fromCorners(destination, destinationEnd);

		ServerLevel world = source.getLevel();
		int volume = sourceArea.getXSpan() * sourceArea.getYSpan() * sourceArea.getZSpan();
		int limit = world.getGameRules().get(GameRules.MAX_BLOCK_MODIFICATIONS);
		if (volume > limit) {
			throw CLONE_TOO_BIG_EXCEPTION.create(limit, volume);
		}
		if (!world.hasChunksAt(begin, end) || !world.hasChunksAt(destination, destinationEnd)) {
			throw BlockPosArgument.ERROR_NOT_LOADED.create();
		}

		BlockPos diffToTarget = new BlockPos(
			destinationArea.minX() - sourceArea.minX(),
			destinationArea.minY() - sourceArea.minY(),
			destinationArea.minZ() - sourceArea.minZ()
		);

		int blockPastes = cloneBlocks ? cloneBlocks(sourceArea, world, diffToTarget) : 0;
		int gluePastes = cloneGlue(sourceArea, world, diffToTarget);

		if (cloneBlocks) {
			source.sendSuccess(() -> Component.literal("Successfully cloned " + blockPastes + " Blocks"), true);
		}
		source.sendSuccess(() -> Component.literal("Successfully applied glue " + gluePastes + " times"), true);
		return blockPastes + gluePastes;
	}

	private static int cloneGlue(BoundingBox sourceArea, ServerLevel world, BlockPos diffToTarget) {
		int gluePastes = 0;
		AABB bb = new AABB(
			sourceArea.minX(),
			sourceArea.minY(),
			sourceArea.minZ(),
			sourceArea.maxX() + 1,
			sourceArea.maxY() + 1,
			sourceArea.maxZ() + 1
		);
		for (SuperGlueEntity glue : SuperGlueEntity.collectCropped(world, bb)) {
			glue.setPos(glue.position().add(Vec3.atLowerCornerOf(diffToTarget)));
			world.addFreshEntity(glue);
			gluePastes++;
		}
		return gluePastes;
	}

	private record CopiedBlock(BlockPos pos, BlockState state, @Nullable CompoundTag tag, @Nullable DataComponentMap components) {
	}

	private static int cloneBlocks(BoundingBox sourceArea, ServerLevel world, BlockPos diffToTarget) {
		int blockPastes = 0;
		List<CopiedBlock> blocks = Lists.newArrayList();
		List<CopiedBlock> blockEntities = Lists.newArrayList();

		try (ProblemReporter.ScopedCollector reporter = new ProblemReporter.ScopedCollector(LOGGER)) {
			for (int z = sourceArea.minZ(); z <= sourceArea.maxZ(); ++z) {
				for (int y = sourceArea.minY(); y <= sourceArea.maxY(); ++y) {
					for (int x = sourceArea.minX(); x <= sourceArea.maxX(); ++x) {
						BlockPos currentPos = new BlockPos(x, y, z);
						BlockPos newPos = currentPos.offset(diffToTarget);
						BlockState state = world.getBlockState(currentPos);
						BlockEntity be = world.getBlockEntity(currentPos);
						if (be != null) {
							TagValueOutput output = TagValueOutput.createWithContext(
								reporter.forChild(be.problemPath()),
								world.registryAccess()
							);
							be.saveCustomOnly(output);
							blockEntities.add(new CopiedBlock(newPos, state, output.buildResult(), be.components()));
						} else {
							blocks.add(new CopiedBlock(newPos, state, null, null));
						}
					}
				}
			}

			List<CopiedBlock> allBlocks = Lists.newArrayList();
			allBlocks.addAll(blocks);
			allBlocks.addAll(blockEntities);

			List<CopiedBlock> reverse = Lists.reverse(allBlocks);
			for (CopiedBlock info : reverse) {
				if (world.getBlockEntity(info.pos()) instanceof Clearable clearable) {
					clearable.clearContent();
				}
				world.setBlock(info.pos(), Blocks.BARRIER.defaultBlockState(), Block.UPDATE_CLIENTS);
			}

			for (CopiedBlock info : allBlocks) {
				if (world.setBlock(info.pos(), info.state(), Block.UPDATE_CLIENTS)) {
					blockPastes++;
				}
			}

			for (CopiedBlock info : blockEntities) {
				BlockEntity be = world.getBlockEntity(info.pos());
				if (be != null && info.tag() != null) {
					be.loadCustomOnly(TagValueInput.create(
						reporter.forChild(be.problemPath()),
						world.registryAccess(),
						info.tag()
					));
					be.setComponents(info.components());
					be.setChanged();
				}
				world.setBlock(info.pos(), info.state(), Block.UPDATE_CLIENTS);
			}

			for (CopiedBlock info : reverse) {
				world.updateNeighborsAt(info.pos(), info.state().getBlock(), null);
			}
		}

		world.getBlockTicks().copyAreaFrom(world.getBlockTicks(), sourceArea, diffToTarget);
		return blockPastes;
	}
}
