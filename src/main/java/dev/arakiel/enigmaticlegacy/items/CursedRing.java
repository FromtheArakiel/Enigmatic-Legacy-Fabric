package dev.arakiel.enigmaticlegacy.items;

import dev.arakiel.enigmaticlegacy.objects.Perhaps;

import dev.arakiel.enigmaticlegacy.api.client.ClientBridge;
import net.minecraft.world.item.Item;
import net.minecraft.core.Holder;
import dev.arakiel.enigmaticlegacy.api.items.TooltipItem;
import dev.arakiel.enigmaticlegacy.api.items.TooltipData;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.jetbrains.annotations.Nullable;

import dev.arakiel.enigmaticlegacy.EnigmaticLegacy;
import dev.arakiel.enigmaticlegacy.config.EnigmaticConfigDefinitions.Client;
import dev.arakiel.enigmaticlegacy.config.EnigmaticConfigDefinitions.Common;
import dev.arakiel.enigmaticlegacy.handlers.SuperpositionHandler;
import dev.arakiel.enigmaticlegacy.helpers.ItemLoreHelper;
import dev.arakiel.enigmaticlegacy.items.generic.ItemBaseCurio;
import dev.arakiel.enigmaticlegacy.registries.EnigmaticItems;
import dev.arakiel.enigmaticlegacy.triggers.CursedRingEquippedTrigger;
import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Multimap;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Bee;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.entity.monster.piglin.PiglinAi;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.core.registries.BuiltInRegistries;
import dev.arakiel.curiosfabric.api.SlotContext;
import dev.arakiel.curiosfabric.api.type.capability.ICurio.DropRule;

public class CursedRing extends ItemBaseCurio implements TooltipItem {
	public static Perhaps painMultiplier;
	public static Perhaps monsterDamageDebuff;
	public static Perhaps armorDebuff;
	public static Perhaps experienceBonus;
	public static int fortuneBonus;
	public static int lootingBonus;
	public static int enchantingBonus;

	public static Perhaps knockbackDebuff;
	public static double neutralAngerRange;
	public static double neutralXRayRange;
	public static double endermenRandomportRange;
	public static double endermenRandomportFrequency;
	public static boolean saveTheBees;
	public static boolean enableSpecialDrops;
	public static boolean enableLore;
	public static boolean concealAbilities;
	public static boolean disableInsomnia;

	public static boolean ultraHardcore;
	public static boolean autoEquip;
	public static final List<ResourceLocation> neutralAngerBlacklist = new ArrayList<>();

	public static double superCursedTime;

        public static void onConfig(Common config) {
                painMultiplier = new Perhaps(config.CursedRingPainModifier);
                monsterDamageDebuff = new Perhaps(config.CursedRingMonsterDamageDebuff);
                armorDebuff = new Perhaps(config.CursedRingArmorDebuff);
                experienceBonus = new Perhaps(config.CursedRingExperienceBonus);
                fortuneBonus = config.CursedRingFortuneBonus;
                lootingBonus = config.CursedRingLootingBonus;
                enchantingBonus = config.CursedRingEnchantingBonus;
                enableSpecialDrops = config.CursedRingEnableSpecialDrops;
                ultraHardcore = config.CursedRingUltraHardcore;
                autoEquip = config.CursedRingAutoEquip;
                disableInsomnia = config.CursedRingdisableInsomnia;
                knockbackDebuff = new Perhaps(config.CursedRingKnockbackDebuff);
                neutralAngerRange = config.CursedRingNeutralAngerRange;
                neutralXRayRange = config.CursedRingNeutralXRayRange;
                endermenRandomportFrequency = config.CursedRingEndermenRandomportFrequency;
                endermenRandomportRange = config.CursedRingEndermenRandomportRange;
                superCursedTime = config.CursedRingSuperCursedTime;
                saveTheBees = config.CursedRingDontTouchMyBees;
                neutralAngerBlacklist.clear();
                neutralAngerBlacklist.add(ResourceLocation.fromNamespaceAndPath("the_bumblezone", "bee_queen"));
                config.CursedRingNeutralAngerBlacklist.stream()
                                .map(ResourceLocation::parse)
                                .forEach(neutralAngerBlacklist::add);
        }

