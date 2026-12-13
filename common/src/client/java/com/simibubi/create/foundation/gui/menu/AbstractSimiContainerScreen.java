package com.simibubi.create.foundation.gui.menu;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.foundation.gui.AllGuiTextures;

import net.createmod.catnip.animation.AnimationTickHolder;
import net.createmod.catnip.gui.TickableGuiEventListener;
import net.createmod.catnip.gui.widget.AbstractSimiWidget;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.Holder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;

public abstract class AbstractSimiContainerScreen<T extends AbstractContainerMenu> extends AbstractContainerScreen<T> {
	private static @Nullable ExclusionZoneSync exclusionZoneSync;
	protected int windowXOffset, windowYOffset;
	/**
	 * The slot under the mouse this frame. Screens with slots that aren't real menu slots may point this at one of
	 * theirs while rendering, and it gets the usual item tooltip.
	 */
	protected @Nullable Slot hoveredSlot;

	public AbstractSimiContainerScreen(T container, Inventory inv, Component title, int imageWidth, int imageHeight) {
		super(container, inv, title, imageWidth, imageHeight);
	}

	public int getGuiLeft() {
		return leftPos;
	}

	public int getGuiTop() {
		return topPos;
	}

	/**
	 * This method must be called before {@code super.init()}!
	 */
	protected void setWindowOffset(int xOffset, int yOffset) {
		windowXOffset = xOffset;
		windowYOffset = yOffset;
	}

	@Override
	protected void init() {
		super.init();
		leftPos += windowXOffset;
		topPos += windowYOffset;
		updateSlotWidgets();
	}

	@Override
	protected void updateSlotWidgets() {
		SlotWidget.TooltipProvider tooltips = new SlotWidget.TooltipProvider() {
			@Override
			public Tooltip forFilledSlot(Slot slot, ItemStack contents) {
				return Tooltip.createForItem(getSlotTooltip(slot), contents);
			}

			@Override
			public @Nullable Tooltip forEmptySlot(Slot slot) {
				List<Component> lines = getSlotTooltip(slot);
				return lines.isEmpty() ? null : Tooltip.createForItem(lines, ItemStack.EMPTY);
			}
		};
		List<SlotWidget> widgets = new ArrayList<>();
		for (Slot slot : menu.slots) {
			widgets.add(new SlotWidget(slot, minecraft, imageWidth, leftPos, topPos, tooltips));
		}
		setSlotWidgets(widgets);
	}

	/**
	 * Tooltip lines for one of this screen's slots, empty for none. By default that's the item's own tooltip, and
	 * nothing for an empty slot.
	 */
	protected List<Component> getSlotTooltip(Slot slot) {
		return slot.hasItem() ? getTooltipFromContainerItem(slot.getItem()) : List.of();
	}

	protected List<Component> getTooltipFromContainerItem(ItemStack stack) {
		return getTooltipFromItem(minecraft, stack);
	}

	@Override
	public void init(int width, int height) {
		super.init(width, height);
		if (exclusionZoneSync != null) {
			exclusionZoneSync.set(getExtraAreas());
		}
	}

	@Override
	public void resize(int width, int height) {
		super.resize(width, height);
		if (exclusionZoneSync != null) {
			exclusionZoneSync.set(getExtraAreas());
		}
	}

	@Override
	public void removed() {
		super.removed();
		if (exclusionZoneSync != null) {
			exclusionZoneSync.clear();
		}
	}

	@Override
	protected void containerTick() {
		for (GuiEventListener listener : children()) {
			if (listener instanceof TickableGuiEventListener tickable) {
				tickable.tick();
			}
		}
	}

	@SuppressWarnings("unchecked")
	protected <W extends GuiEventListener & Renderable & NarratableEntry> void addRenderableWidgets(W... widgets) {
		for (W widget : widgets) {
			addRenderableWidget(widget);
		}
	}

	protected <W extends GuiEventListener & Renderable & NarratableEntry> void addRenderableWidgets(Collection<W> widgets) {
		for (W widget : widgets) {
			addRenderableWidget(widget);
		}
	}

	/**
	 * Adds something that only draws, such as a tooltip area, without making it clickable or focusable.
	 */
	protected <R extends Renderable> R addRenderableOnly(R renderable) {
		renderables.add(renderable);
		return renderable;
	}

	protected void removeWidgets(GuiEventListener... widgets) {
		for (GuiEventListener widget : widgets) {
			removeWidget(widget);
		}
	}

