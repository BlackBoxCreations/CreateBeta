package net.createmod.catnip.config.ui;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.platform.Services;
import com.simibubi.create.platform.services.IPlatformHelper.ModInfo;

import net.createmod.catnip.config.Builder;
import net.createmod.catnip.config.ConfigRegistry;
import net.createmod.catnip.gui.ScreenOpener;
import net.createmod.catnip.gui.UIRenderHelper;
import net.createmod.catnip.gui.element.BoxElement;
import net.createmod.catnip.gui.widget.AbstractSimiWidget;
import net.createmod.ponder.enums.PonderGuiTextures;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * The first config screen of a mod, for every mod that makes its config files with {@link Builder#create}.
 */
public class BaseConfigScreen extends ConfigScreen {
	private static final int BUTTON_WIDTH = 200;
	private static final int TITLE_COLOR = 0xffc69fbc;

	private final String modId;

	public BaseConfigScreen(@Nullable Screen parent, String modId) {
		super(parent);
		this.modId = modId;
	}

	public static String getModName(String modId) {
		return Services.PLATFORM.getMod(modId).map(ModInfo::name).orElse(modId);
	}

	@Override
	protected void init() {
		super.init();
		int y = height / 2 - 45;
		addConfigButton(y, "catnip.ui.client_config_button_label", ConfigRegistry.CLIENT);
		addConfigButton(y + 30, "catnip.ui.common_config_button_label", ConfigRegistry.COMMON);
		addConfigButton(y + 60, "catnip.ui.server_config_button_label", ConfigRegistry.SERVER);

		if (!(parent instanceof ConfigModListScreen)) {
			addButton(y + 120, "catnip.ui.other_mods_config_button_label").withCallback(() -> ScreenOpener.open(new ConfigModListScreen(this)));
		}

		Component back = Component.translatable("catnip.ui.go_back_button");
		ConfigButton goBack = new ConfigButton(width / 2 - 134, height / 2, 20, 20, back).withIcon(PonderGuiTextures.ICON_CONFIG_BACK);
		goBack.withCallback(this::goBack);
		goBack.getToolTip().add(back);
		addRenderableWidget(goBack);
	}

	private ConfigButton addButton(int y, String label) {
		return addRenderableWidget(new ConfigButton((width - BUTTON_WIDTH) / 2, y, BUTTON_WIDTH, 16, Component.translatable(label)));
	}

	private void addConfigButton(int y, String label, String type) {
		ConfigButton button = addButton(y, label);
		Builder builder = ConfigRegistry.find(modId, type);
		if (builder == null) {
			button.active = false;
			button.updateGradientFromState();
			return;
		}
		button.withCallback(() -> {
			if (type.equals(ConfigRegistry.SERVER) && minecraft.level == null) {
				builder.reload(null);
			}
			ScreenOpener.open(new SubMenuConfigScreen(this, new ConfigEditor(modId, type, builder)));
		});
	}

	@Override
	protected void renderWindow(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTicks) {
		int top = Math.max(4, height / 2 - 110);
		new BoxElement().withBackground(BoxElement.COLOR_BACKGROUND_TRANSPARENT)
			.gradientBorder(AbstractSimiWidget.COLOR_IDLE)
			.withBounds(width + 10, 39)
			.at(-5, top)
			.render(graphics);
		graphics.centeredText(font, Component.translatable("catnip.ui.other_mods_config_title"), width / 2, top + 5, UIRenderHelper.COLOR_TEXT_STRONG_ACCENT.getFirst().getRGB());
		graphics.pose().pushMatrix();
		graphics.pose().translate(width / 2f, top + 17);
		graphics.pose().scale(2, 2);
		graphics.centeredText(font, getModName(modId), 0, 0, TITLE_COLOR);
		graphics.pose().popMatrix();
	}
}
