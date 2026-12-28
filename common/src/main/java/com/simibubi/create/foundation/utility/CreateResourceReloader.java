package com.simibubi.create.foundation.utility;

import com.simibubi.create.Create;

import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;


public abstract class CreateResourceReloader implements ResourceManagerReloadListener {
	private final Identifier id;

	public CreateResourceReloader(String id) {
		this.id = Identifier.fromNamespaceAndPath(Create.ID, id);
	}

	public CreateResourceReloader(Identifier id) {
		this.id = id;
	}

	public Identifier getId() {
		return id;
	}
}
