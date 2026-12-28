package com.simibubi.create.infrastructure.gui;

import java.net.URI;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.mojang.blaze3d.Blaze3D;
import com.simibubi.create.Create;
import com.simibubi.create.foundation.assets.AssetError;
import com.simibubi.create.foundation.assets.AssetFolder;
import com.simibubi.create.foundation.assets.CreateAssets;
import com.simibubi.create.foundation.assets.CreateAssets.Need;
import com.simibubi.create.foundation.assets.CreateAssets.Problem;
import com.simibubi.create.foundation.assets.CreateAssets.Progress;
import com.simibubi.create.foundation.assets.CreateAssets.Stage;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.MultiLineTextWidget;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.client.gui.layouts.FrameLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.layouts.SpacerElement;
import net.minecraft.client.gui.screens.ConfirmLinkScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

public class AssetScreen extends Screen {
	private static final URI HELP = URI.create("https://github.com/BlackBoxCreations/CreateBeta/issues");
	private static final Logger LOGGER = LoggerFactory.getLogger("Create Beta");
	private static final SystemToast.SystemToastId TOAST = new SystemToast.SystemToastId(10000L);
	private static final String KEY = "createbeta.assets.";
	private static final int BUTTON_WIDTH = 150;
	private static final int BAR_WIDTH = 304;
	private static final int BAR_HEIGHT = 9;
	private static final int TEXT_WIDTH = 360;
	private static final int JAR_LIST_TICKS = 10;
	private static final int MOST_ERRORS = 3;
	private static final int WHITE = 0xFFFFFFFF;
	private static final int BLACK = 0xFF000000;
	private static final long MEGABYTE = 1 << 20;

	private static boolean dismissed;

	private final Screen parent;
	private LinearLayout layout = LinearLayout.vertical();
	private @Nullable SpacerElement bar;
	private @Nullable CompletableFuture<Boolean> job;
	private @Nullable Stage stage;
	private List<AssetError> errors = List.of();
	private List<Need> needs = List.of();
	private @Nullable MultiLineTextWidget jarList;
	private int ticks;
	private boolean picking;

	public AssetScreen(Screen parent) {
		super(Component.translatable(KEY + "title"));
		this.parent = parent;
	}

	public static void tickTitle(TitleScreen title) {
		Minecraft minecraft = Minecraft.getInstance();
		if (minecraft.gui.overlay() != null || minecraft.gui.screen() != title) {
			return;
		}
		if (CreateAssets.reloadDue()) {
			reload(minecraft);
			return;
		}
		Progress progress = CreateAssets.progress();
		boolean busy = progress != null && progress.stage() != Stage.CHECKING;
		if (!dismissed && (busy || CreateAssets.problem() != null)) {
			LOGGER.info("Some assets are missing ({}), so the asset screen is showing", busy ? progress.stage() : CreateAssets.problem());
			minecraft.gui.setScreen(new AssetScreen(title));
		}
	}

	private static void reload(Minecraft minecraft) {
		CreateAssets.reloading();
		minecraft.reloadResourcePacks();
	}

	@Override
	protected void init() {
		Progress progress = CreateAssets.progress();
		job = CreateAssets.job();
		stage = progress == null ? null : progress.stage();
		errors = CreateAssets.errors();
		needs = CreateAssets.needs();
		jarList = null;
		bar = null;
		int textWidth = Math.min(width - 20, TEXT_WIDTH);
		layout = LinearLayout.vertical().spacing(4);
		layout.defaultCellSetting().alignHorizontallyCenter();
		layout.addChild(new StringWidget(heading(), font));
		layout.addChild(new MultiLineTextWidget(message(), font).setMaxWidth(textWidth).setCentered(true));
		if (!needs.isEmpty()) {
			jarList = layout.addChild(new MultiLineTextWidget(jarText(), font).setMaxWidth(textWidth).setCentered(true));
		}
		if (!errors.isEmpty()) {
			layout.addChild(new MultiLineTextWidget(errorText(), font).setMaxWidth(textWidth).setCentered(true));
		}
		if (progress != null) {
			bar = layout.addChild(new SpacerElement(Math.min(width - 20, BAR_WIDTH), BAR_HEIGHT + font.lineHeight + 6));
		}
		Problem problem = CreateAssets.problem();
		Button retry = button("retry", CreateAssets::retry, null);
		retry.active = problem != null && problem != Problem.SETUP;
		row(retry, jarButton());
		if (problem != null) {
			Button folder = button("open_folder", this::openFolder, null);
			folder.active = folder() != null;
			row(folder, button("help", () -> ConfirmLinkScreen.confirmLinkNow(this, HELP), null));
		}
		row(button("cancel", this::onClose, "cancel.tooltip"), button("quit", minecraft::stop, null));
		layout.visitWidgets(this::addRenderableWidget);
		arrange();
	}

	private void row(Button left, Button right) {
		LinearLayout row = layout.addChild(LinearLayout.horizontal().spacing(4));
		row.addChild(left);
		row.addChild(right);
	}

	private Button button(String key, Runnable action, @Nullable String tooltip) {
		Button.Builder builder = Button.builder(Component.translatable(KEY + key), button -> action.run()).width(Math.min(BUTTON_WIDTH, (width - 24) / 2));
		if (tooltip != null) {
			builder.tooltip(Tooltip.create(Component.translatable(KEY + tooltip)));
		}
		return builder.build();
	}

	private Button jarButton() {
		Button button = button("jar", this::pickJars, null);
		button.setTooltip(Tooltip.create(Component.translatable(KEY + "jar.tooltip")));
		button.active = !picking && stage != Stage.READING_JAR && CreateAssets.problem() != Problem.SETUP;
		return button;
	}

