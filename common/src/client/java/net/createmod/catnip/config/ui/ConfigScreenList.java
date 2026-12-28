package net.createmod.catnip.config.ui;

import java.util.ArrayList;
import java.util.List;

import org.jspecify.annotations.Nullable;

import net.createmod.catnip.animation.AnimationTickHolder;
import net.createmod.catnip.animation.LerpedFloat;
import net.createmod.catnip.gui.TickableGuiEventListener;
import net.createmod.catnip.gui.UIRenderHelper;
import net.createmod.catnip.theme.Color;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.ContainerObjectSelectionList;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.network.chat.Component;

public class ConfigScreenList extends ContainerObjectSelectionList<ConfigScreenList.Entry> implements TickableGuiEventListener {
	public static final int ROW_HEIGHT = 40;
	private static final Color SHADE = new Color(0x60_000000, true).setImmutable();

	public ConfigScreenList(Minecraft minecraft, int x, int y, int width, int height) {
		super(minecraft, width, height, y, ROW_HEIGHT);
		setX(x);
	}

	@Override
	public void tick() {
		children().forEach(Entry::tick);
	}

	@Override
	public int getRowWidth() {
		return width - 16;
	}

	@Override
	protected int scrollBarX() {
		return getRight() - 6;
	}

	@Override
	protected boolean entriesCanBeSelected() {
		return false;
	}

	@Override
	protected void extractListBackground(GuiGraphicsExtractor graphics) {
		Color clear = Color.TRANSPARENT_BLACK;
		int centerX = getX() + width / 2;
		int centerY = getY() + height / 2;
		UIRenderHelper.angledGradient(graphics, 90, centerX, getY(), width, 5, SHADE, clear);
		UIRenderHelper.angledGradient(graphics, -90, centerX, getBottom(), width, 5, SHADE, clear);
		UIRenderHelper.angledGradient(graphics, 0, getX(), centerY, height, 5, SHADE, clear);
		UIRenderHelper.angledGradient(graphics, 180, getRight(), centerY, height, 5, SHADE, clear);
	}

	@Override
	protected void extractListSeparators(GuiGraphicsExtractor graphics) {
	}

	/**
	 * Rows can stick out of the list while scrolling, so the mouse only counts for them inside of it.
	 */
	@Override
	protected void extractListItems(GuiGraphicsExtractor graphics) {
		if (isMouseOver(graphics.mouseX(), graphics.mouseY())) {
			super.extractListItems(graphics);
		} else {
			graphics.extractWithoutMouse(() -> super.extractListItems(graphics));
		}
	}

	/**
	 * A row with a name on the left and room for widgets on the right.
	 */
	public abstract static class Entry extends ContainerObjectSelectionList.Entry<Entry> implements TickableGuiEventListener {
		private static final float LABEL_WIDTH = 0.4f;

		protected final Font font = Minecraft.getInstance().font;
		protected final String label;
		protected final List<Component> tooltip = new ArrayList<>();
		protected @Nullable String unit;
		private final List<AbstractWidget> widgets = new ArrayList<>();
		private final LerpedFloat changeAnimation = LerpedFloat.linear().startWithValue(0);
		private final LerpedFloat highlight = LerpedFloat.linear().startWithValue(0);

		protected Entry(String label) {
			this.label = label;
		}

		protected <W extends AbstractWidget> W addWidget(W widget) {
			widgets.add(widget);
			return widget;
		}

		@Override
		public List<? extends GuiEventListener> children() {
			return widgets;
		}

		@Override
		public List<? extends NarratableEntry> narratables() {
			return widgets;
		}

		@Override
		public void tick() {
			changeAnimation.chase(isChanged() ? 1 : 0, .5f, LerpedFloat.Chaser.EXP);
			changeAnimation.tickChaser();
			highlight.tickChaser();
			for (AbstractWidget widget : widgets) {
				if (widget instanceof TickableGuiEventListener tickable) {
					tickable.tick();
				}
			}
		}

