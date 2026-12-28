package com.simibubi.create.compat.computercraft;

import java.util.List;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.compat.computercraft.events.ComputerEvent;
import com.simibubi.create.content.logistics.BigItemStack;
import com.simibubi.create.content.trains.entity.Train;
import com.simibubi.create.content.trains.observer.TrackObserver;
import com.simibubi.create.content.trains.signal.SignalBlockEntity;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BehaviourType;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.world.item.ItemStack;

public abstract class AbstractComputerBehaviour extends BlockEntityBehaviour<SmartBlockEntity> {
	public static final BehaviourType<AbstractComputerBehaviour> TYPE = new BehaviourType<>();

	public static boolean contains(SmartBlockEntity be) {
		AbstractComputerBehaviour behaviour = be.getBehaviour(TYPE);
		if (behaviour == null) {
			return false;
		}
		return behaviour.hasAttachedComputer();
	}

	@Nullable
	public static AbstractComputerBehaviour get(SmartBlockEntity be) {
		AbstractComputerBehaviour behaviour = be.getBehaviour(TYPE);
		if (behaviour == null) {
			return null;
		}
		if (behaviour.isActive() && behaviour.hasAttachedComputer()) {
			return behaviour;
		}
		return null;
	}

	public AbstractComputerBehaviour(SmartBlockEntity te) {
		super(te);
	}

	public abstract boolean isActive();

	public abstract void setHasAttachedComputer(boolean hasAttachedComputer);

	public abstract boolean hasAttachedComputer();

	public abstract void queueKineticsChange(float speed, float capacity, float stress, boolean overStressed);

	public abstract void queuePackageReceived(ItemStack box);

	public abstract void queuePackageCreated(ItemStack createdBox);

	public abstract void queueRepackage(List<BigItemStack> boxesToExport);

	public abstract void queueTrainPass(TrackObserver observer, boolean shouldBePowered);

	public abstract void queueSignalState(SignalBlockEntity.SignalState state);

	public abstract void queueStationTrain(@Nullable Train imminentTrain, boolean newlyArrived, boolean trainPresent);

	public abstract void prepareComputerEvent(ComputerEvent event);

	@Override
	public BehaviourType<?> getType() {
		return TYPE;
	}
}
