package com.simibubi.create;

import java.util.function.Function;

import com.simibubi.create.AllBlockEntityTypes;
import com.simibubi.create.content.kinetics.chainConveyor.ChainConveyorClientBehaviour;
import com.simibubi.create.content.kinetics.motor.KineticScrollValueBehaviour;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBehaviour;
import com.simibubi.create.content.logistics.tableCloth.TableClothFilteringBehaviour;
import com.simibubi.create.content.redstone.diodes.BrassDiodeScrollValueBehaviour;
import com.simibubi.create.content.redstone.link.LinkBehaviour;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.animation.CuckooClockAnimationBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.animation.MechanicalMixerAnimationBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.animation.WhistleAnimationBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.audio.CrushingWheelControllerAudioBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.audio.FrogportClientAudioBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.audio.HandCrankAudioBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.audio.KineticAudioBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.audio.MechanicalMixerAudioBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.audio.MillstoneAudioBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.audio.SawAudioBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.audio.WhistleAudioBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.SidedFilteringBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.ArmSelectionModeScrollBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.CartMovementScrollBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.ChassisScrollValueBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.ClockHandsScrollBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.MovementModeScrollBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.RollingModeScrollBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.RotationDirectionScrollBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.RotationModeScrollBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.TunnelSelectionModeScrollBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.ValveHandleScrollValueBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.tooltip.StockTickerTooltipBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.tooltip.StressGaugeTooltipBehaviour;

import net.minecraft.world.level.block.entity.BlockEntityType;

public class AllBlockEntityBehaviours {
	@SuppressWarnings("unchecked")
	@SafeVarargs
	public static <T extends SmartBlockEntity> void add(
		BlockEntityType<T> type,
		Function<T, BlockEntityBehaviour<?>>... factories
	) {
		for (Function<T, BlockEntityBehaviour<?>> factory : factories) {
			BlockEntityBehaviour.CLIENT_REGISTRY.add(
				type,
				(Function<SmartBlockEntity, BlockEntityBehaviour<?>>) factory
			);
		}
	}

