package com.simibubi.create.content.kinetics.gauge;

import java.util.List;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.foundation.utility.CreateLang;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public abstract class GaugeBlockEntity extends KineticBlockEntity implements IHaveGoggleInformation {
	public float dialTarget;
	public float dialState;
	public float prevDialState;
	public int color;

	public GaugeBlockEntity(BlockEntityType<?> typeIn, BlockPos pos, BlockState state) {
		super(typeIn, pos, state);
	}

	@Override
	public void write(ValueOutput view, boolean clientPacket) {
		view.putFloat("Value", dialTarget);
		view.putInt("Color", color);
		super.write(view, clientPacket);
	}

	@Override
	protected void read(ValueInput view, boolean clientPacket) {
		dialTarget = view.getFloatOr("Value", 0);
		color = view.getIntOr("Color", 0);
		super.read(view, clientPacket);
	}

	@Override
	public void tick() {
		super.tick();
		prevDialState = dialState;
		dialState += (dialTarget - dialState) * 0.125f;
		if (dialState > 1 && level.getRandom().nextFloat() < 1 / 2.0f) {
			dialState -= (dialState - 1) * level.getRandom().nextFloat();
		}
	}

	@Override
	public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
		CreateLang.translate("gui.gauge.info_header").forGoggles(tooltip);

		return true;
	}
}
