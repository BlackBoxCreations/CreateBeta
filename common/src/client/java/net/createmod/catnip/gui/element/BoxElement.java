package net.createmod.catnip.gui.element;

import org.joml.Matrix3x2f;

import net.createmod.catnip.data.Couple;
import net.createmod.catnip.gui.render.BoxRenderState;
import net.createmod.catnip.theme.Color;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public class BoxElement extends AbstractRenderElement {

	public static final Couple<Color> COLOR_VANILLA_BORDER = Couple.create(
		new Color(0x50_5000ff, true),
		new Color(0x50_28007f, true)
	).map(Color::setImmutable);
	public static final Color COLOR_VANILLA_BACKGROUND = new Color(0xf0_100010, true).setImmutable();
	public static final Color COLOR_BACKGROUND_FLAT = new Color(0xff_000000, true).setImmutable();
	public static final Color COLOR_BACKGROUND_TRANSPARENT = new Color(0xdd_000000, true).setImmutable();

	protected Color background = COLOR_VANILLA_BACKGROUND;
	protected Color borderTop = COLOR_VANILLA_BORDER.getFirst();
	protected Color borderBot = COLOR_VANILLA_BORDER.getSecond();
	protected int borderOffset = 2;

	public <T extends BoxElement> T withBackground(Color color) {
		background = color;
		return (T) this;
	}

	public <T extends BoxElement> T withBackground(int color) {
		return withBackground(new Color(color, true));
	}

	public <T extends BoxElement> T flatBorder(Color color) {
		borderTop = color;
		borderBot = color;
		return (T) this;
	}

	public <T extends BoxElement> T flatBorder(int color) {
		return flatBorder(new Color(color, true));
	}

	public <T extends BoxElement> T gradientBorder(Couple<Color> colors) {
		borderTop = colors.getFirst();
		borderBot = colors.getSecond();
		return (T) this;
	}

	public <T extends BoxElement> T gradientBorder(Color top, Color bot) {
		borderTop = top;
		borderBot = bot;
		return (T) this;
	}

	public <T extends BoxElement> T gradientBorder(int top, int bot) {
		return gradientBorder(new Color(top, true), new Color(bot, true));
	}

	public <T extends BoxElement> T withBorderOffset(int offset) {
		borderOffset = offset;
		return (T) this;
	}

	@Override
	public void render(GuiGraphicsExtractor graphics) {
		renderBox(graphics);
	}

	protected void renderBox(GuiGraphicsExtractor graphics) {
		Color c1 = background.copy().scaleAlpha(alpha);
		Color c2 = borderTop.copy().scaleAlpha(alpha);
		Color c3 = borderBot.copy().scaleAlpha(alpha);
		Matrix3x2f model = new Matrix3x2f(graphics.pose());
		graphics.guiRenderState.addGuiElement(new BoxRenderState(model, x, y, width, height, borderOffset, c1, c2, c3));
	}
}
