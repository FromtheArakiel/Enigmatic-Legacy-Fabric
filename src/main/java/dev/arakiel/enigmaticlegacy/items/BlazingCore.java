package dev.arakiel.enigmaticlegacy.items;

import dev.arakiel.enigmaticlegacy.api.items.TooltipItem;
import dev.arakiel.enigmaticlegacy.api.items.TooltipData;
import java.util.ArrayList;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import dev.arakiel.enigmaticlegacy.EnigmaticLegacy;
import dev.arakiel.enigmaticlegacy.config.EnigmaticConfigDefinitions.Client;
import dev.arakiel.enigmaticlegacy.config.EnigmaticConfigDefinitions.Common;
import dev.arakiel.enigmaticlegacy.api.items.ISpellstone;
import dev.arakiel.enigmaticlegacy.helpers.ItemLoreHelper;
import dev.arakiel.enigmaticlegacy.items.generic.ItemSpellstoneCurio;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.Level;
import dev.arakiel.curiosfabric.api.SlotContext;

public class BlazingCore extends ItemSpellstoneCurio implements ISpellstone , TooltipItem {
	public static int spellstoneCooldown;
	public static double damageFeedback;
	public static int ignitionFeedback;

	public static double lavafogDensity;
	public static boolean traitorBar;

        public static void onConfig(Common config) {
                spellstoneCooldown = config.BlazingCoreCooldown;
                damageFeedback = config.BlazingCoreDamageFeedback;
                ignitionFeedback = config.BlazingCoreIgnitionFeedback;
        }

        public static void onClientConfig(Client config) {
                lavafogDensity = config.BlazingCoreLavaDensity;
                traitorBar = config.BlazingCoreTraitorBarEnabled;
	}

	public List<ResourceKey<DamageType>> nemesisList = new ArrayList<>();

	public BlazingCore() {
		super(ItemSpellstoneCurio.getDefaultProperties().rarity(Rarity.UNCOMMON).fireResistant());

		//this.immunityList.add(DamageSource.LAVA.damageType);
		this.immunityList.add(DamageTypes.IN_FIRE);
		this.immunityList.add(DamageTypes.ON_FIRE);
		this.immunityList.add(DamageTypes.HOT_FLOOR);
		//immunityList.add("fireball");

		this.nemesisList.add(DamageTypes.MOB_ATTACK);
		this.nemesisList.add(DamageTypes.GENERIC);
		this.nemesisList.add(DamageTypes.PLAYER_ATTACK);
		//nemesisList.add("arrow");
	}

	@Override
	public void addTooltip(ItemStack stack, Level worldIn, TooltipData data, List<Component> list) {

		ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.void");

		if (data.shiftDown()) {
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.blazingCore1");
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.blazingCore2");
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.void");
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.blazingCoreCooldown", ChatFormatting.GOLD, ((spellstoneCooldown)) / 20.0F);
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.void");
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.blazingCore3");
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.blazingCore4");
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.blazingCore5");
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.blazingCore6");
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.blazingCore7");
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.blazingCore8");
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.blazingCore9");
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.blazingCore10");
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.blazingCore11");
		} else {
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.holdShift");
		}

		try {
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.void");
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.currentKeybind", ChatFormatting.LIGHT_PURPLE, net.minecraft.network.chat.Component.translatable("key.spellstoneAbility").getString().toUpperCase());
		} catch (NullPointerException ex) {
			// Just don't do it lol
		}
	}

	@Override
	public void curioTick(SlotContext context, ItemStack stack) {
		if (context.entity().isOnFire()) {
			context.entity().clearFire();
		}
	}

}
