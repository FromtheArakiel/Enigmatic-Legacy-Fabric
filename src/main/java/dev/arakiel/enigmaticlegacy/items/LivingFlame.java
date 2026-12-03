package dev.arakiel.enigmaticlegacy.items;

import dev.arakiel.enigmaticlegacy.EnigmaticLegacy;
import dev.arakiel.enigmaticlegacy.items.generic.ItemBase;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Rarity;

public class LivingFlame extends ItemBase {

	public LivingFlame() {
		super(ItemBase.getDefaultProperties().rarity(Rarity.UNCOMMON));
	}

}
