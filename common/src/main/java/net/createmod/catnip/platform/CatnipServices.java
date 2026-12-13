package net.createmod.catnip.platform;

import com.simibubi.create.platform.Services;

import net.createmod.catnip.platform.services.NetworkHelper;

/**
 * Catnip's loader-specific services, found the same way as Create's own.
 */
public final class CatnipServices {
	public static final NetworkHelper NETWORK = Services.load(NetworkHelper.class);

	private CatnipServices() {
	}
}
