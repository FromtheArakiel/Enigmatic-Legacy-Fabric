package dev.arakiel.enigmaticlegacy.items;

import dev.arakiel.enigmaticlegacy.api.items.TooltipItem;
import dev.arakiel.enigmaticlegacy.api.items.TooltipData;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import org.jetbrains.annotations.Nullable;

import dev.arakiel.enigmaticlegacy.EnigmaticLegacy;
import dev.arakiel.enigmaticlegacy.api.generic.SubscribeConfig;
import dev.arakiel.enigmaticlegacy.handlers.SuperpositionHandler;
import dev.arakiel.enigmaticlegacy.helpers.ExperienceHelper;
import dev.arakiel.enigmaticlegacy.helpers.ItemLoreHelper;
import dev.arakiel.enigmaticlegacy.items.generic.ItemBaseCurio;
import dev.arakiel.enigmaticlegacy.config.EnigmaticConfig;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.Level;
import dev.arakiel.curiosfabric.api.SlotContext;

public class HeavenScroll extends ItemBaseCurio implements TooltipItem {
	public static double xpCostModifier;

	@SubscribeConfig
	public static void onConfig(EnigmaticConfig.Builder builder) {
		builder.pushPrefix("HeavenScroll");

		xpCostModifier = builder
				.comment("Multiplier for experience consumption by Gift of the Heaven.")
				.getDouble("XPCostModifier", 1.0);

		builder.popPrefix();
	}

	public Map<Player, Integer> flyMap = new WeakHashMap<Player, Integer>();
	public final double baseXpConsumptionProbability = 0.025D/2D;

	public HeavenScroll() {
		super(ItemBaseCurio.getDefaultProperties().rarity(Rarity.EPIC));
	}

	public HeavenScroll(Properties properties) {
		super(properties);
	}

	@Override
	public void addTooltip(ItemStack stack, Level worldIn, TooltipData data, List<Component> list) {
		ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.void");

		if (data.shiftDown()) {
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.heavenTome1");
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.heavenTome2");
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.heavenTome3");
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.void");
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.heavenTome4");
		} else {
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.holdShift");
		}
	}

	// Don't charge xp if the player is in creative mode for some reason
	// but do only charge them when they are actually flying.
	protected boolean shouldCheckXpDrain(Player player) {
		return !player.isCreative() && player.getAbilities().flying;
	}

	protected boolean canFly(Player player, boolean inRangeCheckedAndSucceeded)
	{
		return ExperienceHelper.getPlayerXP(player) > 0 && (inRangeCheckedAndSucceeded || SuperpositionHandler.isInBeaconRange(player));
	}

	@Override
	public void curioTick(SlotContext context, ItemStack stack) {
		if (context.entity().level().isClientSide)
			return;

		if (context.entity() instanceof Player player) {
			//since we don't need to check if in range of beacon here, we can run this xp check every frame.
			if (this.shouldCheckXpDrain(player) && Math.random() <= this.baseXpConsumptionProbability) {
				//hook into xp cost modifier from config.
				ExperienceHelper.drainPlayerXP(player, (int) xpCostModifier);
			}

			// we pass false here, because we only want heaven scroll to check beacon
			// range once per 20 ticks which is handled in the below function.
			this.handleFlight(player, false);
		}
	}

	protected void handleFlight(Player player, boolean inRangeCheckedAndSucceeded) {
		//don't check in range every tick as it is expensive. Particularly for multiple people.
		//instead, check once per second, based on the player's tick count
		//If we're here from fabulous scroll, we automatically know we can skip this
		if (player.tickCount % 20 != 0)
			return;

		try {
			if (this.canFly(player, inRangeCheckedAndSucceeded)) {
				player.getAbilities().mayfly = true;
				//since we're only updating once per 20 ticks, we can leave this here as we won't be spamming update packets
				player.onUpdateAbilities();
				//reduced from 100 down to 5, as we now only run this code once per second.
				this.flyMap.put(player, 5);

			} else if (this.flyMap.get(player) > 1) {
				this.flyMap.put(player, this.flyMap.get(player)-1);
			} else if (this.flyMap.get(player) == 1) {
				if (!player.isCreative()) {
					player.getAbilities().mayfly = false;
					player.getAbilities().flying = false;
					player.onUpdateAbilities();
					player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 200, 0, true, false));
				}

				this.flyMap.put(player, 0);
			}

		} catch (NullPointerException ex) {
			ex.printStackTrace();
			this.flyMap.put(player, 0);
		}
	}

	@Override
	public void onUnequip(SlotContext context, ItemStack newStack, ItemStack stack) {
		if (context.entity() instanceof Player player) {
			if (!player.isCreative()) {
				player.getAbilities().mayfly = false;
				player.getAbilities().flying = false;
				player.onUpdateAbilities();
			}

			this.flyMap.put(player, 0);
		}
	}

}
