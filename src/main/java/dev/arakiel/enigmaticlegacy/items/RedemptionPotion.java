package dev.arakiel.enigmaticlegacy.items;

import dev.arakiel.enigmaticlegacy.api.items.TooltipItem;
import dev.arakiel.enigmaticlegacy.api.items.TooltipData;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import dev.arakiel.enigmaticlegacy.EnigmaticLegacy;
import dev.arakiel.enigmaticlegacy.helpers.ItemLoreHelper;
import dev.arakiel.enigmaticlegacy.items.generic.ItemBasePotion;
import dev.arakiel.enigmaticlegacy.registries.EnigmaticItems;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.Level;
public class RedemptionPotion extends ItemBasePotion implements TooltipItem {

	public RedemptionPotion() {
		super(getDefaultProperties().stacksTo(1).rarity(Rarity.EPIC));
	}

	@Override
	public void addTooltip(ItemStack stack, Level worldIn, TooltipData data, List<Component> list) {
		if (data.shiftDown()) {
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.redemptionPotion1");
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.redemptionPotion2");
		} else {
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.holdShift");
		}
	}

	@Override
	public void onConsumed(Level worldIn, Player player, ItemStack potion) {
		EnigmaticItems.FORBIDDEN_FRUIT.defineConsumedFruit(player, false);
	}

	@Override
	public boolean canDrink(Level world, Player player, ItemStack potion) {
		return EnigmaticItems.FORBIDDEN_FRUIT.haveConsumedFruit(player);
	}



}
