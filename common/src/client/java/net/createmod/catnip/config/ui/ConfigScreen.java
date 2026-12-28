package net.createmod.catnip.config.ui;

import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.platform.InputConstants;

import net.createmod.catnip.animation.Force;
import net.createmod.catnip.animation.PhysicalFloat;
import net.createmod.catnip.gui.AbstractSimiScreen;
import net.createmod.catnip.gui.ScreenOpener;
import net.createmod.catnip.gui.element.GuiGameElement;
import net.createmod.catnip.gui.element.GuiGameElement.GuiBlockStateRenderBuilder;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The look all config screens share: a dark tint over a slowly turning block that gets a push from scrolling and from
 * changing settings.
 */
public abstract class ConfigScreen extends AbstractSimiScreen {
	private static final float BLOCK_SCALE = 10;
	private static final int BLOCK_PADDING = 192;

	public static final PhysicalFloat cogSpin = PhysicalFloat.create().withLimit(10f).withDrag(0.3).addForce(new Force.Static(.2f));

	/**
	 * The block turning in the background.
	 */
	public static @Nullable BlockState backgroundBlock;

	protected final @Nullable Screen parent;
	private @Nullable GuiBlockStateRenderBuilder background;

	protected ConfigScreen(@Nullable Screen parent) {
		this.parent = parent;
	}

	protected void openParent() {
		ScreenOpener.open(parent);
	}

	@Override
	public void tick() {
		super.tick();
		cogSpin.tick();
	}

	@Override
	protected void renderWindowBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTicks) {
		if (backgroundBlock != null) {
			if (background == null) {
				background = GuiGameElement.of(backgroundBlock).scale(BLOCK_SCALE).padding(BLOCK_PADDING);
			}
			float size = BLOCK_SCALE * 16 + BLOCK_PADDING;
			background.rotate(22.5f, cogSpin.getValue(partialTicks), 22.5f).at((width - size) / 2, (height - size) / 2);
			background.render(graphics);
		}
		graphics.fill(0, 0, width, height, 0xb0_282c34);
	}

	@Override
	protected void renderWindow(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTicks) {
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
		cogSpin.bump(3, -scrollY * 5);
		return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
	}

	@Override
	public boolean keyPressed(KeyEvent input) {
		if (super.keyPressed(input)) {
			return true;
		}
		if (input.key() == InputConstants.KEY_BACKSPACE) {
			goBack();
			return true;
		}
		return false;
	}

	protected void goBack() {
		openParent();
	}

	@Override
	public void onClose() {
		goBack();
	}

	@Override
	public void removed() {
		super.removed();
		if (background != null) {
			background.clear();
		}
	}

	@Override
	public boolean isPauseScreen() {
		return true;
	}
}
