package net.createmod.catnip.gui;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import net.createmod.catnip.config.ui.ConfigButton;
import net.createmod.catnip.gui.element.BoxElement;
import net.createmod.catnip.gui.widget.AbstractSimiWidget;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

/**
 * Asks a question on top of another screen, which stays visible behind it and comes back after the answer.
 */
public class ConfirmationScreen extends AbstractSimiScreen {
	private static final int TEXT_WIDTH = 300;
	private static final int BUTTON_WIDTH = 70;
	private static final int BUTTON_GAP = 12;
	private static final int OUTSIDE = -10000;

	private final Screen source;
	private final List<Component> text = new ArrayList<>();
	private final List<FormattedCharSequence> lines = new ArrayList<>();
	private boolean threeActions;
	private Consumer<Response> action = response -> {
	};
	private int textY;

	public enum Response {
		CONFIRM, CONFIRM_DONT_SAVE, CANCEL
	}

	public ConfirmationScreen(Screen source) {
		this.source = source;
	}

	public ConfirmationScreen addText(Component line) {
		text.add(line);
		return this;
	}

	/**
	 * Offers "Confirm" and "Cancel", and runs the action on the first.
	 */
	public ConfirmationScreen onConfirm(Runnable action) {
		this.action = response -> {
			if (response == Response.CONFIRM) {
				action.run();
			}
		};
		return this;
	}

	/**
	 * Offers "Save", "Don't Save" and "Cancel".
	 */
	public ConfirmationScreen withThreeActions(Consumer<Response> action) {
		this.action = action;
		threeActions = true;
		return this;
	}

	public void open() {
		minecraft.gui.setScreen(this);
	}

	@Override
	public Component getNarrationMessage() {
		return text.isEmpty() ? super.getNarrationMessage() : text.getFirst();
	}

	@Override
	protected void init() {
		super.init();
		source.init(width, height);
		lines.clear();
		text.forEach(line -> lines.addAll(font.split(line, Math.min(TEXT_WIDTH, width - 20))));
		int textHeight = lines.size() * (font.lineHeight + 1);
		textY = height / 2 - textHeight / 2 - 16;

		int count = threeActions ? 3 : 2;
		int x = (width - count * BUTTON_WIDTH - (count - 1) * BUTTON_GAP) / 2;
		int y = textY + textHeight + 10;
		addButton(x, y, threeActions ? "catnip.ui.save_label" : "catnip.ui.confirm_label", Response.CONFIRM);
		if (threeActions) {
			addButton(x + BUTTON_WIDTH + BUTTON_GAP, y, "catnip.ui.dont_save_label", Response.CONFIRM_DONT_SAVE);
		}
		addButton(x + (count - 1) * (BUTTON_WIDTH + BUTTON_GAP), y, "catnip.ui.cancel_label", Response.CANCEL);
	}

	private void addButton(int x, int y, String label, Response response) {
		ConfigButton button = new ConfigButton(x, y, BUTTON_WIDTH, 16, Component.translatable(label));
		button.withCallback(() -> accept(response));
		addRenderableWidget(button);
	}

	private void accept(Response response) {
		minecraft.gui.setScreen(source);
		action.accept(response);
	}

	@Override
	public void onClose() {
		accept(Response.CANCEL);
	}

	@Override
	public void tick() {
		super.tick();
		source.tick();
	}

	@Override
	protected void renderWindowBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTicks) {
		source.extractRenderState(graphics, OUTSIDE, OUTSIDE, partialTicks);
		graphics.nextStratum();
		graphics.fillGradient(0, 0, width, height, 0x70101010, 0x80101010);
	}

	@Override
	protected void renderWindow(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTicks) {
		int lineHeight = font.lineHeight + 1;
		new BoxElement().withBackground(BoxElement.COLOR_BACKGROUND_FLAT)
			.gradientBorder(AbstractSimiWidget.COLOR_DISABLED)
			.withBounds(width + 10, lines.size() * lineHeight + 39)
			.at(-5, textY - 5)
			.render(graphics);
		int y = textY;
		for (FormattedCharSequence line : lines) {
			graphics.centeredText(font, line, width / 2, y, 0xffeaeaea);
			y += lineHeight;
		}
	}

	@Override
	public void removed() {
		super.removed();
		source.removed();
	}

	@Override
	public boolean isPauseScreen() {
		return source.isPauseScreen();
	}
}
