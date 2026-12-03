package dev.arakiel.enigmaticlegacy.items;

import dev.arakiel.enigmaticlegacy.items.generic.ItemBase;
import net.minecraft.world.item.Rarity;

public class CosmicHeart extends ItemBase {
	public CosmicHeart() {
		super(ItemBase.getDefaultProperties().rarity(Rarity.EPIC).stacksTo(1));
	}

}
