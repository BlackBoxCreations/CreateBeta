package com.simibubi.create.content.equipment.zapper.terrainzapper;

import java.util.Locale;

import com.mojang.serialization.Codec;
import com.simibubi.create.content.equipment.zapper.terrainzapper.Brush;
import com.simibubi.create.content.equipment.zapper.terrainzapper.CuboidBrush;
import com.simibubi.create.content.equipment.zapper.terrainzapper.CylinderBrush;
import com.simibubi.create.content.equipment.zapper.terrainzapper.DynamicBrush;
import com.simibubi.create.content.equipment.zapper.terrainzapper.SphereBrush;
import com.simibubi.create.content.equipment.zapper.terrainzapper.TerrainBrushes;
import com.simibubi.create.foundation.codec.EnumCodecs;

import io.netty.buffer.ByteBuf;
import net.createmod.catnip.codecs.stream.CatnipStreamCodecBuilders;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.StringRepresentable;

public enum TerrainBrushes implements StringRepresentable {
	Cuboid(new CuboidBrush()),
	Sphere(new SphereBrush()),
	Cylinder(new CylinderBrush()),
	Surface(new DynamicBrush(true)),
	Cluster(new DynamicBrush(false));

	public static final Codec<TerrainBrushes> CODEC = EnumCodecs.caseInsensitive(TerrainBrushes::values);
	public static final StreamCodec<ByteBuf, TerrainBrushes> STREAM_CODEC = CatnipStreamCodecBuilders.ofEnum(
		TerrainBrushes.class);

	private final Brush brush;

	TerrainBrushes(Brush brush) {
		this.brush = brush;
	}

	public Brush get() {
		return brush;
	}

	@Override
	public String getSerializedName() {
		return name().toLowerCase(Locale.ROOT);
	}
}
