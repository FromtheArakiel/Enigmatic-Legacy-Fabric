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
import dev.arakiel.enigmaticlegacy.api.generic.SubscribeConfig;
import dev.arakiel.enigmaticlegacy.handlers.SuperpositionHandler;
import dev.arakiel.enigmaticlegacy.helpers.ItemLoreHelper;
import dev.arakiel.enigmaticlegacy.items.generic.ItemBaseCurio;
import dev.arakiel.enigmaticlegacy.registries.EnigmaticItems;
import dev.arakiel.enigmaticlegacy.triggers.CursedRingEquippedTrigger;
import dev.arakiel.enigmaticlegacy.config.EnigmaticConfig;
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

	@SubscribeConfig(receiveClient = true)
	public static void onConfig(EnigmaticConfig.Builder builder) {
		String prevCategory = builder.getCurrentCategory();
		builder.popCategory();

		builder.pushCategory("The Seven Curses", "Config options directly affecting Ring of the Seven Curses");
		builder.pushPrefix("CursedRing");

		if (builder.isClient()) {
			enableLore = builder
					.comment("Set to false to disable displaying lore on Ring of the Seven Curses. Useful if you are a modpack"
							+ " developer wanting to have your own.")
					.getBoolean("DisplayLore", true);
			concealAbilities = builder
					.comment("If true, tooltip of Ring of the Seven Curses cannot be read before it is equipped. Fun way to"
							+ " teach players that not every mystery is worth investigating.")
					.getBoolean("ConcealAbilities", false);
		} else {
			painMultiplier = builder
					.comment("Defines how much damage bearers of the ring receive from any source. Measured as percentage.")
					.getPerhaps("PainModifier", 200);

			monsterDamageDebuff = builder
					.comment("How much damage monsters receive from bearers of the ring will be decreased, in percents.")
					.getPerhaps("MonsterDamageDebuff", 50);

			armorDebuff = builder
					.comment("How much less effective armor will be for those who bear the ring. Measured as percetage.")
					.max(100)
					.getPerhaps("ArmorDebuff", 30);

			experienceBonus = builder
					.comment("How much experience will drop from mobs to bearers of the ring, measured in percents.")
					.getPerhaps("ExperienceBonus", 400);

			fortuneBonus = builder
					.comment("How many bonus Fortune levels ring provides")
					.getInt("FortuneBonus", 1);

			lootingBonus = builder
					.comment("How many bonus Looting levels ring provides")
					.getInt("LootingBonus", 1);

			enchantingBonus = builder
					.comment("How much additional Enchanting Power ring provides in Enchanting Table.")
					.getInt("EnchantingBonus", 10);

			enableSpecialDrops = builder
					.comment("Set to false to disable ALL special drops that can be obtained from vanilla mobs when "
							+ "bearing Ring of the Seven Curses.")
					.getBoolean("EnableSpecialDrops", true);

			ultraHardcore = builder
					.comment("If true, Ring of the Seven Curses will be equipped into player's ring slot right away when "
							+ "entering a new world, instead of just being added to their inventory.")
					.getBoolean("UltraHardcore", false);

			autoEquip = builder
					.comment("If true, Ring of the Seven Curses will be equipped into player's ring slot right away when "
							+ "it enters their inventory. This is different from ultra hardcore option as the way through "
							+ "which ring ends up in player's inventory does not matter.")
					.getBoolean("AutoEquip", false);

			disableInsomnia = builder
					.comment("Set to true to prevent curse of insomnia from actually doing anything.")
					.getBoolean("disableInsomnia", false);

			knockbackDebuff = builder
					.comment("How much knockback bearers of the ring take, measured in percents.")
					.getPerhaps("KnockbackDebuff", 200);

			neutralAngerRange = builder
					.comment("Range in which neutral creatures are angered against bearers of the ring.")
					.min(4)
					.getDouble("NeutralAngerRange", 24);

			neutralXRayRange = builder
					.comment("Range in which neutral creatures can see and target bearers of the ring even if they can't directly see them.")
					.getDouble("NeutralXRayRange", 4);

			endermenRandomportFrequency = builder
					.comment("Allows to adjust how frequently Endermen will try to randomly teleport to player bearing the ring, even "
							+ "if they can't see the player and are not angered yet. Lower value = less probability of this happening.")
					.min(0.01)
					.getDouble("EndermenRandomportFrequency", 1);

			endermenRandomportRange = builder
					.comment("Range in which Endermen can try to randomly teleport to bearers of the ring.")
					.min(8)
					.getDouble("EndermenRandomportRange", 32);

			superCursedTime = builder
					.comment("A fraction of time the player should bear the Seven Curses to use Abyssal Artifacts.")
					.getDouble("SuperCursedTime", 0.995);

			builder.popCategory();
			builder.pushCategory("Save the Bees", "This category exists solely because of Jusey1z who really wanted to protect his bees."
					+ System.lineSeparator() + "Btw Jusey, when I said 'very cute though', I meant you. Bees are cute either of course.");

			saveTheBees = builder
					.comment("If true, bees will never affected by the Second Curse of Ring of the Seven Curses.")
					.getBoolean("DontTouchMyBees", false);

			// Ugly but gets the job done
			neutralAngerBlacklist.clear();

			// See https://github.com/Aizistral-Studios/Enigmatic-Legacy/pull/412
			neutralAngerBlacklist.add(ResourceLocation.fromNamespaceAndPath("the_bumblezone", "bee_queen"));

			String[] blacklist = builder.getStringList("CursedRingNeutralAngerBlacklist", "The Seven Curses", new String[0], "List of entities that should never be affected"
					+ " by the Second Curse of Ring of the Seven Curses. Examples: minecraft:iron_golem, minecraft:zombified_piglin. Changing this option required game restart to take effect.");

			Arrays.stream(blacklist).forEach(entry -> neutralAngerBlacklist.add(ResourceLocation.parse(entry)));
		}

		builder.popCategory();
		builder.popPrefix();
		builder.pushCategory(prevCategory);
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