	protected void removeWidgets(Collection<? extends GuiEventListener> widgets) {
		for (GuiEventListener widget : widgets) {
			removeWidget(widget);
		}
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics) {
		int mouseX = graphics.mouseX();
		int mouseY = graphics.mouseY();
		float partialTicks = graphics.partialTicks();
		partialTicks = AnimationTickHolder.getPartialTicksUI(minecraft.getDeltaTracker());
		SlotWidget hovered = getHoveredSlot();
		hoveredSlot = hovered != null ? hovered.slot() : null;

		super.extractRenderState(graphics);

		renderForeground(graphics, mouseX, mouseY, partialTicks);
	}

	@Override
	protected void extractLabels(GuiGraphicsExtractor graphics) {
	}

	/**
	 * Shows the tooltip of {@link #hoveredSlot} when no slot widget has shown one already.
	 */
	protected void extractTooltip(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		if (hoveredSlot == null || !hoveredSlot.hasItem() || !menu.getCarried().isEmpty()) {
			return;
		}
		ItemStack stack = hoveredSlot.getItem();
		graphics.setTooltipForNextFrame(font, getSlotTooltip(hoveredSlot), stack.getTooltipImage(), mouseX, mouseY);
	}

	protected void renderForeground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTicks) {
		extractTooltip(graphics, mouseX, mouseY);
		for (Renderable widget : renderables) {
			if (widget instanceof AbstractSimiWidget simiWidget && simiWidget.isMouseOver(mouseX, mouseY)) {
				List<Component> tooltip = simiWidget.getToolTip();
				if (tooltip.isEmpty()) {
					continue;
				}
				int ttx = simiWidget.lockedTooltipX == -1 ? mouseX : simiWidget.lockedTooltipX + simiWidget.getX();
				int tty = simiWidget.lockedTooltipY == -1 ? mouseY : simiWidget.lockedTooltipY + simiWidget.getY();
				graphics.setComponentTooltipForNextFrame(font, tooltip, ttx, tty);
			}
		}
	}

	public int getLeftOfCentered(int textureWidth) {
		return leftPos - windowXOffset + (imageWidth - textureWidth) / 2;
	}

	public void renderPlayerInventory(GuiGraphicsExtractor graphics, int x, int y) {
		AllGuiTextures.PLAYER_INVENTORY.render(graphics, x, y);
		graphics.text(font, playerInventoryTitle, x + 8, y + 6, 0xFF404040, false);
	}

	@Override
	public boolean keyPressed(KeyEvent input) {
		if (getFocused() instanceof EditBox editBox && !input.isEscape()) {
			return editBox.keyPressed(input);
		}
		return super.keyPressed(input);
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent click, boolean doubled) {
		if (getFocused() != null && !getFocused().isMouseOver(click.x(), click.y())) {
			setFocused(null);
		}
		return super.mouseClicked(click, doubled);
	}

	@Override
	@Nullable
	public GuiEventListener getFocused() {
		GuiEventListener focused = super.getFocused();
		if (focused instanceof AbstractWidget && !focused.isFocused()) {
			focused = null;
		}
		setFocused(focused);
		return focused;
	}

	/**
	 * Used for moving JEI out of the way of extra things like block renders.
	 *
	 * @return the space that the GUI takes up outside the normal rectangle defined
	 * by {@link ContainerScreen}.
	 */
	public List<Rect2i> getExtraAreas() {
		return Collections.emptyList();
	}

	@Deprecated
	protected void debugWindowArea(GuiGraphicsExtractor graphics) {
		graphics.fill(leftPos + imageWidth, topPos + imageHeight, leftPos, topPos, 0xD3D3D3D3);
	}

	@Deprecated
	protected void debugExtraAreas(GuiGraphicsExtractor graphics) {
		for (Rect2i area : getExtraAreas()) {
			graphics.fill(
				area.getX() + area.getWidth(),
				area.getY() + area.getHeight(),
				area.getX(),
				area.getY(),
				0xD3D3D3D3
			);
		}
	}

	protected void playUiSound(SoundEvent sound, float volume, float pitch) {
		playUiSound(Holder.direct(sound), volume, pitch);
	}

	protected void playUiSound(Holder<SoundEvent> sound, float volume, float pitch) {
		Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(sound, pitch, volume * 0.25f));
	}

	public static ItemStack getStack(RegistryFriendlyByteBuf extraData) {
		return ItemStack.STREAM_CODEC.decode(extraData);
	}

	@SuppressWarnings("unchecked")
	@Nullable
	public static <T extends BlockEntity> T getBlockEntity(Minecraft mc, RegistryFriendlyByteBuf extraData) {
		ClientLevel world = mc.level;
		if (world == null) {
			return null;
		}
		return (T) world.getBlockEntity(extraData.readBlockPos());
	}

	public static void setExclusionZoneSync(ExclusionZoneSync exclusionZoneSync) {
		AbstractSimiContainerScreen.exclusionZoneSync = exclusionZoneSync;
	}
}