		protected boolean isChanged() {
			return false;
		}

		/**
		 * The color of the streak on the right while the setting has an unsaved change, or null for none.
		 */
		protected @Nullable Color getChangeColor() {
			return null;
		}

		/**
		 * Lets the row light up for a moment.
		 */
		protected void flash() {
			highlight.startWithValue(1).chase(0, 0.1f, LerpedFloat.Chaser.LINEAR);
		}

		protected int getLabelWidth() {
			return (int) (getContentWidth() * LABEL_WIDTH) + 30;
		}

		protected boolean isOverLabel(double mouseX, double mouseY) {
			int x = getContentX();
			int y = getContentY();
			return mouseX > x && mouseX < x + getLabelWidth() && mouseY > y + 5 && mouseY < y + getContentHeight() - 5;
		}

		/**
		 * Puts the widgets where they belong. Called before every frame.
		 */
		protected abstract void layout(int x, int y, int width, int height);

		@Override
		public void extractContent(GuiGraphicsExtractor graphics, boolean hovered) {
			int mouseX = graphics.mouseX();
			int mouseY = graphics.mouseY();
			float partialTicks = AnimationTickHolder.getPartialTicksUI(Minecraft.getInstance().getDeltaTracker());
			int x = getContentX();
			int y = getContentY();
			int width = getContentWidth();
			int height = getContentHeight();
			int middle = y + height / 2;

			float change = changeAnimation.getValue(partialTicks);
			if (change > .1f) {
				int offset = (int) (30 * (1 - change));
				Color color = getChangeColor();
				if (color != null) {
					UIRenderHelper.streak(graphics, 180, x + width + 10 + offset, middle, height - 6, 110, color);
				}
				UIRenderHelper.breadcrumbArrow(graphics, x - 10 - offset, y + 6, -20, 24, -18, new Color(0x70_ffffff, true), Color.TRANSPARENT_BLACK);
			}

			Color shade = new Color(0xdd_000000, true);
			UIRenderHelper.streak(graphics, 0, x - 10, middle, height - 6, width / 8 * 7, shade);
			UIRenderHelper.streak(graphics, 180, x + (int) (width * 1.35f) + 10, middle, height - 6, width / 8 * 7, shade);

			graphics.text(font, trimmedLabel(getLabelWidth() - 15), x + 10, middle - (unit == null ? 4 : 10), UIRenderHelper.COLOR_TEXT_STRONG_ACCENT.getFirst().getRGB());
			if (unit != null) {
				graphics.text(font, unit, x + getLabelWidth() - font.width(unit) - 5, middle + 2, UIRenderHelper.COLOR_TEXT_DARKER.getFirst().getRGB());
			}

			float glow = highlight.getValue(partialTicks);
			if (glow > .01f) {
				Color color = new Color(0xa0_ffffff, true).scaleAlpha(glow);
				UIRenderHelper.streak(graphics, 0, x - 10, middle, height - 6, 5, color);
				UIRenderHelper.streak(graphics, 180, x + width, middle, height - 6, 5, color);
				UIRenderHelper.streak(graphics, 90, x + width / 2 - 5, y + 3, width + 10, 5, color);
				UIRenderHelper.streak(graphics, -90, x + width / 2 - 5, y + height - 3, width + 10, 5, color);
			}

			layout(x, y, width, height);
			for (AbstractWidget widget : widgets) {
				widget.extractRenderState(graphics);
			}

			if (!tooltip.isEmpty() && isOverLabel(mouseX, mouseY)) {
				graphics.setComponentTooltipForNextFrame(font, tooltip, mouseX, mouseY);
			}
		}

		private String trimmedLabel(int maxWidth) {
			if (font.width(label) <= maxWidth) {
				return label;
			}
			return font.plainSubstrByWidth(label, maxWidth - font.width("...")) + "...";
		}
	}
}
