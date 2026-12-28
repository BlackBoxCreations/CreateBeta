package com.simibubi.create.content.fluids.spout;

import static com.simibubi.create.content.kinetics.belt.behaviour.BeltProcessingBehaviour.ProcessingResult.HOLD;
import static com.simibubi.create.content.kinetics.belt.behaviour.BeltProcessingBehaviour.ProcessingResult.PASS;

import java.util.ArrayList;
import java.util.List;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.AllBlockEntityTypes;
import com.simibubi.create.AllItems;
import com.simibubi.create.AllParticleTypes;
import com.simibubi.create.AllSoundEvents;
import com.simibubi.create.api.behaviour.spouting.BlockSpoutingBehaviour;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.fluids.particle.FluidParticleData;
import com.simibubi.create.content.kinetics.belt.behaviour.BeltProcessingBehaviour;
import com.simibubi.create.content.kinetics.belt.behaviour.BeltProcessingBehaviour.ProcessingResult;
import com.simibubi.create.content.kinetics.belt.behaviour.TransportedItemStackHandlerBehaviour;
import com.simibubi.create.content.kinetics.belt.transport.TransportedItemStack;
import com.simibubi.create.foundation.advancement.AdvancementBehaviour;
import com.simibubi.create.foundation.advancement.AllAdvancements;
import com.simibubi.create.foundation.advancement.CreateTrigger;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.fluid.SmartFluidTankBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.fluid.SmartFluidTankBehaviour.TankSegment;
import com.simibubi.create.foundation.fluid.FluidHelper;
import com.simibubi.create.infrastructure.fluids.BucketFluidInventory;
import com.simibubi.create.infrastructure.fluids.FluidStack;