        public static void onClientConfig(Client config) {
                enableLore = config.CursedRingDisplayLore;
                concealAbilities = config.CursedRingConcealAbilities;
	}

	public CursedRing() {
		super(ItemBaseCurio.getDefaultProperties().rarity(Rarity.EPIC));
	}

	@Override
	public void addTooltip(ItemStack stack, Level worldIn, TooltipData data, List<Component> list) {
		ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.void");

		if (data.shiftDown()) {
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.cursedRing3");
			if (painMultiplier.asMultiplier() == 2.0) {
				ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.cursedRing4");
			} else {
				ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.cursedRing4_alt", ChatFormatting.GOLD, painMultiplier+"%");
			}
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.cursedRing5");
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.cursedRing6", ChatFormatting.GOLD, armorDebuff+"%");
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.cursedRing7", ChatFormatting.GOLD, monsterDamageDebuff+"%");
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.cursedRing8");
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.cursedRing9");
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.cursedRing10");
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.void");
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.cursedRing11");
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.cursedRing12", ChatFormatting.GOLD, lootingBonus);
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.cursedRing13", ChatFormatting.GOLD, fortuneBonus);
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.cursedRing14", ChatFormatting.GOLD, experienceBonus+"%");
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.cursedRing15", ChatFormatting.GOLD, enchantingBonus);
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.cursedRing16");
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.cursedRing17");
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.cursedRing18");
		} else {
			if (enableLore) {
				ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.cursedRingLore1");
				ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.cursedRingLore2");
				ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.cursedRingLore3");
				ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.cursedRingLore4");
				ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.cursedRingLore5");
				ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.cursedRingLore6");
				ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.cursedRingLore7");
				ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.void");
			}
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.eternallyBound1");

			if (dev.arakiel.enigmaticlegacy.api.client.ClientBridge.getClientPlayer() != null && SuperpositionHandler.canUnequipBoundRelics(dev.arakiel.enigmaticlegacy.api.client.ClientBridge.getClientPlayer())) {
				ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.eternallyBound2_creative");
			} else {
				ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.eternallyBound2");
			}

			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.void");
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.holdShift");
		}

	}

