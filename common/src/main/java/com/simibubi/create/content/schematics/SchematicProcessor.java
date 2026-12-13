package com.simibubi.create.content.schematics;

import org.jspecify.annotations.Nullable;

import com.mojang.serialization.MapCodec;
import com.simibubi.create.foundation.blockEntity.EntityControlStructureProcessor;

import net.createmod.catnip.nbt.NBTProcessors;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;

public class SchematicProcessor implements StructureProcessor, EntityControlStructureProcessor {
	public static final SchematicProcessor INSTANCE = new SchematicProcessor();
	public static final MapCodec<SchematicProcessor> MAP_CODEC = MapCodec.unit(() -> INSTANCE);

	private SchematicProcessor() {
	}

	@Nullable
	@Override
	public StructureBlockInfo processBlock(
		LevelReader level,
		BlockPos targetPosition,
		BlockPos referencePos,
		BlockPos templateRelativePos,
		StructureBlockInfo info,
		StructurePlaceSettings settings
	) {
		if (info.nbt() != null && info.state().hasBlockEntity()) {
			BlockEntity be = ((EntityBlock) info.state().getBlock()).newBlockEntity(info.pos(), info.state());
			if (be != null) {
				CompoundTag nbt = NBTProcessors.process(info.state(), be, info.nbt(), false);
				if (nbt != info.nbt()) {
					return new StructureBlockInfo(info.pos(), info.state(), nbt);
				}
			}
		}
		return info;
	}

	@Override
	/**
	 * Leaves out entities that can't be made, and the ones only operators may place with data, as a printed
	 * schematic would otherwise let anyone spawn them.
	 */
	public boolean skip(Level world, StructureTemplate.StructureEntityInfo info) {
		return info.nbt.read("id", EntityType.CODEC)
			.map(type -> type.onlyOpCanSetNbt() || type.create(world, EntitySpawnReason.LOAD) == null).orElse(true);
	}

	@Override
	public MapCodec<SchematicProcessor> codec() {
		return MAP_CODEC;
	}
}
