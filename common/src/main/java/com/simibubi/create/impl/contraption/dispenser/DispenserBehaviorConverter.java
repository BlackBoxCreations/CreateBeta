package com.simibubi.create.impl.contraption.dispenser;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.AllTags.AllItemTags;
import com.simibubi.create.Create;
import com.simibubi.create.api.contraption.dispenser.DefaultMountedDispenseBehavior;
import com.simibubi.create.api.contraption.dispenser.MountedDispenseBehavior;
import com.simibubi.create.api.contraption.dispenser.MountedProjectileDispenseBehavior;
import com.simibubi.create.api.registry.SimpleRegistry;
import com.simibubi.create.content.contraptions.behaviour.MovementContext;
import com.simibubi.create.foundation.mixin.DispenserBlockAccessor;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.core.dispenser.DispenseItemBehavior;
import net.minecraft.core.dispenser.ProjectileDispenseBehavior;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;

public enum DispenserBehaviorConverter implements SimpleRegistry.Provider<Item, MountedDispenseBehavior> {
	INSTANCE;

	@Override
	@Nullable
	@SuppressWarnings("deprecation")
	public MountedDispenseBehavior get(Item item, Level world) {
		DispenseItemBehavior vanilla = ((DispenserBlockAccessor) Blocks.DISPENSER).create$getDispenseMethod(
			world,
			item.getDefaultInstance()
		);
		if (vanilla == null) {
			return null;
		}

		if (vanilla.getClass() == DefaultDispenseItemBehavior.class) {
			return null;
		}

		if (item.builtInRegistryHolder().is(AllItemTags.DISPENSE_BEHAVIOR_WRAP_BLACKLIST.tag)) {
			return null;
		}

		if (vanilla instanceof ProjectileDispenseBehavior projectile) {
			return MountedProjectileDispenseBehavior.of(projectile);
		}

		return new FallbackBehavior(item, vanilla);
	}

	@Override
	@Nullable
	public MountedDispenseBehavior get(Item item) {
		Create.LOGGER.warn("Requires World parameter");
		return null;
	}

	@Override
	public void onRegister(Runnable invalidate) {
	}

	private static final class FallbackBehavior extends DefaultMountedDispenseBehavior {
		private final Item item;
		private final DispenseItemBehavior wrapped;
		private boolean hasErrored;

		private FallbackBehavior(Item item, DispenseItemBehavior wrapped) {
			this.item = item;
			this.wrapped = wrapped;
		}

		@Override
		protected ItemStack execute(ItemStack stack, MovementContext context, BlockPos pos, Vec3 facing) {
			if (hasErrored) {
				return stack;
			}

			MinecraftServer server = context.world.getServer();
			ServerLevel serverLevel = server != null ? server.getLevel(context.world.dimension()) : null;

			Direction nearestFacing = MountedDispenseBehavior.getClosestFacingDirection(facing);
			BlockState state = context.state;
			if (state.hasProperty(BlockStateProperties.FACING)) {
				state = state.setValue(BlockStateProperties.FACING, nearestFacing);
			}

			BlockSource source = new BlockSource(serverLevel, pos, state, null);

			try {
				return wrapped.dispense(source, stack.copy());
			} catch (NullPointerException e) {
				Identifier itemId = BuiltInRegistries.ITEM.getKey(item);
				String message = "Error dispensing item '" + itemId + "' from contraption, not doing that anymore";
				Create.LOGGER.error(message, e);
				hasErrored = true;
				return stack;
			}
		}
	}
}
