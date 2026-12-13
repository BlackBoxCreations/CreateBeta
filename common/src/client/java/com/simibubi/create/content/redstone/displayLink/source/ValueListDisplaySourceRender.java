package com.simibubi.create.content.redstone.displayLink.source;

import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.api.behaviour.display.DisplaySourceRender;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext;
import com.simibubi.create.foundation.gui.ModularGuiLineBuilder;
import com.simibubi.create.foundation.utility.CreateLang;

public class ValueListDisplaySourceRender implements DisplaySourceRender {
	@Override
	public void initConfigurationWidgets(
		DisplaySource source,
		DisplayLinkContext context,
		ModularGuiLineBuilder builder,
		boolean isFirstLine
	) {
		if (isFirstLine) {
			addFullNumberConfig(builder);
		}
	}

	protected void addFullNumberConfig(ModularGuiLineBuilder builder) {
		builder.addSelectionScrollInput(
			0,
			75,
			(si, l) -> si.forOptions(CreateLang.translatedOptions(
				"display_source.value_list",
				"shortened",
				"full_number"
			)).titled(CreateLang.translateDirect("display_source.value_list.display")),
			"Format"
		);
	}
}
