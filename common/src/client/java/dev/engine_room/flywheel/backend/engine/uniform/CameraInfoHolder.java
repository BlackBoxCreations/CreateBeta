package dev.engine_room.flywheel.backend.engine.uniform;

import org.joml.Vector3fc;

import net.minecraft.client.Camera;

public interface CameraInfoHolder {
	Vector3fc flywheel$forwardVector();

	void flywheel$update(Camera camera);
}
