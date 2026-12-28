package com.simibubi.create;

import java.util.IdentityHashMap;
import java.util.Map;

import com.simibubi.create.AllMenuTypes;
import com.simibubi.create.Create;
import com.simibubi.create.content.equipment.blueprint.BlueprintScreen;
import com.simibubi.create.content.equipment.toolbox.ToolboxScreen;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelSetItemScreen;
import com.simibubi.create.content.logistics.filter.AttributeFilterScreen;
import com.simibubi.create.content.logistics.filter.FilterScreen;
import com.simibubi.create.content.logistics.filter.PackageFilterScreen;
import com.simibubi.create.content.logistics.packagePort.PackagePortScreen;
import com.simibubi.create.content.logistics.redstoneRequester.RedstoneRequesterScreen;
import com.simibubi.create.content.logistics.stockTicker.StockKeeperCategoryScreen;
import com.simibubi.create.content.logistics.stockTicker.StockKeeperRequestScreen;
import com.simibubi.create.content.redstone.link.controller.LinkedControllerScreen;
import com.simibubi.create.content.schematics.cannon.SchematicannonScreen;
import com.simibubi.create.content.schematics.table.SchematicTableScreen;
import com.simibubi.create.content.trains.schedule.ScheduleScreen;
import com.simibubi.create.foundation.gui.menu.MenuType;
import com.simibubi.create.foundation.gui.menu.ScreenFactory;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;

public class AllMenuScreens {
	public static final Map<MenuType<?>, ScreenFactory<?, ?, ?>> ALL = new IdentityHashMap<>();

	@SuppressWarnings("unchecked")
	public static <T extends AbstractContainerMenu, U extends Screen & MenuAccess<T>, H> void open(
		Minecraft client,
		MenuType<H> type,
		int id,
		Component name,
		RegistryFriendlyByteBuf extraData
	) {
		Inventory inventory = client.player.getInventory();
		ScreenFactory<T, U, H> factory = (ScreenFactory<T, U, H>) ALL.get(type);
		if (factory != null) {
			U screen = factory.create(client, type, id, inventory, name, extraData);
			if (screen != null) {
				client.player.containerMenu = screen.getMenu();
				client.gui.setScreen(screen);
				return;
			}
		}
		Create.LOGGER.warn("Failed to create screen");
	}

	public static <T extends AbstractContainerMenu, U extends Screen & MenuAccess<T>, H> void register(
		MenuType<H> type,
		ScreenFactory<T, U, H> factory
	) {
		ALL.put(type, factory);
	}

	public static void register() {
		register(AllMenuTypes.SCHEDULE, ScheduleScreen::create);
		register(AllMenuTypes.LINKED_CONTROLLER, LinkedControllerScreen::create);
		register(AllMenuTypes.FILTER, FilterScreen::create);
		register(AllMenuTypes.ATTRIBUTE_FILTER, AttributeFilterScreen::create);
		register(AllMenuTypes.PACKAGE_FILTER, PackageFilterScreen::create);
		register(AllMenuTypes.REDSTONE_REQUESTER, RedstoneRequesterScreen::create);
		register(AllMenuTypes.STOCK_KEEPER_CATEGORY, StockKeeperCategoryScreen::create);
		register(AllMenuTypes.STOCK_KEEPER_REQUEST, StockKeeperRequestScreen::create);
		register(AllMenuTypes.PACKAGE_PORT, PackagePortScreen::create);
		register(AllMenuTypes.FACTORY_PANEL_SET_ITEM, FactoryPanelSetItemScreen::create);
		register(AllMenuTypes.CRAFTING_BLUEPRINT, BlueprintScreen::create);
		register(AllMenuTypes.TOOLBOX, ToolboxScreen::create);
		register(AllMenuTypes.SCHEMATIC_TABLE, SchematicTableScreen::create);
		register(AllMenuTypes.SCHEMATICANNON, SchematicannonScreen::create);
	}
}
