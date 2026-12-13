package com.simibubi.create.compat.trainmap;

import java.util.HashSet;
import java.util.Set;

import org.joml.Matrix3x2fStack;
import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.device.GpuDevice;
import com.mojang.renderpearl.api.textures.FilterMode;
import com.mojang.renderpearl.api.textures.GpuSampler;
import com.mojang.renderpearl.api.textures.GpuTexture;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import com.simibubi.create.CreateClient;
import com.simibubi.create.infrastructure.config.CClient;

import it.unimi.dsi.fastutil.objects.Object2ObjectMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import net.createmod.catnip.data.Couple;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.client.renderer.texture.ExternalTextureProvider;
import net.minecraft.client.renderer.texture.TextureHandle;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.client.gui.GuiPipeline;

/**
 * Rasterised track map, split into 128x128 texture tiles that are only kept while something is drawn on them.
 * Colours are stored as raw ABGR, the same layout the image uses in memory.
 */
public class TrainMapRenderer implements AutoCloseable {

	public static final TrainMapRenderer INSTANCE = new TrainMapRenderer();
	public static final int WIDTH = 128, HEIGHT = 128;
	private final Object2ObjectMap<Couple<Integer>, TrainMapInstance> maps = new Object2ObjectOpenHashMap<>();

	public int trackingVersion;
	public @Nullable ResourceKey<Level> trackingDim;
	public CClient.@Nullable TrainMapTheme trackingTheme;

	private @Nullable TrainMapInstance previouslyAccessed;

	public void startDrawing() {
		previouslyAccessed = null;
		maps.values().forEach(tmi -> {
			tmi.getImage().fillRect(0, 0, WIDTH, HEIGHT, 0);
			tmi.untouched = true;
		});
	}

	public Object2ObjectMap<Couple<Integer>, TrainMapInstance> getMaps() {
		return maps;
	}

	public void setPixel(int xCoord, int zCoord, int color) {
		TrainMapInstance instance = getOrCreateAt(xCoord, zCoord);
		xCoord = Mth.positiveModulo(xCoord, WIDTH);
		zCoord = Mth.positiveModulo(zCoord, HEIGHT);
		instance.getImage().setPixelABGR(xCoord, zCoord, color);
	}

	public int getPixel(int xCoord, int zCoord) {
		Couple<Integer> sectionKey = toSectionKey(xCoord, zCoord);
		if (!maps.containsKey(sectionKey)) {
			return 0;
		}

		TrainMapInstance instance = getOrCreateAt(xCoord, zCoord);
		xCoord = Mth.positiveModulo(xCoord, WIDTH);
		zCoord = Mth.positiveModulo(zCoord, HEIGHT);
		return ARGB.toABGR(instance.getImage().getPixel(xCoord, zCoord));
	}

	public void setPixels(int xCoordFrom, int zCoordFrom, int xCoordTo, int zCoordTo, int color) {
		for (int x = Math.min(xCoordFrom, xCoordTo); x <= Math.max(xCoordFrom, xCoordTo); x++) {
			for (int z = Math.min(zCoordFrom, zCoordTo); z <= Math.max(zCoordFrom, zCoordTo); z++) {
				setPixel(x, z, color);
			}
		}
	}

	public void finishDrawing() {
		previouslyAccessed = null;
		Set<Couple<Integer>> stale = new HashSet<>();

		maps.forEach((key, tmi) -> {
			if (tmi.untouched) {
				stale.add(key);
			}
		});

		stale.forEach(key -> {
			TrainMapInstance tmi = maps.remove(key);
			if (tmi != null) {
				tmi.close();
			}
		});
	}

	public boolean is(int x, int z, int color) {
		return (getPixel(x, z) & 0xFFFFFF) == (color & 0xFFFFFF);
	}

	public boolean isEmpty(int x, int z) {
		return getPixel(x, z) == 0;
	}

	public int alphaAt(int x, int z) {
		int pixel = getPixel(x, z);
		return ((pixel & 0xFFFFFF) != 0) ? ((pixel >>> 24) & 0xFF) : 0;
	}

	public void render(GuiGraphicsExtractor graphics, boolean linearFiltering, Rect2i bounds) {
		Matrix3x2fStack pose = graphics.pose();
		maps.forEach((key, tmi) -> {
			if (tmi.canBeSkipped(bounds)) {
				return;
			}
			int x = key.getFirst();
			int y = key.getSecond();
			pose.pushMatrix();
			pose.translate(x * WIDTH, y * HEIGHT);
			tmi.draw(graphics, linearFiltering);
			pose.popMatrix();
		});
	}

