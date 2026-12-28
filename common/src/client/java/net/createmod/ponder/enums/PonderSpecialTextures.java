package net.createmod.ponder.enums;

import net.createmod.catnip.render.BindableTexture;
import net.createmod.ponder.Ponder;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.renderer.texture.TextureHandle;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.Identifier;

public enum PonderSpecialTextures implements BindableTexture {
	BLANK("blank.png");

	public static final String ASSET_PATH = "textures/special/";
	private final Identifier location;

	PonderSpecialTextures(String filename) {
		location = Ponder.asResource(ASSET_PATH + filename);
	}

	@Override
	public TextureSetup bind() {
		TextureManager manager = Minecraft.getInstance().getTextureManager();
		TextureHandle texture = manager.getTexture(location);
		return TextureSetup.singleTexture(texture.textureView(), texture.sampler());
	}

	@Override
	public Identifier getLocation() {
		return location;
	}

}
