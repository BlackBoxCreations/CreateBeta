package com.simibubi.create.foundation.blockEntity.behaviour.scrollValue;

import java.util.List;
import java.util.function.Function;

import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueSettings;

public class ServerChassisScrollValueBehaviour extends ServerBulkScrollValueBehaviour {
	public ServerChassisScrollValueBehaviour(
		SmartBlockEntity be,
		Function<SmartBlockEntity, List<? extends SmartBlockEntity>> groupGetter
	) {
		super(be, groupGetter);
	}

	@Override
	public void setValue(int value) {
		super.setValue(value + 1);
	}

	@Override
	public ValueSettings getValueSettings() {
		ValueSettings vs = super.getValueSettings();
		return new ValueSettings(vs.row(), vs.value() - 1);
	}

	@Override
	public String getClipboardKey() {
		return "Chassis";
	}
}
