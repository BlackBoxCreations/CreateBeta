package com.simibubi.create.content.redstone.displayLink.source;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext;
import com.simibubi.create.content.redstone.thresholdSwitch.ThresholdSwitchBlockEntity;

import net.minecraft.world.level.block.entity.BlockEntity;

public class FillLevelDisplaySource extends PercentOrProgressBarDisplaySource {
	@Override
	@Nullable
	protected Float getProgress(DisplayLinkContext context) {
		BlockEntity be = context.getSourceBlockEntity();
		if (!(be instanceof ThresholdSwitchBlockEntity tsbe)) {
			return null;
		}
		return Math.max(
			0,
			(float) (tsbe.currentLevel - tsbe.currentMinLevel) / (tsbe.currentMaxLevel - tsbe.currentMinLevel)
		);
	}

	@Override
	protected boolean progressBarActive(DisplayLinkContext context) {
		return context.sourceConfig().getIntOr("Mode", 0) != 0;
	}

	@Override
	protected String getTranslationKey() {
		return "fill_level";
	}

	@Override
	public boolean allowsLabeling(DisplayLinkContext context) {
		return true;
	}

}