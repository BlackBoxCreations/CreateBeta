package com.simibubi.create.content.legacy;

import com.simibubi.create.AllDataComponents;
import com.simibubi.create.AllItems;
import com.simibubi.create.content.kinetics.belt.behaviour.TransportedItemStackHandlerBehaviour;
import com.simibubi.create.content.kinetics.belt.behaviour.TransportedItemStackHandlerBehaviour.TransportedResult;
import com.simibubi.create.content.kinetics.belt.transport.TransportedItemStack;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.infrastructure.config.AllConfigs;
import com.simibubi.create.infrastructure.config.CRecipes;

import net.createmod.catnip.math.VecHelper;
import net.createmod.catnip.theme.Color;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BeaconBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

/**
 * The chromatic compound from older versions: soaks up nearby light sources until it becomes refined radiance, turns into
 * refined radiance in a beacon beam, and into shadow steel when dropped into the void.
 */
public class ChromaticCompoundItem extends Item implements ItemEntityTicking {
	public ChromaticCompoundItem(Properties properties) {
		super(properties);
	}

	public static int getLight(ItemStack stack) {
		return stack.getOrDefault(AllDataComponents.CHROMATIC_COMPOUND_COLLECTING_LIGHT, 0);
	}

	private static int lightNeeded() {
		return AllConfigs.server().recipes.lightSourceCountForRefinedRadiance.get();
	}

	@Override
	public boolean isBarVisible(ItemStack stack) {
		return getLight(stack) > 0;
	}

	@Override
	public int getBarWidth(ItemStack stack) {
		return Math.round(13.0F * getLight(stack) / lightNeeded());
	}

	@Override
	public int getBarColor(ItemStack stack) {
		return Color.mixColors(0x413c69, 0xFFFFFF, getLight(stack) / (float) lightNeeded());
	}

	@Override
	public void onItemEntityTick(ItemEntity entity) {
		Level world = entity.level();
		ItemStack stack = entity.getItem();
		Vec3 positionVec = entity.position();
		CRecipes config = AllConfigs.server().recipes;

		if (world.isClientSide()) {
			int light = getLight(stack);
			if (world.getRandom().nextInt(config.lightSourceCountForRefinedRadiance.get() + 20) < light) {
				Vec3 start = VecHelper.offsetRandomly(positionVec, world.getRandom(), 3);
				Vec3 motion = positionVec.subtract(start).normalize().scale(.2f);
				world.addParticle(ParticleTypes.END_ROD, start.x, start.y, start.z, motion.x, motion.y, motion.z);
			}
			return;
		}

		double y = entity.getY();
		double yMotion = entity.getDeltaMovement().y;
		int minHeight = world.getMinY();

		if (y < minHeight && y - yMotion < -10 + minHeight && config.enableShadowSteelRecipe.get()) {
			ItemStack newStack = new ItemStack(AllItems.SHADOW_STEEL.get(), stack.getCount());
			entity.setItem(newStack);
			AllItems.SHADOW_STEEL.get().onCreated(entity);
			return;
		}

		if (!config.enableRefinedRadianceRecipe.get()) {
			return;
		}

		if (getLight(stack) >= config.lightSourceCountForRefinedRadiance.get()) {
			ItemEntity newEntity = new ItemEntity(
				world,
				entity.getX(),
				entity.getY(),
				entity.getZ(),
				AllItems.REFINED_RADIANCE.asStack()
			);
			newEntity.setDeltaMovement(entity.getDeltaMovement());
			AllItems.REFINED_RADIANCE.get().onCreated(newEntity);
			world.addFreshEntity(newEntity);

			stack.split(1);
			entity.setItem(stack);
			if (stack.isEmpty()) {
				entity.discard();
			}
			return;
		}

		if (isOverActiveBeacon(world, entity, minHeight)) {
			ItemStack newStack = new ItemStack(AllItems.REFINED_RADIANCE.get(), stack.getCount());
			entity.setItem(newStack);
			AllItems.REFINED_RADIANCE.get().onCreated(entity);
			return;
		}

		RandomSource r = world.getRandom();
		if (r.nextFloat() > 1 / 2f) {
			return;
		}

		BlockPos randomOffset = BlockPos.containing(VecHelper.offsetRandomly(positionVec, r, 3));
		BlockState state = world.getBlockState(randomOffset);
		TransportedItemStackHandlerBehaviour behaviour = BlockEntityBehaviour.get(
			world,
			randomOffset,
			TransportedItemStackHandlerBehaviour.TYPE
		);

		if (behaviour == null) {
			if (checkLight(stack, entity, world, positionVec, randomOffset, state)) {
				world.destroyBlock(randomOffset, false);
			}
			return;
		}

		boolean[] success = {false};
		behaviour.handleProcessingOnAllItems(ts -> {
			if (success[0] || !(ts.stack.getItem() instanceof BlockItem blockItem)) {
				return TransportedResult.doNothing();
			}
			BlockState stateToCheck = blockItem.getBlock().defaultBlockState();
			if (!checkLight(stack, entity, world, positionVec, randomOffset, stateToCheck)) {
				return TransportedResult.doNothing();
			}
			success[0] = true;
			if (ts.stack.getCount() == 1) {
				return TransportedResult.removeItem();
			}
			TransportedItemStack left = ts.copy();
			left.stack.shrink(1);
			return TransportedResult.convertTo(left);
		});
	}