	private Component heading() {
		return stage == null ? title : Component.translatable(KEY + "title." + stage.name().toLowerCase(Locale.ROOT));
	}

	private Component message() {
		if (stage != null) {
			return switch (stage) {
				case CHECKING -> Component.translatable(KEY + "checking");
				case WAITING -> Component.translatable(KEY + "waiting");
				case DOWNLOADING, READING_JAR -> Component.translatable(KEY + "downloading", mods());
			};
		}
		Problem problem = CreateAssets.problem();
		Component cause = switch (problem == null ? Problem.DOWNLOAD : problem) {
			case SETUP -> Component.translatable(KEY + "setup");
			case DISK -> Component.translatable(KEY + "disk");
			case JAR -> Component.translatable(KEY + "jar_incomplete", CreateAssets.missingFiles(), mods());
			case DOWNLOAD, CANCELLED -> Component.translatable(KEY + "download", CreateAssets.missingFiles(), mods());
		};
		return Component.empty().append(cause).append(" ").append(Component.translatable(KEY + "reassure"));
	}

	private Component jarText() {
		MutableComponent text = Component.translatable(KEY + "jars");
		for (Need need : needs) {
			text.append("\n").append(Component.translatable(KEY + (need.missing() == 0 ? "jars.done" : "jars.missing"), need.jar(), need.missing())
				.withStyle(need.missing() == 0 ? ChatFormatting.GREEN : ChatFormatting.YELLOW));
		}
		return text;
	}

	private Component errorText() {
		return Component.literal(errors.stream().limit(MOST_ERRORS).map(error -> Component.translatable(
			KEY + "error." + error.reason().name().toLowerCase(Locale.ROOT), error.place(), error.detail()).getString())
			.collect(Collectors.joining("\n"))).withStyle(ChatFormatting.RED);
	}

	private static Component status(Progress progress) {
		if (progress.total() == 0) {
			return Component.translatable(KEY + (progress.stage() == Stage.WAITING ? "status.waiting" : "status.checking"));
		}
		Component files = Component.translatable(KEY + "status.files", progress.done(), progress.total());
		if (progress.bytes() == 0) {
			return files;
		}
		return Component.translatable(KEY + "status.bytes", files, String.format(Locale.ROOT, "%.1f", (double) progress.bytes() / MEGABYTE));
	}

	@Override
	public void tick() {
		CompletableFuture<Boolean> current = CreateAssets.job();
		if (current.isDone() && current.getNow(false)) {
			onClose();
			return;
		}
		Progress progress = CreateAssets.progress();
		if (current != job || stage != (progress == null ? null : progress.stage()) || !errors.equals(CreateAssets.errors())) {
			rebuildWidgets();
		} else if (jarList != null && ++ticks % JAR_LIST_TICKS == 0) {
			needs = CreateAssets.needs();
			jarList.setMessage(jarText());
			arrange();
		}
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		super.extractRenderState(graphics, mouseX, mouseY, partialTick);
		Progress progress = CreateAssets.progress();
		if (bar == null || progress == null) {
			return;
		}
		int left = bar.getX();
		int top = bar.getY();
		int right = left + bar.getWidth();
		int bottom = top + BAR_HEIGHT;
		graphics.fill(left, top, right, bottom, WHITE);
		graphics.fill(left + 1, top + 1, right - 1, bottom - 1, BLACK);
		if (progress.total() > 0) {
			graphics.fill(left + 2, top + 2, left + 2 + (bar.getWidth() - 4) * progress.done() / progress.total(), bottom - 2, WHITE);
		}
		graphics.centeredText(font, status(progress), left + bar.getWidth() / 2, bottom + 4, WHITE);
	}

	private void pickJars() {
		picking = true;
		rebuildWidgets();
		JarPicker.pick(Component.translatable(KEY + "jar.filter").getString()).whenComplete((files, error) -> minecraft.execute(() -> {
			picking = false;
			if (error != null) {
				LOGGER.warn("Couldn't open the file window: {}", error.toString());
				SystemToast.addOrUpdate(minecraft.gui.toastManager(), TOAST, Component.translatable(KEY + "no_picker"),
					Component.translatable(KEY + "no_picker.detail"));
			} else if (!files.isEmpty()) {
				CreateAssets.useJars(files);
			}
			if (minecraft.gui.screen() == this) {
				rebuildWidgets();
			}
		}));
	}

	@Override
	public void onFilesDrop(List<Path> files) {
		if (CreateAssets.problem() != Problem.SETUP) {
			CreateAssets.useJars(files);
		}
	}

	private String mods() {
		return needs.isEmpty() ? CreateAssets.incompleteFolders().stream().map(folder -> folder.mod().name()).collect(Collectors.joining(", "))
			: needs.stream().flatMap(need -> Stream.of(need.mods().split(", "))).distinct().collect(Collectors.joining(", "));
	}

	private static @Nullable AssetFolder folder() {
		return CreateAssets.incompleteFolders().stream().findFirst().orElseGet(() -> CreateAssets.folder(Create.ID));
	}

	private void openFolder() {
		AssetFolder folder = folder();
		if (folder != null) {
			Blaze3D.openPath(folder.path());
		}
	}

	private void arrange() {
		layout.arrangeElements();
		FrameLayout.centerInRectangle(layout, getRectangle());
	}

	@Override
	public Component getNarrationMessage() {
		return CommonComponents.joinForNarration(heading(), message(), jarText(), errorText());
	}

	@Override
	public void onClose() {
		dismissed = true;
		CreateAssets.cancel();
		minecraft.gui.setScreen(parent);
	}
}
