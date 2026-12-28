package com.simibubi.create;

import com.simibubi.create.api.behaviour.interaction.ConductorBlockInteractionBehavior;
import com.simibubi.create.api.behaviour.interaction.MovingInteractionBehaviour;
import com.simibubi.create.content.contraptions.actors.contraptionControls.ContraptionControlsMovingInteraction;
import com.simibubi.create.content.contraptions.actors.seat.SeatInteractionBehaviour;
import com.simibubi.create.content.contraptions.actors.trainControls.ControlsInteractionBehaviour;
import com.simibubi.create.content.contraptions.behaviour.DoorMovingInteraction;
import com.simibubi.create.content.contraptions.behaviour.FenceGateMovingInteraction;
import com.simibubi.create.content.contraptions.behaviour.LeverMovingInteraction;
import com.simibubi.create.content.contraptions.behaviour.TrapdoorMovingInteraction;
import com.simibubi.create.content.kinetics.deployer.DeployerMovingInteraction;
import com.simibubi.create.content.logistics.depot.MountedDepotInteractionBehaviour;

import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ColorCollection;

public class AllInteractionBehaviours {
	public static final ConductorBlockInteractionBehavior.BlazeBurner BLAZE_BURNER = new ConductorBlockInteractionBehavior.BlazeBurner();
	public static final MountedDepotInteractionBehaviour DEPOT = new MountedDepotInteractionBehaviour();
	public static final ContraptionControlsMovingInteraction CONTRAPTION_CONTROLS = new ContraptionControlsMovingInteraction();
	public static final DeployerMovingInteraction DEPLOYER = new DeployerMovingInteraction();
	public static final ControlsInteractionBehaviour CONTROLS = new ControlsInteractionBehaviour();
	public static final DoorMovingInteraction DOOR = new DoorMovingInteraction();
	public static final SeatInteractionBehaviour SEAT = new SeatInteractionBehaviour();
	public static final LeverMovingInteraction LEVER = new LeverMovingInteraction();
	public static final TrapdoorMovingInteraction TRAPDOOR = new TrapdoorMovingInteraction();
	public static final FenceGateMovingInteraction FENCE_GATE = new FenceGateMovingInteraction();

	public static void register(MovingInteractionBehaviour behaviour, Block... blocks) {
		for (Block block : blocks) {
			MovingInteractionBehaviour.REGISTRY.register(block, behaviour);
		}
	}

	public static void register(MovingInteractionBehaviour behaviour, ColorCollection<? extends Block> collection) {
		collection.forEach(block -> MovingInteractionBehaviour.REGISTRY.register(block, behaviour));
	}

	@SuppressWarnings("deprecation")
	public static void register(MovingInteractionBehaviour behaviour, TagKey<Block> tag) {
		MovingInteractionBehaviour.REGISTRY.registerProvider(block -> block.builtInRegistryHolder().is(tag) ?
			behaviour : null);
	}

	public static void register() {
		register(BLAZE_BURNER, AllBlocks.BLAZE_BURNER.get());
		register(DEPOT, AllBlocks.DEPOT.get());
		register(CONTRAPTION_CONTROLS, AllBlocks.CONTRAPTION_CONTROLS.get());
		register(DEPLOYER, AllBlocks.DEPLOYER.get());
		register(CONTROLS, AllBlocks.TRAIN_CONTROLS.get());
		register(
			DOOR,
			AllBlocks.ANDESITE_DOOR.get(),
			AllBlocks.BRASS_DOOR.get(),
			AllBlocks.COPPER_DOOR.get(),
			AllBlocks.TRAIN_DOOR.get(),
			AllBlocks.FRAMED_GLASS_DOOR.get()
		);
		register(DOOR, BlockTags.WOODEN_DOORS);
		register(SEAT, AllBlocks.SEAT);
		register(LEVER, Blocks.LEVER);
		register(TRAPDOOR, AllBlocks.TRAIN_TRAPDOOR.get(), AllBlocks.FRAMED_GLASS_TRAPDOOR.get());
		register(TRAPDOOR, BlockTags.WOODEN_TRAPDOORS);
		register(FENCE_GATE, BlockTags.FENCE_GATES);
	}
}
