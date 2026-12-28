package net.createmod.catnip.config.ui;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

import org.jspecify.annotations.Nullable;

import net.createmod.catnip.config.ConfigRegistry;
import net.createmod.catnip.config.ui.entries.OpenEntry;
import net.createmod.catnip.gui.ScreenOpener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * Lists every mod whose settings can be changed with these screens.
 */
public class ConfigModListScreen extends SearchableConfigScreen {
	private record Mod(String id, String name) {
	}

	private final List<Mod> mods = new ArrayList<>();

	public ConfigModListScreen(@Nullable Screen parent) {
		super(parent);
		for (String id : ConfigRegistry.getModIds()) {
			mods.add(new Mod(id, BaseConfigScreen.getModName(id)));
		}
		mods.sort(Comparator.comparing(Mod::name, String.CASE_INSENSITIVE_ORDER));
	}

	@Override
	protected List<ConfigScreenList.Entry> createEntries(String query) {
		String wanted = query.toLowerCase(Locale.ROOT);
		List<ConfigScreenList.Entry> entries = new ArrayList<>();
		for (Mod mod : mods) {
			if (mod.id.contains(wanted) || mod.name.toLowerCase(Locale.ROOT).contains(wanted)) {
				Component name = Component.literal(mod.name);
				OpenEntry entry = new OpenEntry(mod.name, name, () -> ScreenOpener.open(new BaseConfigScreen(this, mod.id)));
				entry.addTooltip(name);
				entries.add(entry);
			}
		}
		return entries;
	}

	@Override
	protected Component getHeading() {
		return Component.translatable("catnip.ui.other_mods_config_button_label");
	}
}
