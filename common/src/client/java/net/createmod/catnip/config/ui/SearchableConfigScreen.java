package net.createmod.catnip.config.ui;

import java.util.List;

import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.platform.InputConstants;

import net.createmod.catnip.gui.UIRenderHelper;
import net.createmod.catnip.gui.widget.AbstractSimiWidget;
import net.createmod.ponder.enums.PonderGuiTextures;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;

/**
 * A config screen with a list in the middle, a search field below and a button that goes back on the left.
 */
public abstract class SearchableConfigScreen extends ConfigScreen {
	protected @Nullable ConfigScreenList list;
	private @Nullable EditBox search;

	protected SearchableConfigScreen(@Nullable Screen parent) {
		super(parent);
	}

	/**
	 * The rows to show for what has been searched for, or all of them if that is empty.
	 */
	protected abstract List<ConfigScreenList.Entry> createEntries(String query);

	protected abstract Component getHeading();

	protected int getListWidth() {
		return Math.min(width - 80, 300);
	}

	protected int getListLeft() {
		return (width - getListWidth()) / 2;
	}

	/**
	 * Adds a button left or right of the list, some pixels below the middle of the screen.
	 */
	protected ConfigButton addSideButton(boolean left, int offset, PonderGuiTextures icon, String label, Runnable action) {
		int x = left ? getListLeft() - 30 : getListLeft() + getListWidth() + 10;
		Component name = Component.translatable(label);
		ConfigButton button = new ConfigButton(x, height / 2 + offset, 20, 20, name).withIcon(icon);
		button.withCallback(action);
		button.getToolTip().add(name);
		return addRenderableWidget(button);
	}

	@Override
	protected void init() {
		super.init();
		double scroll = list == null ? 0 : list.scrollAmount();
		String query = search == null ? "" : search.getValue();

		list = addRenderableWidget(new ConfigScreenList(minecraft, getListLeft(), 35, getListWidth(), height - 80));
		search = addRenderableWidget(new EditBox(font, getListLeft(), height - 35, getListWidth(), 20, Component.translatable("catnip.ui.search_hint")));
		search.setHint(Component.translatable("catnip.ui.search_hint"));
		search.setMaxLength(256);
		search.setValue(query);
		search.setResponder(text -> {
			fillList(text);
			list.setScrollAmount(0);
		});
		fillList(query);
		list.setScrollAmount(scroll);
		addSideButton(true, 65, PonderGuiTextures.ICON_CONFIG_BACK, "catnip.ui.go_back_button", this::goBack);
	}

	private void fillList(String query) {
		List<ConfigScreenList.Entry> entries = createEntries(query.strip());
		list.replaceEntries(entries);
		search.setTextColor((entries.isEmpty() ? AbstractSimiWidget.COLOR_FAIL : UIRenderHelper.COLOR_TEXT).getFirst().getRGB());
	}

	@Override
	protected void renderWindow(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTicks) {
		graphics.centeredText(font, getHeading(), width / 2, 15, UIRenderHelper.COLOR_TEXT.getFirst().getRGB());
	}

	@Override
	public boolean keyPressed(KeyEvent input) {
		if (input.key() == InputConstants.KEY_F && input.hasControlDown() && search != null) {
			setFocused(search);
			return true;
		}
		return super.keyPressed(input);
	}
}