	private static boolean isOverActiveBeacon(Level world, ItemEntity entity, int minHeight) {
		int entityX = Mth.floor(entity.getX());
		int entityZ = Mth.floor(entity.getZ());
		int localWorldHeight = world.getHeight(Heightmap.Types.WORLD_SURFACE, entityX, entityZ);
		BlockPos.MutableBlockPos testPos = new BlockPos.MutableBlockPos(
			entityX,
			Math.min(Mth.floor(entity.getY()), localWorldHeight),
			entityZ
		);
		while (testPos.getY() > minHeight) {
			testPos.move(Direction.DOWN);
			BlockState state = world.getBlockState(testPos);
			if (state.getLightDampening() >= 15 && !state.is(Blocks.BEDROCK)) {
				return false;
			}
			if (state.is(Blocks.BEACON)) {
				return world.getBlockEntity(testPos) instanceof BeaconBlockEntity beacon && !beacon.getBeamSections().isEmpty();
			}
		}
		return false;
	}

	private boolean checkLight(
		ItemStack stack,
		ItemEntity entity,
		Level world,
		Vec3 positionVec,
		BlockPos randomOffset,
		BlockState state
	) {
		if (state.getLightEmission() == 0 || state.getDestroySpeed(world, randomOffset) == -1 || state.is(Blocks.BEACON)) {
			return false;
		}
		ClipContext context = new ClipContext(
			positionVec.add(new Vec3(0, 0.5, 0)),
			VecHelper.getCenterOf(randomOffset),
			ClipContext.Block.COLLIDER,
			ClipContext.Fluid.NONE,
			entity
		);
		if (!randomOffset.equals(world.clip(context).getBlockPos())) {
			return false;
		}
		int light = getLight(stack);
		ItemStack newStack = stack.split(1);
		newStack.set(AllDataComponents.CHROMATIC_COMPOUND_COLLECTING_LIGHT, light + 1);
		newStack.set(DataComponents.MAX_STACK_SIZE, 1);
		ItemEntity newEntity = new ItemEntity(world, entity.getX(), entity.getY(), entity.getZ(), newStack);
		newEntity.setDeltaMovement(entity.getDeltaMovement());
		newEntity.setDefaultPickUpDelay();
		world.addFreshEntity(newEntity);
		if (stack.isEmpty()) {
			entity.discard();
		}
		return true;
	}
}
