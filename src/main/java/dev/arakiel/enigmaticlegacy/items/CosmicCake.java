package dev.arakiel.enigmaticlegacy.items;

import dev.arakiel.enigmaticlegacy.api.items.TooltipItem;
import dev.arakiel.enigmaticlegacy.api.items.TooltipData;
import java.util.List;

import dev.arakiel.enigmaticlegacy.helpers.ItemLoreHelper;
import dev.arakiel.enigmaticlegacy.items.generic.GenericBlockItem;
import dev.arakiel.enigmaticlegacy.registries.EnigmaticBlocks;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.Level;

public class CosmicCake extends GenericBlockItem implements TooltipItem {

	public CosmicCake() {
		super(EnigmaticBlocks.COSMIC_CAKE, getDefaultProperties().stacksTo(1).rarity(Rarity.EPIC));
	}

	@Override
	public void addTooltip(ItemStack stack, Level level, TooltipData data, List<Component> tooltip) {
		if (data.shiftDown()) {
			ItemLoreHelper.addLocalizedString(tooltip, "tooltip.enigmaticlegacy.cosmicCake1");
			ItemLoreHelper.addLocalizedString(tooltip, "tooltip.enigmaticlegacy.cosmicCake2");
		} else {
			ItemLoreHelper.addLocalizedString(tooltip, "tooltip.enigmaticlegacy.holdShift");
		}
	}

}
