package com.simibubi.create.foundation.blockEntity.behaviour.filtering;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.content.contraptions.actors.contraptionControls.ContraptionControlsBlockEntity;
import com.simibubi.create.content.contraptions.actors.contraptionControls.ControlsSlot;
import com.simibubi.create.content.contraptions.actors.roller.RollerBlockEntity;
import com.simibubi.create.content.contraptions.actors.roller.RollerValueBox;
import com.simibubi.create.content.fluids.pipes.SmartFluidPipeBlockEntity;
import com.simibubi.create.content.fluids.pipes.SmartPipeFilterSlot;
import com.simibubi.create.content.kinetics.deployer.DeployerBlockEntity;
import com.simibubi.create.content.kinetics.deployer.DeployerFilterSlot;
import com.simibubi.create.content.kinetics.saw.SawBlockEntity;
import com.simibubi.create.content.kinetics.saw.SawFilterSlot;
import com.simibubi.create.content.logistics.chute.SmartChuteBlockEntity;
import com.simibubi.create.content.logistics.chute.SmartChuteFilterSlotPositioning;
import com.simibubi.create.content.logistics.crate.CrateSlot;
import com.simibubi.create.content.logistics.crate.CreativeCrateBlockEntity;
import com.simibubi.create.content.logistics.funnel.FunnelBlockEntity;
import com.simibubi.create.content.logistics.funnel.FunnelFilterSlotPositioning;
import com.simibubi.create.content.logistics.itemHatch.HatchFilterSlot;
import com.simibubi.create.content.logistics.itemHatch.ItemHatchBlockEntity;
import com.simibubi.create.content.processing.basin.BasinBlockEntity;
import com.simibubi.create.content.processing.basin.BasinValueBox;
import com.simibubi.create.content.redstone.FilteredDetectorFilterSlot;
import com.simibubi.create.content.redstone.smartObserver.SmartObserverBlockEntity;
import com.simibubi.create.content.redstone.thresholdSwitch.ThresholdSwitchBlockEntity;
import com.simibubi.create.content.trains.observer.ObserverFilterSlot;
import com.simibubi.create.content.trains.observer.TrackObserverBlockEntity;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BehaviourType;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueBoxTransform;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueSettings;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueSettingsBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueSettingsBoard;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueSettingsFormatter;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.ServerFilteringBehaviour;
import com.simibubi.create.foundation.utility.CreateLang;
import com.simibubi.create.infrastructure.config.AllConfigsClient;

