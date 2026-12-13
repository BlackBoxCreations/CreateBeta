package com.simibubi.create.foundation.mixin;

import java.nio.file.Path;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.datafixers.DSL.TypeReference;
import com.mojang.datafixers.DataFixer;
import com.mojang.serialization.Dynamic;
import com.simibubi.create.AllSavedDataType;
import com.simibubi.create.Create;
import com.simibubi.create.datafix.LegacyCreateDataFix;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.level.storage.SavedDataStorage;

/**
 * Data fixes Create's saved data (trains carry contraption blocks and entities) on load. Vanilla only fixes saved
 * data that has a vanilla fix type, so this runs the fixer on the tag that came off disk unfixed.
 */
@Mixin(SavedDataStorage.class)
public class SavedDataFixMixin {
	@Shadow
	@Final
	private DataFixer fixerUpper;

	@WrapOperation(method = "readSavedData(Lnet/minecraft/world/level/saveddata/SavedDataType;)Lnet/minecraft/world/level/saveddata/SavedData;", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/storage/SavedDataStorage;readTagFromDisk(Ljava/nio/file/Path;Lnet/minecraft/util/datafix/DataFixTypes;I)Lnet/minecraft/nbt/CompoundTag;"))
	private CompoundTag fixCreateData(
		SavedDataStorage storage,
		Path dataFile,
		DataFixTypes type,
		int newVersion,
		Operation<CompoundTag> original,
		@Local(argsOnly = true) SavedDataType<?> dataType
	) {
		CompoundTag tag = original.call(storage, dataFile, type, newVersion);
		TypeReference fixerType = type == null ? AllSavedDataType.fixerType(dataType) : null;
		if (fixerType == null) {
			return tag;
		}
		int version = NbtUtils.getDataVersion(tag, 1343);
		if (LegacyCreateDataFix.isLegacy(version)) {
			return LegacyCreateDataFix.upgradeSavedData(fixerUpper, dataType.id(), tag, version, newVersion);
		}
		try {
			Tag updated = fixerUpper.update(fixerType, new Dynamic<>(NbtOps.INSTANCE, tag), version, newVersion).getValue();
			if (updated instanceof CompoundTag fixed) {
				return fixed;
			}
		} catch (RuntimeException e) {
			Create.LOGGER.error("Could not update {} from data version {}, loading it as it is", dataType, version, e);
		}
		return tag;
	}
}
