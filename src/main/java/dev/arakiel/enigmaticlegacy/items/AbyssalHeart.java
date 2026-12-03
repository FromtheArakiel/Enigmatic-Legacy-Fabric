package dev.arakiel.enigmaticlegacy.items;

import net.minecraft.world.entity.player.Player;
import dev.arakiel.enigmaticlegacy.api.client.ClientBridge;
import dev.arakiel.enigmaticlegacy.api.items.TooltipItem;
import dev.arakiel.enigmaticlegacy.api.items.TooltipData;
import java.util.List;

import dev.arakiel.enigmaticlegacy.EnigmaticLegacy;
import dev.arakiel.enigmaticlegacy.api.items.IEldritch;
import dev.arakiel.enigmaticlegacy.helpers.ItemLoreHelper;
import dev.arakiel.enigmaticlegacy.items.generic.ItemBase;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.Level;
public class AbyssalHeart extends ItemBase implements IEldritch , TooltipItem {

	public AbyssalHeart() {
		super(ItemBase.getDefaultProperties().rarity(Rarity.EPIC).stacksTo(1));
	}

	@Override
	public void addTooltip(ItemStack stack, Level worldIn, TooltipData data, List<Component> list) {
		if (data.shiftDown()) {
			ItemLoreHelper.indicateWorthyOnesOnly(list);
		} else {
			//if (SuperpositionHandler.isTheWorthyOne(dev.arakiel.enigmaticlegacy.api.client.ClientBridge.getClientPlayer())) {
			list.add(Component.translatable("tooltip.enigmaticlegacy.abyssalHeart1"));
			list.add(Component.translatable("tooltip.enigmaticlegacy.abyssalHeart2"));
			list.add(Component.translatable("tooltip.enigmaticlegacy.abyssalHeart3"));
			list.add(Component.translatable("tooltip.enigmaticlegacy.abyssalHeart4"));
			//} else {
			//	list.add(Component.translatable("tooltip.enigmaticlegacy.abyssalHeart1_obf"));
			//	list.add(Component.translatable("tooltip.enigmaticlegacy.abyssalHeart2_obf"));
			//	list.add(Component.translatable("tooltip.enigmaticlegacy.abyssalHeart3_obf"));
			//	list.add(Component.translatable("tooltip.enigmaticlegacy.abyssalHeart4_obf"));
			//}

			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.void");
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.holdShift");
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.void");
			ItemLoreHelper.indicateCursedOnesOnly(list);
		}
	}

}
