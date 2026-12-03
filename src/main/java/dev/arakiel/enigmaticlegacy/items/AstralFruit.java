package dev.arakiel.enigmaticlegacy.items;

import dev.arakiel.enigmaticlegacy.api.items.TooltipItem;
import dev.arakiel.enigmaticlegacy.api.items.TooltipData;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import dev.arakiel.enigmaticlegacy.EnigmaticLegacy;
import dev.arakiel.enigmaticlegacy.api.items.ICursed;
import dev.arakiel.enigmaticlegacy.handlers.SuperpositionHandler;
import dev.arakiel.enigmaticlegacy.helpers.ItemLoreHelper;
import dev.arakiel.enigmaticlegacy.items.generic.ItemBaseFood;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.Level;
public class AstralFruit extends ItemBaseFood implements ICursed , TooltipItem {

	public AstralFruit() {
		super(getDefaultProperties().rarity(Rarity.EPIC).fireResistant(),
				new FoodProperties.Builder().nutrition(5).saturationModifier(20).alwaysEdible().build());
	}


	@Override
	public void addTooltip(ItemStack stack, Level worldIn, TooltipData data, List<Component> list) {
		if (data.shiftDown()) {
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.astralFruit1");
		} else {
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.holdShift");
		}

		ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.void");
		ItemLoreHelper.indicateCursedOnesOnly(list);
	}

	@Override
	public boolean isFoil(ItemStack pStack) {
		return true;
	}

	@Override
	public void onConsumed(Level worldIn, Player player, ItemStack food) {
		if (player instanceof ServerPlayer playerMP) {
			SuperpositionHandler.setPersistentBoolean(playerMP, "ConsumedAstralFruit", true);
			SuperpositionHandler.unlockSpecialSlot("ring", playerMP);
			playerMP.level().playSound(null, playerMP.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 1.0F, 1F);

			double multiplier = 1;

			player.addEffect(new MobEffectInstance(MobEffects.REGENERATION,            (int) (3000 * multiplier), 3, false, true));
			player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE,         (int) (3000 * multiplier), 2, false, true));
			player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST,          (int) (4000 * multiplier), 3, false, true));
			player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, (int) (5000 * multiplier), 0, false, true));
		}
	}

	@Override
	public boolean canEat(Level world, Player player, ItemStack food) {
		return SuperpositionHandler.isTheCursedOne(player);
	}

}
