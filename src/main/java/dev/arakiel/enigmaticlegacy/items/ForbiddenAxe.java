package dev.arakiel.enigmaticlegacy.items;

import dev.arakiel.enigmaticlegacy.objects.Perhaps;

import net.minecraft.world.entity.player.Player;
import dev.arakiel.enigmaticlegacy.api.client.ClientBridge;
import dev.arakiel.enigmaticlegacy.api.items.TooltipItem;
import dev.arakiel.enigmaticlegacy.api.items.TooltipData;
import dev.arakiel.enigmaticlegacy.helpers.EnigmaticEnchantmentHelper;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import dev.arakiel.enigmaticlegacy.api.generic.SubscribeConfig;
import dev.arakiel.enigmaticlegacy.api.items.ICreativeTabMember;
import dev.arakiel.enigmaticlegacy.api.materials.EnigmaticMaterials;
import dev.arakiel.enigmaticlegacy.helpers.ItemLoreHelper;
import dev.arakiel.enigmaticlegacy.items.generic.ItemBaseTool;
import dev.arakiel.enigmaticlegacy.registries.EnigmaticTabs;
import dev.arakiel.enigmaticlegacy.config.EnigmaticConfig;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import dev.arakiel.curiosfabric.api.CuriosApi;
import dev.arakiel.curiosfabric.api.type.capability.ICuriosItemHandler;

public class ForbiddenAxe extends SwordItem implements ICreativeTabMember , TooltipItem {
	public static Perhaps beheadingBase;
	public static Perhaps beheadingBonus;

	@SubscribeConfig
	public static void onConfig(EnigmaticConfig.Builder builder) {
		builder.pushPrefix("ForbiddenAxe");

		beheadingBase = builder
				.comment("Default chance to behead an enemy with Axe of Executioner. Defined as percentage.")
				.max(100)
				.getPerhaps("BeheadingBase", 10);

		beheadingBonus = builder
				.comment("Bonus percantage to beheading chance from each Looting level applied to Axe of Executioner.")
				.max(100)
				.getPerhaps("BeheadingBonus", 5);

		builder.popPrefix();
	}

	public ForbiddenAxe() {
		super(EnigmaticMaterials.FORBIDDEN_AXE, ItemBaseTool.getDefaultProperties().durability(2000).rarity(Rarity.EPIC).fireResistant()
				.component(net.minecraft.core.component.DataComponents.ATTRIBUTE_MODIFIERS,
						net.minecraft.world.item.SwordItem.createAttributes(EnigmaticMaterials.FORBIDDEN_AXE, 6, -2.4F)));
	}

	@Override
	public void addTooltip(ItemStack stack, Level worldIn, TooltipData data, List<Component> list) {
		if (data.shiftDown()) {
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.forbiddenAxe1");
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.forbiddenAxe2", ChatFormatting.GOLD, beheadingBonus.asPercentage() + "%");
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.forbiddenAxe3");
		} else {
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.holdShift");
		}

		int looting = 0;

		if (worldIn != null) {
			looting = EnigmaticEnchantmentHelper.getLevel(stack, Enchantments.LOOTING);
		}

		if (dev.arakiel.enigmaticlegacy.api.client.ClientBridge.getClientPlayer() != null) {
			ICuriosItemHandler handler = CuriosApi.getCuriosInventory(dev.arakiel.enigmaticlegacy.api.client.ClientBridge.getClientPlayer()).orElse(null);

			if (handler != null && worldIn != null) {
				looting += handler.getLootingLevel(null);
			}
		}

		ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.void");
		ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.forbiddenAxeBeheadingChance", ChatFormatting.GOLD, (beheadingBase.asPercentage() + (beheadingBonus.asPercentage() * looting)) + "%");
	}

	@Override
	public boolean isCorrectToolForDrops(ItemStack toolStack, BlockState blockIn) {
		return false;
	}

	@Override
	public @Nullable CreativeModeTab getCreativeTab() {
		return EnigmaticTabs.MAIN;
	}

}
