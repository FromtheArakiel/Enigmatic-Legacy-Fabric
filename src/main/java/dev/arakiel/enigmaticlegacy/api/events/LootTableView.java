package dev.arakiel.enigmaticlegacy.api.events;

import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;

/**
 * Write through view of a loot table that is being built. The original mod mutated the loaded
 * {@code LootTable} directly through an access transformer; in 1.21 the table is assembled from a
 * builder instead, which this view writes to.
 */

public final class LootTableView {
	public final LootTable.Builder builder;

	public LootTableView(LootTable.Builder builder) {
		this.builder = builder;
	}

	public void addPool(LootPool.Builder pool) {
		this.builder.withPool(pool);
	}

	public LootTable.Builder getBuilder() {
		return this.builder;
	}

}
