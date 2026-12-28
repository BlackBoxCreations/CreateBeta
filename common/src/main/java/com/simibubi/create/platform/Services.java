package com.simibubi.create.platform;

import java.util.ServiceLoader;

import com.simibubi.create.platform.services.IPlatformHelper;

public final class Services {
	public static final IPlatformHelper PLATFORM = load(IPlatformHelper.class);

	private Services() {
	}

	public static <T> T load(Class<T> type) {
		return ServiceLoader.load(type, Services.class.getClassLoader()).findFirst()
			.orElseThrow(() -> new IllegalStateException("No implementation of " + type.getName() + " was found"));
	}
}
