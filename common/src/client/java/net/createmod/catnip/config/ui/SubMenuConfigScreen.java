package net.createmod.catnip.config.ui;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.infrastructure.packet.c2s.EditServerConfigPacket;

import net.createmod.catnip.config.ConfigEntry;
import net.createmod.catnip.config.ConfigRegistry;
import net.createmod.catnip.config.ConfigSection;
import net.createmod.catnip.config.ui.entries.BooleanEntry;
import net.createmod.catnip.config.ui.entries.EnumEntry;
import net.createmod.catnip.config.ui.entries.NumberEntry;
import net.createmod.catnip.config.ui.entries.OpenEntry;
import net.createmod.catnip.config.ui.entries.TextEntry;
import net.createmod.catnip.gui.ConfirmationScreen;
import net.createmod.catnip.gui.ConfirmationScreen.Response;
import net.createmod.catnip.gui.ScreenOpener;
import net.createmod.catnip.gui.widget.AbstractSimiWidget;
import net.createmod.catnip.lang.FontHelper;
import net.createmod.catnip.lang.FontHelper.Palette;
import net.createmod.catnip.platform.CatnipServices;
import net.createmod.ponder.enums.PonderGuiTextures;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

/**
 * Shows one section of a config file. Changes are kept in the {@link ConfigEditor} while moving between sections, until
 * they are saved or discarded.
 */
public class SubMenuConfigScreen extends SearchableConfigScreen {
	private final ConfigEditor editor;
	private final String path;
	private @Nullable ConfigButton resetAll;
	private @Nullable ConfigButton saveChanges;
	private @Nullable ConfigButton discardChanges;

	public SubMenuConfigScreen(Screen parent, ConfigEditor editor) {
		this(parent, editor, "");
	}

	private SubMenuConfigScreen(Screen parent, ConfigEditor editor, String path) {
		super(parent);
		this.editor = editor;
		ConfigSection section = editor.getSection(path);
		this.path = section == null ? path : ConfigEditor.skipLoneSections(section).getPath();
	}

	private boolean belongsToServer() {
		return editor.getType().equals(ConfigRegistry.SERVER) && minecraft.level != null;
	}

	private boolean isEditable() {
		return !belongsToServer() || minecraft.hasSingleplayerServer()
			|| minecraft.player != null && EditServerConfigPacket.canEdit(minecraft.player);
	}

	@Override
	protected void init() {
		super.init();
		boolean editable = isEditable();
		saveChanges = addExplainedButton(true, -25, PonderGuiTextures.ICON_CONFIG_SAVE, "catnip.ui.save_changes_button", this::askToSave);
		discardChanges = addExplainedButton(true, 5, PonderGuiTextures.ICON_CONFIG_DISCARD, "catnip.ui.discard_changes_button", this::askToDiscard);
		resetAll = addExplainedButton(false, -25, PonderGuiTextures.ICON_CONFIG_RESET, "catnip.ui.reset_all_button", this::askToReset);
		if (!editable) {
			resetAll.active = false;
			resetAll.updateGradientFromState();
		}
		updateButtons();

		if (belongsToServer() && !minecraft.hasSingleplayerServer()) {
			String key = editable ? "catnip.ui.server_config_unlocked" : "catnip.ui.server_config_locked";
			ConfigButton lock = addSideButton(false, 5, editable ? PonderGuiTextures.ICON_CONFIG_UNLOCKED : PonderGuiTextures.ICON_CONFIG_LOCKED, key, () -> {
			});
			lock.withBorderColors(editable ? AbstractSimiWidget.COLOR_SUCCESS : AbstractSimiWidget.COLOR_FAIL);
			lock.getToolTip().set(0, Component.translatable(key).withStyle(ChatFormatting.BOLD));
			lock.getToolTip().addAll(FontHelper.cutTextComponent(Component.translatable(key + "_tooltip"), Palette.ALL_GRAY));
		}
	}

	private ConfigButton addExplainedButton(boolean left, int offset, PonderGuiTextures icon, String key, Runnable action) {
		ConfigButton button = addSideButton(left, offset, icon, key, action);
		button.getToolTip().addAll(FontHelper.cutTextComponent(Component.translatable(key + "_tooltip"), Palette.ALL_GRAY));
		return button;
	}

	private void updateButtons() {
		boolean changed = editor.getChangeCount() > 0;
		saveChanges.setEnabled(changed);
		discardChanges.setEnabled(changed);
	}

	@Override
	public void tick() {
		super.tick();
		updateButtons();
	}

	@Override
	protected List<ConfigScreenList.Entry> createEntries(String query) {
		List<ConfigScreenList.Entry> rows = new ArrayList<>();
		ConfigSection section = editor.getSection(path);
		if (section == null) {
			return rows;
		}
		boolean editable = isEditable();
		if (!query.isEmpty()) {
			ConfigEditor.search(section, query).forEach(entry -> rows.add(createEntry(entry, editable)));
			return rows;
		}
		section.getSections().stream()
			.sorted(Comparator.comparing(inner -> ConfigEditor.toHumanReadable(inner.getName())))
			.forEach(inner -> rows.add(createSection(inner)));
		section.getEntries().stream()
			.sorted(Comparator.comparing(entry -> ConfigEditor.toHumanReadable(entry.getName())))
			.forEach(entry -> rows.add(createEntry(entry, editable)));
		return rows;
	}

