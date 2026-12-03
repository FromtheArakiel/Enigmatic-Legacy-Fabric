package dev.arakiel.enigmaticlegacy.items;

import dev.arakiel.enigmaticlegacy.api.items.TooltipItem;
import dev.arakiel.enigmaticlegacy.api.items.TooltipData;
import java.util.ArrayList;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import dev.arakiel.enigmaticlegacy.EnigmaticLegacy;
import dev.arakiel.enigmaticlegacy.api.generic.SubscribeConfig;
import dev.arakiel.enigmaticlegacy.api.items.ISpellstone;
import dev.arakiel.enigmaticlegacy.helpers.ItemLoreHelper;
import dev.arakiel.enigmaticlegacy.items.generic.ItemSpellstoneCurio;
import dev.arakiel.enigmaticlegacy.config.EnigmaticConfig;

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

	@SubscribeConfig(receiveClient = true)
	public static void onConfig(EnigmaticConfig.Builder builder) {
		builder.pushPrefix("BlazingCore");

		if (!builder.isClient()) {

			spellstoneCooldown = builder
					.comment("Active ability cooldown for Blazing Core. Measured in ticks. 20 ticks equal to 1 second.")
					.getInt("Cooldown", 0);

			damageFeedback = builder
					.comment("How much fire-based damage instantly receives any creature that attacks bearer of the Blazing Core.")
					.max(512)
					.getDouble("DamageFeedback", 4.0);

			ignitionFeedback = builder
					.comment("How how many seconds any creature that attacks bearer of the Blazing Core will be set on fire.")
					.max(512)
					.getInt("IgnitionFeedback", 4);

		} else {
			lavafogDensity = builder
					.comment("Controls how obscured your vision is in lava when Blazing Core is equipped. Higher value equals more visibility.")
					.max(1024)
					.clientOnly()
					.getDouble("LavaDensity", 4);

			traitorBar = builder
					.comment("Flips the parabolic function bearing responsibility for heat bar rendering when temporary fire resistance from Blazing Core is active. Instead of default behavior, it will start decreasing slowly, but will expotentially speed up the closer to the end it is. This is a purely visual effect - raw fire immunity time provided stays unchanged.")
					.clientOnly()
					.getBoolean("TraitorBarEnabled", false);
		}

		builder.popPrefix();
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