import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public class FilteringBehaviour<T extends ServerFilteringBehaviour> extends BlockEntityBehaviour<SmartBlockEntity> implements ValueSettingsBehaviour {
	public static final BehaviourType<FilteringBehaviour<?>> TYPE = new BehaviourType<>();
	protected T behaviour;
	protected ValueBoxTransform slotPositioning;

	public @Nullable MutableComponent customLabel;

	@SuppressWarnings("unchecked")
	public FilteringBehaviour(SmartBlockEntity be, ValueBoxTransform slot) {
		super(be);
		behaviour = (T) blockEntity.getBehaviour(ServerFilteringBehaviour.TYPE);
		slotPositioning = slot;
	}

	@Override
	@SuppressWarnings("unchecked")
	public void initialize() {
		if (behaviour == null) {
			behaviour = (T) blockEntity.getBehaviour(ServerFilteringBehaviour.TYPE);
		}
	}

	@Override
	public void tick() {
	}

	public static BlockEntityBehaviour<SmartBlockEntity> saw(SawBlockEntity blockEntity) {
		return new FilteringBehaviour<>(blockEntity, new SawFilterSlot());
	}

	public static BlockEntityBehaviour<SmartBlockEntity> basin(BasinBlockEntity blockEntity) {
		return new FilteringBehaviour<>(blockEntity, new BasinValueBox());
	}

	public static BlockEntityBehaviour<SmartBlockEntity> funnel(FunnelBlockEntity blockEntity) {
		return new FilteringBehaviour<>(blockEntity, new FunnelFilterSlotPositioning());
	}

	public static BlockEntityBehaviour<SmartBlockEntity> chute(SmartChuteBlockEntity blockEntity) {
		return new FilteringBehaviour<>(blockEntity, new SmartChuteFilterSlotPositioning());
	}

	public static BlockEntityBehaviour<SmartBlockEntity> deployer(DeployerBlockEntity blockEntity) {
		return new FilteringBehaviour<>(blockEntity, new DeployerFilterSlot());
	}

	public static BlockEntityBehaviour<SmartBlockEntity> pipe(SmartFluidPipeBlockEntity blockEntity) {
		return new FilteringBehaviour<>(blockEntity, new SmartPipeFilterSlot());
	}

	public static BlockEntityBehaviour<SmartBlockEntity> observer(SmartObserverBlockEntity blockEntity) {
		return new FilteringBehaviour<>(blockEntity, new FilteredDetectorFilterSlot(false));
	}

	public static BlockEntityBehaviour<SmartBlockEntity> threshold(ThresholdSwitchBlockEntity blockEntity) {
		return new FilteringBehaviour<>(blockEntity, new FilteredDetectorFilterSlot(true));
	}

	public static BlockEntityBehaviour<SmartBlockEntity> controls(ContraptionControlsBlockEntity blockEntity) {
		FilteringBehaviour<ServerFilteringBehaviour> filter = new FilteringBehaviour<>(blockEntity, new ControlsSlot());
		filter.setLabel(CreateLang.translateDirect("contraptions.contoller.target"));
		return filter;
	}

	public static BlockEntityBehaviour<SmartBlockEntity> crate(CreativeCrateBlockEntity blockEntity) {
		FilteringBehaviour<ServerFilteringBehaviour> filter = new FilteringBehaviour<>(blockEntity, new CrateSlot());
		filter.setLabel(CreateLang.translateDirect("logistics.creative_crate.supply"));
		return filter;
	}

	public static BlockEntityBehaviour<SmartBlockEntity> observer(TrackObserverBlockEntity blockEntity) {
		FilteringBehaviour<ServerFilteringBehaviour> filter = new FilteringBehaviour<>(
			blockEntity,
			new ObserverFilterSlot()
		);
		filter.setLabel(CreateLang.translateDirect("logistics.train_observer.cargo_filter"));
		return filter;
	}

	public static BlockEntityBehaviour<SmartBlockEntity> roller(RollerBlockEntity blockEntity) {
		FilteringBehaviour<ServerFilteringBehaviour> filter = new FilteringBehaviour<>(
			blockEntity,
			new RollerValueBox(3)
		);
		filter.setLabel(CreateLang.translateDirect("contraptions.mechanical_roller.pave_material"));
		return filter;
	}

	public static BlockEntityBehaviour<SmartBlockEntity> hatch(ItemHatchBlockEntity blockEntity) {
		return new FilteringBehaviour<>(blockEntity, new HatchFilterSlot());
	}

	public ItemStack getFilter(Direction side) {
		return behaviour.getFilter(side);
	}

	public ItemStack getFilter() {
		return behaviour.getFilter();
	}

	@Override
	public ValueSettings getValueSettings() {
		return behaviour.getValueSettings();
	}

	public boolean isCountVisible() {
		return behaviour.isCountVisible();
	}

	@Override
	public boolean acceptsValueSettings() {
		return behaviour.isCountVisible();
	}

	@Override
	public boolean testHit(Vec3 hit) {
		BlockState state = blockEntity.getBlockState();
		Vec3 localHit = hit.subtract(Vec3.atLowerCornerOf(blockEntity.getBlockPos()));
		return slotPositioning.testHit(getWorld(), getPos(), state, localHit);
	}

	public void setLabel(MutableComponent label) {
		customLabel = label;
	}

	@Override
	public BehaviourType<? extends BlockEntityBehaviour<?>> getType() {
		return TYPE;
	}

	@Override
	public boolean isActive() {
		return behaviour.isActive();
	}

	public float getRenderDistance() {
		return AllConfigsClient.client().filterItemRenderDistance.getF();
	}

	public MutableComponent getLabel() {
		if (customLabel != null) {
			return customLabel;
		}
		return CreateLang.translateDirect(behaviour.isRecipeFilter() ? "logistics.recipe_filter" :
			behaviour.fluidFilter ? "logistics.fluid_filter" : "logistics.filter");
	}

	public MutableComponent getTip() {
		return CreateLang.translateDirect(
			behaviour.getFilter().isEmpty() ? "logistics.filter.click_to_set" : "logistics.filter.click_to_replace");
	}

	public MutableComponent getAmountTip() {
		return CreateLang.translateDirect("logistics.filter.hold_to_set_amount");
	}

	public MutableComponent getCountLabelForValueBox() {
		return Component.literal(behaviour.isCountVisible() ?
			behaviour.upTo && behaviour.getMaxStackSize() == behaviour.count ? "*" : String.valueOf(behaviour.count) :
			"");
	}

	@Override
	public ValueBoxTransform getSlotPositioning() {
		return slotPositioning;
	}

	@Override
	public ValueSettingsBoard createBoard(Player player, BlockHitResult hitResult) {
		int maxAmount = behaviour.getMaxStackSize(hitResult.getDirection());
		return new ValueSettingsBoard(
			CreateLang.translateDirect("logistics.filter.extracted_amount"),
			maxAmount,
			16,
			CreateLang.translatedOptions("logistics.filter", "up_to", "exactly"),
			new ValueSettingsFormatter(this::formatValue)
		);
	}

	public MutableComponent formatValue(ValueSettings value) {
		if (value.row() == 0 && value.value() == behaviour.getMaxStackSize()) {
			return CreateLang.translateDirect("logistics.filter.any_amount_short");
		}
		return Component.literal((value.row() == 0 ? "≤" : "=") + Math.max(1, value.value()));
	}

	@Override
	public void setValueSettings(Player player, ValueSettings valueSettings, boolean ctrlDown) {
		behaviour.setValueSettings(player, valueSettings, ctrlDown);
	}

	@Override
	public boolean mayInteract(Player player) {
		return behaviour.mayInteract(player);
	}

	@Override
	public void onShortInteract(Player player, InteractionHand hand, Direction side, BlockHitResult hitResult) {
		behaviour.onShortInteract(player, hand, side, hitResult);
	}

	@Override
	public int netId() {
		return behaviour.netId();
	}
}
