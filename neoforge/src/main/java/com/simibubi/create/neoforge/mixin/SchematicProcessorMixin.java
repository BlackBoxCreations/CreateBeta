package com.simibubi.create.neoforge.mixin;

import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;

import com.simibubi.create.content.schematics.SchematicProcessor;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

/**
 * Filters a schematic's entities through NeoForge's processor hook.
 */
@Mixin(SchematicProcessor.class)
public abstract class SchematicProcessorMixin implements StructureProcessor {
	@Override
	public StructureTemplate.@Nullable StructureEntityInfo processEntity(
		LevelReader level,
		BlockPos seedPos,
		StructureTemplate.StructureEntityInfo originalEntityInfo,
		StructureTemplate.StructureEntityInfo processedEntityInfo,
		StructurePlaceSettings settings,
		StructureTemplate template
	) {
		if (level instanceof Level world && ((SchematicProcessor) (Object) this).skip(world, processedEntityInfo)) {
			return null;
		}
		return processedEntityInfo;
	}
}
