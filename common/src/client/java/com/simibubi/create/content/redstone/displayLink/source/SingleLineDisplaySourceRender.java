package com.simibubi.create.content.redstone.displayLink.source;

import com.google.common.collect.ImmutableList;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.api.behaviour.display.DisplaySourceRender;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext;
import com.simibubi.create.content.redstone.displayLink.source.SingleLineDisplaySource;
import com.simibubi.create.foundation.gui.ModularGuiLineBuilder;
import com.simibubi.create.foundation.utility.CreateLang;

import net.minecraft.ChatFormatting;

public class SingleLineDisplaySourceRender implements DisplaySourceRender {
	@Override
	public void initConfigurationWidgets(
		DisplaySource source,
		DisplayLinkContext context,
		ModularGuiLineBuilder builder,
		boolean isFirstLine
	) {
		if (isFirstLine && ((SingleLineDisplaySource) source).allowsLabeling(context)) {
			addLabelingTextBox(builder);
		}
	}

	protected void addLabelingTextBox(ModularGuiLineBuilder builder) {
		builder.addTextInput(
			0, 137, (e, t) -> {
				e.setValue("");
				t.withTooltip(ImmutableList.of(
					CreateLang.translateDirect("display_source.label").withStyle(s -> s.withColor(0x5391E1)),
					CreateLang.translateDirect("gui.schedule.lmb_edit")
						.withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC)
				));
			}, "Label"
		);
	}
}
