package com.simibubi.create;

import com.simibubi.create.content.contraptions.render.ContraptionEntityRenderer;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import com.simibubi.create.content.kinetics.waterwheel.WaterWheelRenderer;

import net.createmod.catnip.render.SuperByteBufferCache;

public class AllBufferCaches {
	public static void register(SuperByteBufferCache bc) {
		bc.registerCompartment(KineticBlockEntityRenderer.KINETIC_BLOCK);
		bc.registerCompartment(WaterWheelRenderer.WATER_WHEEL);
		bc.registerCompartment(ContraptionEntityRenderer.CONTRAPTION, 20);
	}
}