	public static void register() {
		add(AllBlockEntityTypes.ADJUSTABLE_CHAIN_GEARSHIFT.get(), KineticAudioBehaviour::new);
		add(AllBlockEntityTypes.BACKTANK.get(), KineticAudioBehaviour::new);
		add(AllBlockEntityTypes.BASIN.get(), FilteringBehaviour::basin);
		add(AllBlockEntityTypes.BELT.get(), KineticAudioBehaviour::new);
		add(AllBlockEntityTypes.BRACKETED_KINETIC.get(), KineticAudioBehaviour::new);
		add(
			AllBlockEntityTypes.BRASS_TUNNEL.get(),
			SidedFilteringBehaviour::tunnel,
			TunnelSelectionModeScrollBehaviour::new
		);
		add(AllBlockEntityTypes.CART_ASSEMBLER.get(), CartMovementScrollBehaviour::new);
		add(
			AllBlockEntityTypes.CHAIN_CONVEYOR.get(),
			ChainConveyorClientBehaviour::new,
			KineticAudioBehaviour::new
		);
		add(AllBlockEntityTypes.CHASSIS.get(), ChassisScrollValueBehaviour::new);
		add(AllBlockEntityTypes.CLUTCH.get(), KineticAudioBehaviour::new);
		add(
			AllBlockEntityTypes.CLOCKWORK_BEARING.get(),
			ClockHandsScrollBehaviour::new,
			KineticAudioBehaviour::new
		);
		add(AllBlockEntityTypes.CONTRAPTION_CONTROLS.get(), FilteringBehaviour::controls);
		add(AllBlockEntityTypes.CREATIVE_CRATE.get(), FilteringBehaviour::crate);
		add(AllBlockEntityTypes.CRUSHING_WHEEL.get(), KineticAudioBehaviour::new);
		add(AllBlockEntityTypes.CRUSHING_WHEEL_CONTROLLER.get(), CrushingWheelControllerAudioBehaviour::new);
		add(
			AllBlockEntityTypes.CUCKOO_CLOCK.get(),
			CuckooClockAnimationBehaviour::new,
			KineticAudioBehaviour::new
		);
		add(
			AllBlockEntityTypes.DEPLOYER.get(),
			FilteringBehaviour::deployer,
			KineticAudioBehaviour::new
		);
		add(AllBlockEntityTypes.DRILL.get(), KineticAudioBehaviour::new);
		add(AllBlockEntityTypes.ELEVATOR_PULLEY.get(), KineticAudioBehaviour::new);
		add(AllBlockEntityTypes.ENCASED_COGWHEEL.get(), KineticAudioBehaviour::new);
		add(AllBlockEntityTypes.ENCASED_FAN.get(), KineticAudioBehaviour::new);
		add(AllBlockEntityTypes.ENCASED_LARGE_COGWHEEL.get(), KineticAudioBehaviour::new);
		add(AllBlockEntityTypes.FACTORY_PANEL.get(), FactoryPanelBehaviour.allSlot());
		add(AllBlockEntityTypes.FLAP_DISPLAY.get(), KineticAudioBehaviour::new);
		add(AllBlockEntityTypes.FLUID_VALVE.get(), KineticAudioBehaviour::new);
		add(AllBlockEntityTypes.FUNNEL.get(), FilteringBehaviour::funnel);
		add(AllBlockEntityTypes.GANTRY_PINION.get(), KineticAudioBehaviour::new);
		add(AllBlockEntityTypes.GANTRY_SHAFT.get(), KineticAudioBehaviour::new);
		add(AllBlockEntityTypes.GEARBOX.get(), KineticAudioBehaviour::new);
		add(AllBlockEntityTypes.GEARSHIFT.get(), KineticAudioBehaviour::new);
		add(AllBlockEntityTypes.HAND_CRANK.get(), HandCrankAudioBehaviour::new);
		add(AllBlockEntityTypes.HOSE_PULLEY.get(), KineticAudioBehaviour::new);
		add(AllBlockEntityTypes.ITEM_HATCH.get(), FilteringBehaviour::hatch);
		add(AllBlockEntityTypes.LARGE_WATER_WHEEL.get(), KineticAudioBehaviour::new);
		add(
			AllBlockEntityTypes.MECHANICAL_ARM.get(),
			ArmSelectionModeScrollBehaviour::new,
			KineticAudioBehaviour::new
		);
		add(
			AllBlockEntityTypes.MECHANICAL_BEARING.get(),
			KineticAudioBehaviour::new,
			RotationModeScrollBehaviour::new
		);
		add(AllBlockEntityTypes.MECHANICAL_CRAFTER.get(), KineticAudioBehaviour::new);
		add(
			AllBlockEntityTypes.MECHANICAL_MIXER.get(),
			KineticAudioBehaviour::new,
			MechanicalMixerAudioBehaviour::new,
			MechanicalMixerAnimationBehaviour::new
		);
		add(
			AllBlockEntityTypes.MECHANICAL_PISTON.get(),
			KineticAudioBehaviour::new,
			MovementModeScrollBehaviour::piston
		);
		add(AllBlockEntityTypes.MECHANICAL_PRESS.get(), KineticAudioBehaviour::new);
		add(AllBlockEntityTypes.MECHANICAL_PUMP.get(), KineticAudioBehaviour::new);
		add(AllBlockEntityTypes.MECHANICAL_ROLLER.get(), FilteringBehaviour::roller, RollingModeScrollBehaviour::new);
		add(
			AllBlockEntityTypes.MILLSTONE.get(),
			KineticAudioBehaviour::new,
			MillstoneAudioBehaviour::new
		);
		add(
			AllBlockEntityTypes.MOTOR.get(),
			KineticAudioBehaviour::new,
			KineticScrollValueBehaviour::motor
		);
		add(AllBlockEntityTypes.PACKAGE_FROGPORT.get(), FrogportClientAudioBehaviour::new);
		add(AllBlockEntityTypes.POWERED_SHAFT.get(), KineticAudioBehaviour::new);
		add(AllBlockEntityTypes.PULSE_EXTENDER.get(), BrassDiodeScrollValueBehaviour::new);
		add(AllBlockEntityTypes.PULSE_REPEATER.get(), BrassDiodeScrollValueBehaviour::new);
		add(AllBlockEntityTypes.PULSE_TIMER.get(), BrassDiodeScrollValueBehaviour::new);
		add(AllBlockEntityTypes.REDSTONE_LINK.get(), LinkBehaviour::new);
		add(
			AllBlockEntityTypes.ROPE_PULLEY.get(),
			KineticAudioBehaviour::new,
			MovementModeScrollBehaviour::pulley
		);
		add(
			AllBlockEntityTypes.ROTATION_SPEED_CONTROLLER.get(),
			KineticAudioBehaviour::new,
			KineticScrollValueBehaviour::controller
		);
		add(
			AllBlockEntityTypes.SAW.get(),
			FilteringBehaviour::saw,
			KineticAudioBehaviour::new,
			SawAudioBehaviour::new
		);
		add(AllBlockEntityTypes.SEQUENCED_GEARSHIFT.get(), KineticAudioBehaviour::new);
		add(AllBlockEntityTypes.SMART_CHUTE.get(), FilteringBehaviour::chute);
		add(AllBlockEntityTypes.SMART_FLUID_PIPE.get(), FilteringBehaviour::pipe);
		add(AllBlockEntityTypes.SMART_OBSERVER.get(), FilteringBehaviour::observer);
		add(AllBlockEntityTypes.SPEEDOMETER.get(), KineticAudioBehaviour::new);
		add(
			AllBlockEntityTypes.STEAM_ENGINE.get(),
			RotationDirectionScrollBehaviour::engine
		);
		add(
			AllBlockEntityTypes.STEAM_WHISTLE.get(),
			WhistleAnimationBehaviour::new,
			WhistleAudioBehaviour::new
		);
		add(AllBlockEntityTypes.STOCK_TICKER.get(), StockTickerTooltipBehaviour::new);
		add(AllBlockEntityTypes.STRESSOMETER.get(), KineticAudioBehaviour::new, StressGaugeTooltipBehaviour::new);
		add(AllBlockEntityTypes.TABLE_CLOTH.get(), TableClothFilteringBehaviour::new);
		add(AllBlockEntityTypes.THRESHOLD_SWITCH.get(), FilteringBehaviour::threshold);
		add(AllBlockEntityTypes.TRACK_OBSERVER.get(), FilteringBehaviour::observer);
		add(AllBlockEntityTypes.TURNTABLE.get(), KineticAudioBehaviour::new);
		add(
			AllBlockEntityTypes.VALVE_HANDLE.get(),
			KineticAudioBehaviour::new,
			ValveHandleScrollValueBehaviour::new
		);
		add(AllBlockEntityTypes.WATER_WHEEL.get(), KineticAudioBehaviour::new);
		add(
			AllBlockEntityTypes.WEIGHTED_EJECTOR.get(),
			KineticAudioBehaviour::new,
			KineticScrollValueBehaviour::ejector
		);
		add(
			AllBlockEntityTypes.WINDMILL_BEARING.get(),
			KineticAudioBehaviour::new,
			RotationDirectionScrollBehaviour::windmill
		);
	}
}
