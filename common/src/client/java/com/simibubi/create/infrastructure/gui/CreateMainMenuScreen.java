package com.simibubi.create.infrastructure.gui;

import java.net.URI;

import org.joml.Matrix3x2fStack;
import org.jspecify.annotations.Nullable;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.Create;
import com.simibubi.create.foundation.gui.AllGuiTextures;
import com.simibubi.create.foundation.utility.CreateLang;
import com.simibubi.create.platform.Services;

import net.createmod.catnip.gui.AbstractSimiScreen;
import net.createmod.catnip.config.ui.BaseConfigScreen;
import net.createmod.catnip.gui.ScreenOpener;
import net.createmod.catnip.gui.element.BoxElement;
import net.createmod.catnip.gui.element.GuiGameElement;
import net.createmod.catnip.gui.element.GuiGameElement.GuiBlockStateRenderBuilder;
import net.createmod.ponder.foundation.ui.PonderTagIndexScreen;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.ConfirmLinkScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Util;

public class CreateMainMenuScreen extends AbstractSimiScreen {
	public static final String PROJECT_LINK = "https://github.com/BlackBoxCreations/CreateBeta";
	public static final String ISSUE_TRACKER_LINK = PROJECT_LINK + "/issues";

	private static final float LARGE_SCALE = 2.5f;
	private static final int LARGE_PADDING = 48;
	private static final float SMALL_SCALE = 2;
	private static final int SMALL_PADDING = 24;

	protected final @Nullable Screen parent;
	private final GuiBlockStateRenderBuilder[] cogs = new GuiBlockStateRenderBuilder[4];
	private long firstRenderTime;

	public CreateMainMenuScreen(@Nullable Screen parent) {
		this.parent = parent;
		for (int side = 0; side < 2; side++) {
			cogs[side * 2] = GuiGameElement.of(AllBlocks.LARGE_COGWHEEL.getDefaultState()).scale(LARGE_SCALE).padding(LARGE_PADDING);
			cogs[side * 2 + 1] = GuiGameElement.of(AllBlocks.COGWHEEL.getDefaultState()).scale(SMALL_SCALE).padding(SMALL_PADDING);
		}
	}

	@Override
	protected void init() {
		super.init();
		int yStart = height / 4 + 40;
		int center = width / 2;
		addRenderableWidget(Button.builder(CreateLang.translateDirect("menu.configure"), button -> ScreenOpener.open(new BaseConfigScreen(this, Create.ID)))
			.bounds(center - 100, yStart + 8, 200, 20).build());
		Button ponder = Button.builder(CreateLang.translateDirect("menu.ponder_index"), button -> ScreenOpener.open(new PonderTagIndexScreen()))
			.bounds(center - 100, yStart + 32, 98, 20).build();
		if (parent instanceof TitleScreen) {
			ponder.active = false;
			ponder.setTooltip(Tooltip.create(CreateLang.translateDirect("menu.only_ingame")));
		}
		addRenderableWidget(ponder);
		addRenderableWidget(Button.builder(CreateLang.translateDirect("menu.report_bugs"), button -> linkTo(ISSUE_TRACKER_LINK))
			.bounds(center + 2, yStart + 32, 98, 20).build());
		addRenderableWidget(Button.builder(CreateLang.translateDirect("menu.project_page"), button -> linkTo(PROJECT_LINK))
			.bounds(center - 100, yStart + 56, 200, 20).build());
		addRenderableWidget(Button.builder(CreateLang.translateDirect("menu.return"), button -> onClose())
			.bounds(center - 100, yStart + 92, 200, 20).build());
	}

	@Override
	protected void renderWindowBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTicks) {
	}

	@Override
	protected void renderWindow(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTicks) {
		long now = Util.getMillis();
		if (firstRenderTime == 0) {
			firstRenderTime = now;
		}
		float alpha = Math.min(1, (now - firstRenderTime) / 1000f);
		float spread = 50 * ((alpha * alpha) / 2f + .5f);
		float large = LARGE_SCALE * 16 + LARGE_PADDING;
		float small = SMALL_SCALE * 16 + SMALL_PADDING;
		for (int side = 0; side < 2; side++) {
			int sign = side == 0 ? 1 : -1;
			float smallX = width / 2f + sign * (spread + 8);
			float largeX = width / 2f + sign * (spread + 52);
			cogs[side * 2].rotate(45, now / 32f * sign, 0).at(largeX - large / 2, 60 - large / 2);
			cogs[side * 2].render(graphics);
			cogs[side * 2 + 1].rotate(45, now / -16f * sign + 22.5f, 0).at(smallX - small / 2, 48 - small / 2);
			cogs[side * 2 + 1].render(graphics);
		}

		Matrix3x2fStack pose = graphics.pose();
		pose.pushMatrix();
		pose.translate(width / 2f - 32, 32);
		pose.pushMatrix();
		pose.scale(0.25f, 0.25f);
		AllGuiTextures.LOGO.render(graphics, 0, 0);
		pose.popMatrix();
		new BoxElement().withBackground(0x88_000000).flatBorder(0x01_000000).at(-32, 56, 0).withBounds(128, 11).render(graphics);
		pose.popMatrix();

		String name = Services.PLATFORM.getMod(Create.ID).map(info -> info.name()).orElse(Create.NAME);
		Component title = Component.literal(name).withStyle(ChatFormatting.BOLD)
			.append(Component.literal(" v" + Create.VERSION).withStyle(ChatFormatting.BOLD, ChatFormatting.WHITE));
		graphics.centeredText(font, title, width / 2, 89, 0xFF_E4BB67);
	}

	private void linkTo(String url) {
		ConfirmLinkScreen.confirmLinkNow(this, URI.create(url), true);
	}

	@Override
	public void onClose() {
		minecraft.gui.setScreen(parent);
	}

	@Override
	public void removed() {
		super.removed();
		for (GuiBlockStateRenderBuilder cog : cogs) {
			cog.clear();
		}
	}

	@Override
	public boolean isPauseScreen() {
		return true;
	}
}
