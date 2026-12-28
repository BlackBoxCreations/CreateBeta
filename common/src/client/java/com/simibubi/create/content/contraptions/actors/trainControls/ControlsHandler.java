package com.simibubi.create.content.contraptions.actors.trainControls;

import java.lang.ref.WeakReference;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;

import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.platform.InputConstants;
import com.simibubi.create.content.contraptions.AbstractContraptionEntity;
import com.simibubi.create.content.contraptions.actors.trainControls.ControlsInputPacket;
import com.simibubi.create.foundation.utility.ControlsUtil;
import com.simibubi.create.foundation.utility.CreateLang;

import net.createmod.catnip.platform.CatnipServices;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;

public class ControlsHandler {

	public static Collection<Integer> currentlyPressed = new HashSet<>();

	public static int PACKET_RATE = 5;
	private static int packetCooldown;

	private static WeakReference<@Nullable AbstractContraptionEntity> entityRef = new WeakReference<>(null);
	private static @Nullable BlockPos controlsPos;

	public static void levelUnloaded() {
		packetCooldown = 0;
		entityRef = new WeakReference<>(null);
		controlsPos = null;
		currentlyPressed.clear();
	}

	public static void startControlling(
		LocalPlayer player,
		AbstractContraptionEntity entity,
		BlockPos controllerLocalPos
	) {
		entityRef = new WeakReference<>(entity);
		controlsPos = controllerLocalPos;

		player.sendOverlayMessage(CreateLang.translateDirect(
			"contraption.controls.start_controlling",
			entity.getContraptionName()
		));
	}

	public static void stopControlling(Minecraft mc) {
		ControlsUtil.getControls().forEach(kb -> kb.setDown(ControlsUtil.isActuallyPressed(kb)));
		AbstractContraptionEntity abstractContraptionEntity = entityRef.get();

		LocalPlayer player = mc.player;
		if (!currentlyPressed.isEmpty() && abstractContraptionEntity != null && controlsPos != null) {
			CatnipServices.NETWORK.sendToServer(new ControlsInputPacket(
				currentlyPressed,
				false,
				abstractContraptionEntity.getId(),
				controlsPos,
				false
			));
		}

		packetCooldown = 0;
		entityRef = new WeakReference<>(null);
		controlsPos = null;
		currentlyPressed.clear();

		player.sendOverlayMessage(CreateLang.translateDirect("contraption.controls.stop_controlling"));
	}

	public static void tick(Minecraft mc) {
		AbstractContraptionEntity entity = entityRef.get();
		if (entity == null) {
			return;
		}
		if (packetCooldown > 0) {
			packetCooldown--;
		}

		if (controlsPos != null && (entity.isRemoved() || InputConstants.isKeyDown(InputConstants.KEY_ESCAPE))) {
			BlockPos pos = controlsPos;
			stopControlling(mc);
			CatnipServices.NETWORK.sendToServer(new ControlsInputPacket(currentlyPressed, false, entity.getId(), pos, true));
			return;
		}

		List<KeyMapping> controls = ControlsUtil.getControls();
		Collection<Integer> pressedKeys = new HashSet<>();
		for (int i = 0; i < controls.size(); i++) {
			if (ControlsUtil.isActuallyPressed(controls.get(i))) {
				pressedKeys.add(i);
			}
		}

		Collection<Integer> newKeys = new HashSet<>(pressedKeys);
		Collection<Integer> releasedKeys = currentlyPressed;
		newKeys.removeAll(releasedKeys);
		releasedKeys.removeAll(pressedKeys);

		if (!releasedKeys.isEmpty()) {
			CatnipServices.NETWORK.sendToServer(new ControlsInputPacket(releasedKeys, false, entity.getId(), controlsPos, false));
		}

		if (!newKeys.isEmpty()) {
			CatnipServices.NETWORK.sendToServer(new ControlsInputPacket(newKeys, true, entity.getId(), controlsPos, false));
			packetCooldown = PACKET_RATE;
		}

		if (packetCooldown == 0) {
			CatnipServices.NETWORK.sendToServer(new ControlsInputPacket(pressedKeys, true, entity.getId(), controlsPos, false));
			packetCooldown = PACKET_RATE;
		}

		currentlyPressed = pressedKeys;
		controls.forEach(kb -> kb.setDown(false));
	}

	@Nullable
	public static AbstractContraptionEntity getContraption() {
		return entityRef.get();
	}

	@Nullable
	public static BlockPos getControlsPos() {
		return controlsPos;
	}

}