	@Override
	public Multimap<Holder<Attribute>, AttributeModifier> getAttributeModifiers(SlotContext slotContext, ResourceLocation id, ItemStack stack) {
		Multimap<Holder<Attribute>, AttributeModifier> atrributeMap = ArrayListMultimap.create();

		atrributeMap.put(Attributes.ARMOR, new AttributeModifier(ResourceLocation.parse("enigmaticlegacy:armor_modifier"), -armorDebuff.asModifier(), AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
		atrributeMap.put(Attributes.ARMOR_TOUGHNESS, new AttributeModifier(ResourceLocation.parse("enigmaticlegacy:armor_toughness_modifier"), -armorDebuff.asModifier(), AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));

		return atrributeMap;
	}

	@Override
	public List<Component> getAttributesTooltip(List<Component> tooltips, Item.TooltipContext context, ItemStack stack) {
		tooltips.clear();
		return tooltips;
	}

	@Override
	public boolean canUnequip(SlotContext context, ItemStack stack) {
		if (context.entity() instanceof Player player && SuperpositionHandler.canUnequipBoundRelics(player))
			return super.canUnequip(context, stack);
		else
			return false;
	}

	@Override
	public boolean canEquipFromUse(SlotContext context, ItemStack stack) {
		return false;
	}

	@Override
	public void onUnequip(SlotContext context, ItemStack newStack, ItemStack stack) {
		SuperpositionHandler.setCurrentWorldCursed(false);
	}

	@Override
	public void onEquip(SlotContext context, ItemStack prevStack, ItemStack stack) {
		// TODO Use Curios trigger for this
		if (context.entity() instanceof ServerPlayer player) {
			CursedRingEquippedTrigger.INSTANCE.trigger(player);
		}

		SuperpositionHandler.setCurrentWorldCursed(true);
	}

	@Override
	public DropRule getDropRule(SlotContext slotContext, DamageSource source, boolean recentlyHit, ItemStack stack) {
		return DropRule.ALWAYS_KEEP;
	}

	public boolean isItemDeathPersistent(ItemStack stack) {
		return stack.getItem().equals(this) || stack.getItem().equals(EnigmaticItems.ENIGMATIC_AMULET);
	}

	@Override
	public void inventoryTick(ItemStack stack, Level worldIn, Entity entityIn, int itemSlot, boolean isSelected) {
		// TODO Dirty self-equipping tricks
	}

	@Override
	public void curioTick(SlotContext context, ItemStack stack) {
		if (context.entity().level().isClientSide || !(context.entity() instanceof Player))
			return;

		Player player = (Player) context.entity();

		if (player.isCreative() || player.isSpectator())
			return;

		List<LivingEntity> genericMobs = player.level().getEntitiesOfClass(LivingEntity.class, SuperpositionHandler.getBoundingBoxAroundEntity(player, neutralAngerRange));
		List<EnderMan> endermen = player.level().getEntitiesOfClass(EnderMan.class, SuperpositionHandler.getBoundingBoxAroundEntity(player, endermenRandomportRange));

		for (EnderMan enderman : endermen) {
			if (random.nextDouble() <= (0.002 * endermenRandomportFrequency)) {
				if (enderman.teleportTowards(player) && player.hasLineOfSight(enderman)) {
					enderman.setTarget(player);
				}
			}
		}

		for (LivingEntity checkedEntity : genericMobs) {
			double visibility = player.getVisibilityPercent(checkedEntity);
			double angerDistance = Math.max(neutralAngerRange * visibility, neutralXRayRange);

			if (checkedEntity.distanceToSqr(player.getX(), player.getY(), player.getZ()) > angerDistance * angerDistance) {
				continue;
			}

			if (checkedEntity instanceof Piglin && !SuperpositionHandler.hasCurio(player, EnigmaticItems.AVARICE_SCROLL)) {
				Piglin piglin = (Piglin) checkedEntity;

				if (piglin.getTarget() == null || !piglin.getTarget().isAlive()) {
					if (player.hasLineOfSight(checkedEntity) || player.distanceTo(checkedEntity) <= neutralXRayRange) {
						PiglinAi.wasHurtBy(piglin, player);
					} else {
						continue;
					}
				}

			} else if (checkedEntity instanceof NeutralMob) {
				NeutralMob neutral = (NeutralMob) checkedEntity;

				if (neutralAngerBlacklist.contains(BuiltInRegistries.ENTITY_TYPE.getKey(checkedEntity.getType()))) {
					continue;
				}

				if (neutral instanceof TamableAnimal tamable && tamable.isTame()) {
					continue;
				} else if (SuperpositionHandler.hasItem(player, EnigmaticItems.ANIMAL_GUIDEBOOK)) {
					if (EnigmaticItems.ANIMAL_GUIDEBOOK.isTamableAnimal(checkedEntity)) {
						continue;
					}
				} else if (neutral instanceof IronGolem golem && golem.isPlayerCreated()) {
					continue;
				} else if (neutral instanceof Bee) {
					if (saveTheBees || SuperpositionHandler.hasItem(player, EnigmaticItems.ANIMAL_GUIDEBOOK)) {
						continue;
					}
				}

				if (neutral.getTarget() == null || !neutral.getTarget().isAlive()) {
					if (player.hasLineOfSight(checkedEntity) || player.distanceTo(checkedEntity) <= neutralXRayRange) {
						neutral.setTarget(player);
					} else {
						continue;
					}
				}
			}
		}

	}

	public double getAngerRange() {
		return neutralAngerRange;
	}

	@Override
	public int getFortuneLevel(SlotContext slotContext, LootContext lootContext, ItemStack curio) {
		return super.getFortuneLevel(slotContext, lootContext, curio) + fortuneBonus;
	}

	@Override
	public int getLootingLevel(SlotContext slotContext, net.minecraft.world.level.storage.loot.LootContext lootContext, ItemStack curio) {
		return super.getLootingLevel(slotContext, lootContext, curio) + lootingBonus;
	}

}
