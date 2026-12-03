package dev.arakiel.enigmaticlegacy.handlers;

import dev.arakiel.gemini.event.GeminiEvents;
import dev.arakiel.enigmaticlegacy.api.events.LootTableLoadEvent;
import dev.arakiel.enigmaticlegacy.api.events.LootTableView;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.minecraft.core.HolderLookup;

/**
 * Feeds the loot table modification of the mod, replacing the Forge loot table load event.
 */

public final class LootTableIntegration {
	/** Registries of the loot table currently being built, needed to build enchantment functions. */
	public static HolderLookup.Provider registries;

	private LootTableIntegration() {

	}

	public static void register() {
		LootTableEvents.MODIFY.register((key, builder, source, registryAccess) -> {
			if (!source.isBuiltin())
				return;

			LootTableIntegration.registries = registryAccess;
			GeminiEvents.post(new LootTableLoadEvent(key, new LootTableView(builder)));
		});
	}

}
