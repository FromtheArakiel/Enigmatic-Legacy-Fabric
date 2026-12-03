package dev.arakiel.enigmaticlegacy.api.events;

import dev.arakiel.gemini.event.GeminiEvent;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.storage.loot.LootTable;

/**
 * Fired while a built in loot table is assembled.
 */

public class LootTableLoadEvent extends GeminiEvent {
	public final ResourceKey<LootTable> name;
	public final LootTableView table;

	public LootTableLoadEvent(ResourceKey<LootTable> name, LootTableView table) {
		this.name = name;
		this.table = table;
	}

	public ResourceKey<LootTable> getName() {
		return this.name;
	}

	public LootTableView getTable() {
		return this.table;
	}

	/** Retained for source compatibility; the view already writes through to the builder. */
	public void setTable(LootTableView table) {
		// NO-OP
	}

}