import net.createmod.catnip.math.VecHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class SpoutBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

	public static final int FILLING_TIME = 20;
	protected BeltProcessingBehaviour beltProcessing;

	public int processingTicks;
	public boolean sendSplash;
	public @Nullable BlockSpoutingBehaviour customProcess;

	public SmartFluidTankBehaviour tank;

	private boolean createdSweetRoll, createdHoneyApple, createdChocolateBerries;

	public SpoutBlockEntity(BlockPos pos, BlockState state) {
		super(AllBlockEntityTypes.SPOUT.get(), pos, state);
		processingTicks = -1;
	}

	@Override
	protected AABB createRenderBoundingBox() {
		return super.createRenderBoundingBox().expandTowards(0, -2, 0);
	}

	@Override
	public void addBehaviours(List<BlockEntityBehaviour<?>> behaviours) {
		tank = SmartFluidTankBehaviour.single(this, BucketFluidInventory.CAPACITY, SpoutFluidHandler::new);
		behaviours.add(tank);

		beltProcessing = new BeltProcessingBehaviour(this).whenItemEnters(this::onItemReceived)
			.whileItemHeld(this::whenItemHeld);
		behaviours.add(beltProcessing);
	}

	@Override
	public List<CreateTrigger> getAwardables() {
		return List.of(AllAdvancements.SPOUT, AllAdvancements.FOODS);
	}

	protected ProcessingResult onItemReceived(
		TransportedItemStack transported,
		TransportedItemStackHandlerBehaviour handler
	) {
		if (handler.blockEntity.isVirtual()) {
			return PASS;
		}
		if (!FillingBySpout.canItemBeFilled(level, transported.stack)) {
			return PASS;
		}
		if (tank.isEmpty()) {
			return HOLD;
		}
		if (FillingBySpout.getRequiredAmountForItem(
			(ServerLevel) level,
			transported.stack,
			getCurrentFluidInTank()
		) == -1) {
			return PASS;
		}
		return HOLD;
	}

	protected ProcessingResult whenItemHeld(
		TransportedItemStack transported,
		TransportedItemStackHandlerBehaviour handler
	) {
		if (processingTicks != -1 && processingTicks != 5) {
			return HOLD;
		}
		if (!FillingBySpout.canItemBeFilled(level, transported.stack)) {
			return PASS;
		}
		if (tank.isEmpty()) {
			return HOLD;
		}
		FluidStack fluid = getCurrentFluidInTank();
		int requiredAmountForItem = FillingBySpout.getRequiredAmountForItem(
			(ServerLevel) level,
			transported.stack,
			fluid.copy()
		);
		if (requiredAmountForItem <= 0) {
			return PASS;
		}
		if (requiredAmountForItem > fluid.getAmount()) {
			return HOLD;
		}

		if (processingTicks == -1) {
			processingTicks = FILLING_TIME;
			notifyUpdate();
			AllSoundEvents.SPOUTING.playOnServer(level, worldPosition, 0.75f, 0.9f + 0.2f * (float) Math.random());
			return HOLD;
		}

		ItemStack out = FillingBySpout.fillItem((ServerLevel) level, requiredAmountForItem, transported.stack, fluid);
		if (!out.isEmpty()) {
			transported.clearFanProcessingData();
			List<TransportedItemStack> outList = new ArrayList<>();
			TransportedItemStack held = null;
			TransportedItemStack result = transported.copy();
			result.stack = out;
			if (!transported.stack.isEmpty()) {
				held = transported.copy();
			}
			outList.add(result);
			handler.handleProcessingOnItem(
				transported,
				TransportedItemStackHandlerBehaviour.TransportedResult.convertToAndLeaveHeld(outList, held)
			);
		}

		award(AllAdvancements.SPOUT);
		if (trackFoods()) {
			createdChocolateBerries |= AllItems.CHOCOLATE_BERRIES.isIn(out);
			createdHoneyApple |= AllItems.HONEYED_APPLE.isIn(out);
			createdSweetRoll |= AllItems.SWEET_ROLL.isIn(out);
			if (createdChocolateBerries && createdHoneyApple && createdSweetRoll) {
				award(AllAdvancements.FOODS);
			}
		}

		TankSegment primaryHandler = tank.getPrimaryHandler();
		primaryHandler.setFluid(fluid);
		primaryHandler.markDirty();
		sendSplash = true;
		notifyUpdate();
		return HOLD;
	}

	private FluidStack getCurrentFluidInTank() {
		return tank.getPrimaryHandler().getFluid();
	}

	@Override
	protected void write(ValueOutput view, boolean clientPacket) {
		super.write(view, clientPacket);

		view.putInt("ProcessingTicks", processingTicks);
		if (sendSplash && clientPacket) {
			view.putBoolean("Splash", true);
			sendSplash = false;
		}

		if (!trackFoods()) {
			return;
		}
		if (createdChocolateBerries) {
			view.putBoolean("ChocolateBerries", true);
		}
		if (createdHoneyApple) {
			view.putBoolean("HoneyApple", true);
		}
		if (createdSweetRoll) {
			view.putBoolean("SweetRoll", true);
		}
	}

	private boolean trackFoods() {
		AdvancementBehaviour behaviour = getBehaviour(AdvancementBehaviour.TYPE);
		return behaviour != null && behaviour.isOwnerPresent();
	}

	@Override
	protected void read(ValueInput view, boolean clientPacket) {
		super.read(view, clientPacket);
		processingTicks = view.getIntOr("ProcessingTicks", 0);

		createdChocolateBerries = view.getBooleanOr("ChocolateBerries", false);
		createdHoneyApple = view.getBooleanOr("HoneyApple", false);
		createdSweetRoll = view.getBooleanOr("SweetRoll", false);

		if (!clientPacket) {
			return;
		}
		if (view.getBooleanOr("Splash", false)) {
			spawnSplash(tank.getPrimaryTank().getRenderedFluid());
		}
	}

	@Override
	public void tick() {
		super.tick();

		FluidStack currentFluidInTank = getCurrentFluidInTank();
		if (processingTicks == -1 && (isVirtual() || !level.isClientSide()) && !currentFluidInTank.isEmpty()) {
			BlockPos filling = worldPosition.below(2);
			BlockSpoutingBehaviour behavior = BlockSpoutingBehaviour.get(level, filling);
			if (behavior != null && behavior.fillBlock(level, filling, this, currentFluidInTank.copy(), true) > 0) {
				processingTicks = FILLING_TIME;
				customProcess = behavior;
				notifyUpdate();
			}
		}

		if (processingTicks >= 0) {
			processingTicks--;
			if (processingTicks == 5 && customProcess != null) {
				int fillBlock = customProcess.fillBlock(
					level,
					worldPosition.below(2),
					this,
					currentFluidInTank.copy(),
					false
				);
				customProcess = null;
				if (fillBlock > 0) {
					TankSegment handler = tank.getPrimaryHandler();
					handler.setFluid(FluidHelper.copyStackWithAmount(
						currentFluidInTank,
						currentFluidInTank.getAmount() - fillBlock
					));
					handler.markDirty();
					sendSplash = true;
					notifyUpdate();
				}
			}
		}

		if (processingTicks >= 8 && level.isClientSide()) {
			spawnProcessingParticles(tank.getPrimaryTank().getRenderedFluid());
		}
	}

	protected void spawnProcessingParticles(FluidStack fluid) {
		if (isVirtual() || fluid.isEmpty()) {
			return;
		}
		Vec3 vec = VecHelper.getCenterOf(worldPosition);
		vec = vec.subtract(0, 8 / 16.0f, 0);
		ParticleOptions particle = new FluidParticleData(
			AllParticleTypes.FLUID_PARTICLE,
			fluid.getFluid(),
			fluid.getComponentChanges()
		);
		level.addAlwaysVisibleParticle(particle, vec.x, vec.y, vec.z, 0, -0.1f, 0);
	}

	protected static int SPLASH_PARTICLE_COUNT = 20;

	protected void spawnSplash(FluidStack fluid) {
		if (isVirtual() || fluid.isEmpty()) {
			return;
		}
		Vec3 vec = VecHelper.getCenterOf(worldPosition);
		vec = vec.subtract(0, 2 - 5 / 16.0f, 0);
		ParticleOptions particle = new FluidParticleData(
			AllParticleTypes.FLUID_PARTICLE,
			fluid.getFluid(),
			fluid.getComponentChanges()
		);
		for (int i = 0; i < SPLASH_PARTICLE_COUNT; i++) {
			Vec3 m = VecHelper.offsetRandomly(Vec3.ZERO, level.getRandom(), 0.125f);
			m = new Vec3(m.x, Math.abs(m.y), m.z);
			level.addAlwaysVisibleParticle(particle, vec.x, vec.y, vec.z, m.x, m.y, m.z);
		}
	}

	public static class SpoutFluidHandler extends SmartFluidTankBehaviour.InternalFluidHandler {
		private static final int[] EMPTY_SLOTS = new int[0];

		public SpoutFluidHandler(SmartFluidTankBehaviour behaviour, boolean enforceVariety, int capacity) {
			super(behaviour, enforceVariety, capacity);
		}

		@Override
		public int[] getAvailableSlots(@Nullable Direction side) {
			if (side == Direction.DOWN) {
				return EMPTY_SLOTS;
			}
			return super.getAvailableSlots(side);
		}
	}

	@Override
	public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
		return containedFluidTooltip(tooltip, isPlayerSneaking, tank.getCapability());
	}
}
