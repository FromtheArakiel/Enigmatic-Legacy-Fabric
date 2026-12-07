package dev.arakiel.enigmaticlegacy.items;

import dev.arakiel.enigmaticlegacy.config.EnigmaticConfigDefinitions.Common;

import dev.arakiel.enigmaticlegacy.objects.Perhaps;

import dev.arakiel.enigmaticlegacy.api.client.ClientBridge;
import dev.arakiel.enigmaticlegacy.api.items.TooltipItem;
import dev.arakiel.enigmaticlegacy.api.items.TooltipData;
import java.util.List;

import dev.arakiel.enigmaticlegacy.api.items.ICursed;
import dev.arakiel.enigmaticlegacy.handlers.SuperpositionHandler;
import dev.arakiel.enigmaticlegacy.helpers.ItemLoreHelper;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
public class TheTwist extends TheAcknowledgment implements ICursed , TooltipItem {
	public static double attackDamage;
	public static double attackSpeed;
	public static Perhaps bossDamageBonus;
	public static Perhaps knockbackBonus;

	public static void onConfig(Common config) {

		attackDamage = config.TheTwistAttackDamage;
		attackSpeed = config.TheTwistAttackSpeed;
		bossDamageBonus = new Perhaps(config.TheTwistBossDamageBonus);
		knockbackBonus = new Perhaps(config.TheTwistKnockbackPowerBonus);
	}

	public TheTwist() {
		super(getDefaultProperties().rarity(Rarity.EPIC).stacksTo(1).fireResistant(),
				"the_twist", attackDamage, attackSpeed);
	}

	@Override
	public void addTooltip(ItemStack stack, Level world, TooltipData data, List<Component> list) {
		if (data.shiftDown()) {
			if (dev.arakiel.enigmaticlegacy.api.client.ClientBridge.getClientPlayer() != null && SuperpositionHandler.isTheCursedOne(dev.arakiel.enigmaticlegacy.api.client.ClientBridge.getClientPlayer())) {
				ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.theTwist4");
				ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.theTwist5");
				ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.void");
			}
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.theTwist6", ChatFormatting.GOLD, bossDamageBonus + "%");
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.theTwist7", ChatFormatting.GOLD, knockbackBonus + "%");
		} else {
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.theTwist1");
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.theTwist2");
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.void");
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.holdShift");
		}

		ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.void");
		ItemLoreHelper.indicateCursedOnesOnly(list);

		if (stack.isEnchanted()) {
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.void");
		}

		try {
			//list.add(new TextComponent("").append(TheAcknowledgment.getEdition()).mergeStyle(ChatFormatting.DARK_PURPLE));
		} catch (Exception ex) {
			// Just don't do it lol
		}
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level world, Player player, InteractionHand hand) {
		if (!SuperpositionHandler.isTheCursedOne(player))
			return InteractionResultHolder.pass(player.getItemInHand(hand));

		if (hand == InteractionHand.MAIN_HAND) {
			ItemStack offhandStack = player.getOffhandItem();

			if (offhandStack != null && (offhandStack.getItem().getUseAnimation(offhandStack) == UseAnim.BLOCK))
				return new InteractionResultHolder<ItemStack>(InteractionResult.PASS, player.getItemInHand(hand));
		}

		return super.use(world, player, hand);
	}

}
