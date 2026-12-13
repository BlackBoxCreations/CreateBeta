package net.createmod.ponder.foundation;

import org.joml.Matrix3x2fStack;

import net.createmod.catnip.gui.element.ScreenElement;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.minecraft.client.gui.GuiPipeline;

public class PonderChapter implements ScreenElement {

	private final Identifier id;
	private final Identifier icon;

	private PonderChapter(Identifier id) {
		this.id = id;
		icon = Identifier.fromNamespaceAndPath(id.getNamespace(), "textures/ponder/chapter/" + id.getPath() + ".png");
	}

	public Identifier getId() {
		return id;
	}

	public String getTitle() {
		return "";
	}

	@Override
	public void render(GuiGraphicsExtractor graphics, int x, int y) {
		Matrix3x2fStack ms = graphics.pose();
		ms.pushMatrix();
		ms.scale(0.25f, 0.25f);
		graphics.blit(GuiPipeline.TEXTURED, icon, x, y, 0, 0, 0, 64, 64, 64, 64);
		ms.popMatrix();
	}

	@Deprecated
	public static PonderChapter of(Identifier id) {
		return null;
	}
}