	public TrainMapInstance getOrCreateAt(int xCoord, int zCoord) {
		Couple<Integer> sectionKey = toSectionKey(xCoord, zCoord);
		if (previouslyAccessed != null && previouslyAccessed.sectionKey.equals(sectionKey)) {
			return previouslyAccessed;
		}
		return maps.compute(sectionKey, (key, instance) -> instance == null ? new TrainMapInstance(key) : instance);
	}

	public Couple<Integer> toSectionKey(int xCoord, int zCoord) {
		return Couple.create(Mth.floor(xCoord / (float) WIDTH), Mth.floor(zCoord / (float) HEIGHT));
	}

	public void resetData() {
		for (TrainMapInstance instance : maps.values()) {
			instance.close();
		}
		maps.clear();
	}

	@Override
	public void close() {
		resetData();
	}

	public class TrainMapInstance implements AutoCloseable {

		private final TrainMapTexture texture;
		private boolean requiresUpload;
		private final Rect2i bounds;

		private boolean untouched;
		private final Couple<Integer> sectionKey;

		public final Identifier location;

		public TrainMapInstance(Couple<Integer> sectionKey) {
			this.sectionKey = sectionKey;
			untouched = false;
			requiresUpload = true;
			location = CreateClient.asResource("trainmap/" + sectionKey.getFirst() + "_" + sectionKey.getSecond());
			texture = new TrainMapTexture(location.toString());
			Minecraft.getInstance().getTextureManager().registerProvider(location, new ExternalTextureProvider(texture, (id, dir) -> {}));
			bounds = new Rect2i(sectionKey.getFirst() * WIDTH, sectionKey.getSecond() * HEIGHT, WIDTH, HEIGHT);
		}

		public boolean canBeSkipped(Rect2i bounds) {
			return bounds.getX() + bounds.getWidth() < this.bounds.getX() || this.bounds.getX() + this.bounds.getWidth() < bounds.getX() || bounds.getY() + bounds.getHeight() < this.bounds.getY() || this.bounds.getY() + this.bounds.getHeight() < bounds.getY();
		}

		public NativeImage getImage() {
			untouched = false;
			requiresUpload = true;
			return texture.getPixels();
		}

		public void draw(GuiGraphicsExtractor graphics, boolean linearFiltering) {
			if (texture.getPixels().isClosed()) {
				return;
			}

			if (requiresUpload) {
				texture.upload();
				requiresUpload = false;
			}

			texture.setLinearFiltering(linearFiltering);
			graphics.blit(GuiPipeline.OPAQUE_TEXTURED_BACKGROUND, location, 0, 0, 0f, 0f, WIDTH, HEIGHT, WIDTH, HEIGHT);
		}

		@Override
		public void close() {
			Minecraft.getInstance().getTextureManager().release(location);
			texture.close();
		}

	}

	/**
	 * A tile texture whose sampler follows the map mod's filtering choice, clamped so tile edges don't bleed.
	 */
	private static class TrainMapTexture implements TextureHandle, AutoCloseable {

		private final NativeImage pixels = new NativeImage(WIDTH, HEIGHT, true);
		private final GpuTexture texture;
		private final GpuTextureView textureView;
		private GpuSampler sampler = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST);
		private boolean linearFiltering;

		public TrainMapTexture(String label) {
			GpuDevice device = RenderSystem.getDevice();
			texture = device.createTexture(() -> label, GpuTexture.USAGE_COPY_DST | GpuTexture.USAGE_TEXTURE_BINDING,
				GpuFormat.RGBA8_UNORM, WIDTH, HEIGHT, 1, 1);
			textureView = device.createTextureView(texture);
		}

		public NativeImage getPixels() {
			return pixels;
		}

		public void upload() {
			pixels.writeToGpuTexture(RenderSystem.getDevice().createCommandEncoder(), texture);
		}

		public void setLinearFiltering(boolean linearFiltering) {
			if (this.linearFiltering == linearFiltering) {
				return;
			}
			this.linearFiltering = linearFiltering;
			sampler = RenderSystem.getSamplerCache().getClampToEdge(linearFiltering ? FilterMode.LINEAR : FilterMode.NEAREST);
		}

		@Override
		public GpuTextureView textureView() {
			return textureView;
		}

		@Override
		public GpuSampler sampler() {
			return sampler;
		}

		@Override
		public void close() {
			pixels.close();
			textureView.close();
			texture.close();
		}

	}
}
