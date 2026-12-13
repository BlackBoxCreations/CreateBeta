package com.simibubi.create;

import java.util.List;

import com.simibubi.create.content.kinetics.belt.BeltHelper;
import com.simibubi.create.foundation.recipe.RecipeFinder;
import com.simibubi.create.foundation.recipe.trie.RecipeTrieFinder;
import com.simibubi.create.foundation.utility.CreateResourceReloader;
import com.simibubi.create.infrastructure.config.AllConfigs;

/**
 * Reload listeners that run with the server's data, after all of the vanilla ones.
 */
public class AllServerReloadListeners {
	public static List<CreateResourceReloader> all() {
		return List.of(RecipeFinder.LISTENER, RecipeTrieFinder.LISTENER, BeltHelper.LISTENER, AllConfigs.LISTENER);
	}
}
