package com.simibubi.create.infrastructure.gui;

import java.util.List;
import java.util.function.Consumer;

import com.simibubi.create.AllItems;
import com.simibubi.create.infrastructure.config.AllConfigsClient;

import net.createmod.catnip.gui.ScreenOpener;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.world.item.ItemStack;

/**
 * The goggles button next to a title or pause menu button that opens Create's menu. Which button it sits beside is set
 * in the client config.
 */
public class OpenCreateMenuButton extends Button {
	private static final List<Row> MAIN_MENU = List.of(
		new Row("menu.singleplayer"),
		new Row("menu.multiplayer"),
		new Row("fml.menu.mods", "menu.online"),
		new Row("narrator.button.language", "narrator.button.accessibility")
	);
	private static final List<Row> INGAME_MENU = List.of(
		new Row("menu.returnToGame"),
		new Row("gui.advancements", "gui.stats"),
		new Row("menu.sendFeedback", "menu.reportBugs"),
		new Row("menu.options", "menu.shareToLan"),
		new Row("menu.returnToMenu")
	);

	private ItemStack icon;

	public OpenCreateMenuButton(int x, int y) {
		super(x, y, 20, 20, CommonComponents.EMPTY, OpenCreateMenuButton::click, DEFAULT_NARRATION);
	}

	@Override
	protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTicks) {
		extractDefaultSprite(graphics);
		if (icon == null) {
			icon = goggles();
		}
		graphics.item(icon, getX() + 2, getY() + 2);
	}

	/**
	 * Item components are only bound once a world's data loads, so on the title screen the stack carries just the
	 * goggles' model, which is all drawing it needs.
	 */
	private static ItemStack goggles() {
		if (AllItems.GOGGLES.get().builtInRegistryHolder().areComponentsBound()) {
			return AllItems.GOGGLES.asStack();
		}
		DataComponentMap model = DataComponentMap.builder()
			.set(DataComponents.ITEM_MODEL, BuiltInRegistries.ITEM.getKey(AllItems.GOGGLES.get()))
			.build();
		return new ItemStack(Holder.direct(AllItems.GOGGLES.get(), model));
	}

	private static void click(Button button) {
		Minecraft minecraft = Minecraft.getInstance();
		ScreenOpener.open(new CreateMainMenuScreen(minecraft.gui.screen()));
	}

	/**
	 * Adds the button to a freshly built title or pause screen, next to the configured row's button.
	 */
	public static void addTo(Screen screen, List<? extends GuiEventListener> children, Consumer<OpenCreateMenuButton> add) {
		List<Row> menu;
		int row;
		int offsetX;
		if (screen instanceof TitleScreen) {
			menu = MAIN_MENU;
			row = AllConfigsClient.client().mainMenuConfigButtonRow.get();
			offsetX = AllConfigsClient.client().mainMenuConfigButtonOffsetX.get();
		} else if (screen instanceof PauseScreen) {
			menu = INGAME_MENU;
			row = AllConfigsClient.client().ingameMenuConfigButtonRow.get();
			offsetX = AllConfigsClient.client().ingameMenuConfigButtonOffsetX.get();
		} else {
			return;
		}
		if (row <= 0 || row > menu.size()) {
			return;
		}
		boolean onLeft = offsetX < 0;
		Row target = menu.get(row - 1);
		String message = I18n.get(onLeft ? target.left() : target.right());
		for (GuiEventListener child : children) {
			if (child instanceof AbstractWidget widget && widget.getMessage().getString().equals(message)) {
				add.accept(new OpenCreateMenuButton(widget.getX() + offsetX + (onLeft ? -20 : widget.getWidth()), widget.getY()));
				return;
			}
		}
	}

	private record Row(String left, String right) {
		Row(String center) {
			this(center, center);
		}
	}
}
