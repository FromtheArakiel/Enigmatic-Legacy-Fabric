package dev.arakiel.enigmaticlegacy.helpers;

import dev.arakiel.enigmaticlegacy.helpers.EnigmaticEnchantmentHelper;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import dev.arakiel.enigmaticlegacy.objects.RegisteredMeleeAttack;
import dev.arakiel.enigmaticlegacy.registries.EnigmaticEnchantments;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;

/**
 * Reads the enchantments of the mod out of the component based item stacks of 1.21, and carries the
 * behaviour the enchantment classes of the original mod used to implement.
 */

public class EnigmaticEnchantmentHelper {
	private static final List<Holder<MobEffect>> SORROW_DEBUFFS = buildSorrowDebuffs();

	public static boolean allowNoArrow;

	@dev.arakiel.enigmaticlegacy.api.generic.SubscribeConfig
	public static void onConfig(dev.arakiel.enigmaticlegacy.config.EnigmaticConfig.Builder builder) {
		builder.pushPrefix("CeaselessEnchantment");

		allowNoArrow = builder
				.comment("Whether or not crossbows with Ceaseless should be able to shoot basic arrows even if there are none in player's inventory.")
				.getBoolean("AllowNoArrow", true);

		builder.popPrefix();
	}

	private EnigmaticEnchantmentHelper() {

	}

	private static List<Holder<MobEffect>> buildSorrowDebuffs() {
		List<Holder<MobEffect>> debuffs = new ArrayList<>();
		debuffs.add(MobEffects.BLINDNESS);
		debuffs.add(MobEffects.CONFUSION);
		debuffs.add(MobEffects.WEAKNESS);
		debuffs.add(MobEffects.MOVEMENT_SLOWDOWN);
		debuffs.add(MobEffects.DIG_SLOWDOWN);
		debuffs.add(MobEffects.HUNGER);
		return List.copyOf(debuffs);
	}

	public static boolean hasCustomCrossbowEnchantments(ItemStack crossbowStack) {
		return EnigmaticEnchantmentHelper.getLevel(crossbowStack, EnigmaticEnchantments.CEASELESS) > 0
				|| EnigmaticEnchantmentHelper.getLevel(crossbowStack, EnigmaticEnchantments.SHARPSHOOTER) > 0;
	}

	public static boolean hasSharpshooterEnchantment(ItemStack stack) {
		return EnigmaticEnchantmentHelper.getSharpshooterLevel(stack) > 0;
	}

	public static boolean hasCeaselessEnchantment(ItemStack stack) {
		return EnigmaticEnchantmentHelper.getCeaselessLevel(stack) > 0;
	}

	public static boolean hasNemesisCurseEnchantment(ItemStack stack) {
		return EnigmaticEnchantmentHelper.getNemesisCurseLevel(stack) > 0;
	}

	public static int getSharpshooterLevel(ItemStack stack) {
		return EnigmaticEnchantmentHelper.getLevel(stack, EnigmaticEnchantments.SHARPSHOOTER);
	}

	public static int getCeaselessLevel(ItemStack stack) {
		return EnigmaticEnchantmentHelper.getLevel(stack, EnigmaticEnchantments.CEASELESS);
	}

	public static int getNemesisCurseLevel(ItemStack stack) {
		return EnigmaticEnchantmentHelper.getLevel(stack, EnigmaticEnchantments.NEMESIS);
	}

	public static int getLevel(ItemStack stack, ResourceKey<Enchantment> enchantment) {
		ItemEnchantments enchantments = stack.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);

		for (Holder<Enchantment> holder : enchantments.keySet()) {
			if (holder.unwrapKey().filter(enchantment::equals).isPresent())
				return enchantments.getLevel(holder);
		}

		return 0;
	}

	public static Optional<Holder<Enchantment>> getHolder(ItemStack stack, ResourceKey<Enchantment> enchantment) {
		ItemEnchantments enchantments = stack.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);

		for (Holder<Enchantment> holder : enchantments.keySet()) {
			if (holder.unwrapKey().filter(enchantment::equals).isPresent())
				return Optional.of(holder);
		}

		return Optional.empty();
	}

	public static boolean isCurse(Holder<Enchantment> enchantment) {
		return enchantment.is(EnchantmentTags.CURSE);
	}

	/** Replaces {@code EnchantmentHelper#hasAquaAffinity}, which only exists as an effect component. */
	public static boolean hasAquaAffinity(LivingEntity entity) {
		for (ItemStack stack : entity.getArmorSlots()) {
			if (EnigmaticEnchantmentHelper.getLevel(stack,
					net.minecraft.world.item.enchantment.Enchantments.AQUA_AFFINITY) > 0)
				return true;
		}

		return false;
	}

	public static boolean isTreasure(Holder<Enchantment> enchantment) {
		return enchantment.is(EnchantmentTags.TREASURE);
	}

	public static float wrathBonus(int level) {
		return level * 1.25F;
	}

	public static float torrentBonus(LivingEntity target, int level) {
		boolean vulnerable = target.fireImmune() || target.isSensitiveToWater() || target instanceof EnderDragon;
		return vulnerable ? level * 2.5F : 0F;
	}

	public static float slayerBonus(LivingEntity attacker, LivingEntity target, int level) {
		float calculated = target instanceof net.minecraft.world.entity.monster.Monster ? level * 1.5F : 0F;
		return calculated * RegisteredMeleeAttack.getRegisteredAttackStregth(attacker);
	}

	public static void sorrowDebuff(Player player, float damage) {
		if (player.getRandom().nextDouble() >= 0.1)
			return;

		float severity = damage > 4 ? damage / 4 : 1;
		severity *= 0.5F + player.getRandom().nextFloat();

		int amplifier = (int) (severity / 2);

		if (amplifier > 3) {
			amplifier = 3;
		}

		Holder<MobEffect> debuff = SORROW_DEBUFFS.get(player.getRandom().nextInt(SORROW_DEBUFFS.size()));
		MobEffectInstance instance = new MobEffectInstance(debuff, (int) (300 * severity), amplifier, false, true);

		player.addEffect(instance);
	}

}
