package com.simibubi.create.content.logistics.factoryBoard;

import java.util.Collections;
import java.util.List;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.AllItems;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelPosition;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelSetItemMenu;
import com.simibubi.create.content.logistics.factoryBoard.ServerFactoryPanelBehaviour;
import com.simibubi.create.foundation.gui.AllGuiTextures;
import com.simibubi.create.foundation.gui.AllIcons;
import com.simibubi.create.foundation.gui.menu.AbstractSimiContainerScreen;
import com.simibubi.create.foundation.gui.menu.MenuType;
import com.simibubi.create.foundation.gui.widget.IconButton;
import com.simibubi.create.foundation.utility.CreateLang;

import net.createmod.catnip.gui.element.GuiGameElement;
import net.createmod.catnip.gui.widget.ElementWidget;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class FactoryPanelSetItemScreen extends AbstractSimiContainerScreen<FactoryPanelSetItemMenu> {

	private IconButton confirmButton;
	private ElementWidget renderedItem;
	private List<Rect2i> extraAreas = Collections.emptyList();

	public FactoryPanelSetItemScreen(FactoryPanelSetItemMenu container, Inventory inv, Component title) {
		super(
			container,
			inv,
			title,
			AllGuiTextures.FACTORY_GAUGE_SET_ITEM.getWidth(),
			AllGuiTextures.FACTORY_GAUGE_SET_ITEM.getHeight() + AllGuiTextures.PLAYER_INVENTORY.getHeight()
		);
	}

	@Nullable
	public static FactoryPanelSetItemScreen create(
		Minecraft mc,
		MenuType<ServerFactoryPanelBehaviour> type,
		int syncId,
		Inventory inventory,
		Component title,
		RegistryFriendlyByteBuf extraData
	) {
		FactoryPanelPosition pos = FactoryPanelPosition.PACKET_CODEC.decode(extraData);
		ServerFactoryPanelBehaviour behaviour = ServerFactoryPanelBehaviour.at(mc.level, pos);
		return type.create(FactoryPanelSetItemScreen::new, syncId, inventory, title, behaviour);
	}

	@Override
	protected void init() {
		int bgHeight = AllGuiTextures.FACTORY_GAUGE_SET_ITEM.getHeight();
		super.init();
		clearWidgets();

		confirmButton = new IconButton(leftPos + imageWidth - 40, topPos + bgHeight - 25, AllIcons.I_CONFIRM);
		confirmButton.withCallback(() -> minecraft.player.closeContainer());
		addRenderableWidget(confirmButton);

		extraAreas = List.of(new Rect2i(leftPos + imageWidth, topPos + bgHeight - 30, 40, 20));

		renderedItem = new ElementWidget(
			leftPos + 180,
			topPos + 48
		).showingElement(GuiGameElement.of(AllItems.FACTORY_GAUGE.get().getDefaultInstance()).scale(3));
		addRenderableWidget(renderedItem);
	}

	@Override
	public void removed() {
		super.removed();
		renderedItem.getRenderElement().clear();
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor pGuiGraphics, int pMouseX, int pMouseY, float pPartialTick) {
		super.extractBackground(pGuiGraphics, pMouseX, pMouseY, pPartialTick);
		AllGuiTextures.FACTORY_GAUGE_SET_ITEM.render(pGuiGraphics, leftPos - 5, topPos);
		renderPlayerInventory(pGuiGraphics, leftPos + 5, topPos + 94);

		Component title = CreateLang.translate("gui.factory_panel.place_item_to_monitor").component();
		pGuiGraphics.text(
			font,
			title,
			leftPos + imageWidth / 2 - font.width(title) / 2 - 5,
			topPos + 4,
			0xFF3D3C48,
			false
		);
	}

	@Override
	public List<Rect2i> getExtraAreas() {
		return extraAreas;
	}

}