	private ConfigScreenList.Entry createSection(ConfigSection section) {
		String label = ConfigEditor.toHumanReadable(section.getName());
		Component name = Component.literal(label);
		OpenEntry entry = new OpenEntry(label, name, () -> ScreenOpener.open(new SubMenuConfigScreen(this, editor, section.getPath())));
		entry.addTooltip(name);
		for (String line : ConfigMetadata.of(section.getComments()).lines()) {
			FontHelper.cutTextComponent(Component.literal(line.equals(".") ? " " : line), Palette.ALL_GRAY).forEach(entry::addTooltip);
		}
		return entry;
	}

	@SuppressWarnings({"unchecked", "rawtypes"})
	private ConfigScreenList.Entry createEntry(ConfigEntry<?> entry, boolean editable) {
		return switch (entry.getDefault()) {
			case Boolean ignored -> new BooleanEntry(editor, (ConfigEntry<Boolean>) entry, editable);
			case Enum<?> ignored -> new EnumEntry(editor, entry, editable);
			case Number ignored -> new NumberEntry<>(editor, (ConfigEntry<? extends Number>) entry, editable);
			default -> new TextEntry<>(editor, entry, editable);
		};
	}

	private void askToSave() {
		addWarnings(new ConfirmationScreen(this)
			.addText(describeChanges("catnip.ui.saving_changes_message", "catnip.ui.changed_values")))
			.onConfirm(this::save)
			.open();
	}

	private void askToDiscard() {
		new ConfirmationScreen(this)
			.addText(describeChanges("catnip.ui.discarding_changes_message", "catnip.ui.value_changes"))
			.onConfirm(editor::discard)
			.open();
	}

	private void askToReset() {
		new ConfirmationScreen(this)
			.addText(Component.translatable("catnip.ui.resetting_changes_message", editor.getType()))
			.onConfirm(editor::resetAll)
			.open();
	}

	private void askBeforeLeaving() {
		if (editor.getChangeCount() == 0) {
			openParent();
			return;
		}
		addWarnings(new ConfirmationScreen(this)
			.addText(describeChanges("catnip.ui.leaving_with_changes_message", "catnip.ui.value_changes")))
			.withThreeActions(response -> {
				if (response == Response.CANCEL) {
					return;
				}
				if (response == Response.CONFIRM) {
					save();
				}
				editor.discard();
				openParent();
			})
			.open();
	}

	private Component describeChanges(String key, String noun) {
		int count = editor.getChangeCount();
		return Component.translatable(key, count, Component.translatable(noun + (count == 1 ? "_singular" : "_plural")));
	}

	private ConfirmationScreen addWarnings(ConfirmationScreen screen) {
		List<ConfigMetadata> changed = editor.getChangedMetadata();
		if (changed.stream().anyMatch(ConfigMetadata::requiresRelog)) {
			screen.addText(CommonComponents.SPACE).addText(Component.translatable("catnip.ui.relog_required_message"));
		}
		if (changed.stream().anyMatch(ConfigMetadata::requiresRestart)) {
			screen.addText(CommonComponents.SPACE).addText(Component.translatable("catnip.ui.restart_required_message"));
		}
		return screen;
	}

	private void save() {
		if (!isEditable()) {
			editor.discard();
			return;
		}
		List<ConfigMetadata> changed = editor.getChangedMetadata();
		editor.save(belongsToServer() ? this::sendToServer : null);
		if (minecraft.player == null) {
			return;
		}
		for (ConfigMetadata metadata : changed) {
			String command = metadata.annotations().get("Execute");
			if (command != null && command.startsWith("/")) {
				minecraft.player.connection.sendCommand(command.substring(1));
			}
		}
	}

	private void sendToServer(Map<String, String> values) {
		Map<String, String> batch = new LinkedHashMap<>();
		values.forEach((path, value) -> {
			batch.put(path, value);
			if (batch.size() == EditServerConfigPacket.MAX_VALUES) {
				CatnipServices.NETWORK.sendToServer(new EditServerConfigPacket(editor.getModId(), new LinkedHashMap<>(batch)));
				batch.clear();
			}
		});
		if (!batch.isEmpty()) {
			CatnipServices.NETWORK.sendToServer(new EditServerConfigPacket(editor.getModId(), batch));
		}
	}

	@Override
	protected Component getHeading() {
		String heading = BaseConfigScreen.getModName(editor.getModId()) + " > " + editor.getType();
		if (!path.isEmpty()) {
			heading += " > " + ConfigEditor.toHumanReadable(path.substring(path.lastIndexOf('.') + 1));
		}
		return Component.literal(heading);
	}

	@Override
	protected void goBack() {
		if (parent instanceof SubMenuConfigScreen) {
			openParent();
		} else {
			askBeforeLeaving();
		}
	}
}
