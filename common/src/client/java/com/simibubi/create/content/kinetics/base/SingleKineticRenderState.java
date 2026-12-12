package com.simibubi.create.content.kinetics.base;

import org.jetbrains.annotations.UnknownNullability;

import com.mojang.blaze3d.vertex.PoseStack;

import net.createmod.catnip.render.SuperByteBufferRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.core.Direction.Axis;
import net.minecraft.util.Mth;

public class SingleKineticRenderState extends BlockEntityRenderState {
	public @UnknownNullability SuperByteBufferRenderState model;
	public @UnknownNullability Axis axis;
	public float angle;

	public void submit(PoseStack matrices, SubmitNodeCollector queue) {
		if (angle != 0) {
			matrices.rotateCentered(axis, Mth.DEG_TO_RAD * angle);
		}
		model.submit(matrices, queue);
	}
}
