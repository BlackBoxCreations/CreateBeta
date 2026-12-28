package com.simibubi.create.content.redstone.displayLink.source;

import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext;
import com.simibubi.create.foundation.gui.ModularGuiLineBuilder;
import com.simibubi.create.foundation.utility.CreateLang;

public class KineticSpeedDisplaySourceRender extends SingleLineDisplaySourceRender {
	@Override
	public void initConfigurationWidgets(
		DisplaySource source,
		DisplayLinkContext context,
		ModularGuiLineBuilder builder,
		boolean isFirstLine
	) {
		super.initConfigurationWidgets(source, context, builder, isFirstLine);
		if (isFirstLine) {
			return;
		}

		builder.addSelectionScrollInput(
			0, 95, (selectionScrollInput, label) -> {
				selectionScrollInput.forOptions(CreateLang.translatedOptions(
					"display_source.kinetic_speed",
					"absolute",
					"directional"
				));
			}, "Directional"
		);
	}
}
