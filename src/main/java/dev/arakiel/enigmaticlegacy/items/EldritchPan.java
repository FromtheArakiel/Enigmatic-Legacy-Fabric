package dev.arakiel.enigmaticlegacy.items;

import net.minecraft.core.Holder;
import dev.arakiel.enigmaticlegacy.helpers.ItemNBTHelper;
import dev.arakiel.enigmaticlegacy.api.items.TooltipItem;
import dev.arakiel.enigmaticlegacy.api.items.TooltipData;
import java.util.*;

import dev.arakiel.enigmaticlegacy.EnigmaticLegacy;
import dev.arakiel.enigmaticlegacy.api.generic.SubscribeConfig;
import dev.arakiel.enigmaticlegacy.api.items.ICreativeTabMember;
import dev.arakiel.enigmaticlegacy.api.items.ICursed;
import dev.arakiel.enigmaticlegacy.api.items.ITaintable;
import dev.arakiel.enigmaticlegacy.api.materials.EnigmaticMaterials;
import dev.arakiel.enigmaticlegacy.handlers.SuperpositionHandler;
import dev.arakiel.enigmaticlegacy.helpers.ItemLoreHelper;
import dev.arakiel.enigmaticlegacy.items.generic.ItemBase;
import dev.arakiel.enigmaticlegacy.items.generic.ItemBaseTool;
import dev.arakiel.enigmaticlegacy.registries.EnigmaticItems;
import dev.arakiel.enigmaticlegacy.registries.EnigmaticSounds;
import dev.arakiel.enigmaticlegacy.registries.EnigmaticTabs;
import dev.arakiel.enigmaticlegacy.config.EnigmaticConfig;
import com.google.common.collect.*;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class EldritchPan extends TieredItem implements ICursed, ICreativeTabMember , TooltipItem {
	private static final UUID ARMOR_MODIFIER_UUID = UUID.fromString("2d5cac0e-598f-475b-97cb-c7ab4741d0f5");
	private static final ItemStack UNSUSPECTING_DIAMOND_SWORD = new ItemStack(Items.DIAMOND_SWORD);
	public static final Map<Player, Integer> HOLDING_DURATIONS = new WeakHashMap<>();

	public static double attackDamage;
	public static double attackSpeed;
	public static double armorValue;
	public static double lifeSteal;
	public static double hungerSteal;
	public static double uniqueDamageGain;
	public static double uniqueArmorGain;
    public static int uniqueGainLimit;

	@SubscribeConfig
	public static void onConfig(EnigmaticConfig.Builder builder) {
		builder.pushPrefix("EldritchPan");

		attackDamage = builder
				.comment("The base attack damage of The Voracious Pan.")
				.max(32768).getDouble("AttackDamage", 31);

		attackSpeed = builder
				.comment("The base attack speed of The Voracious Pan.")
				.minMax(32768).getDouble("AttackSpeed", -3.2);

		armorValue = builder
				.comment("The base armor value of The Voracious Pan.")
				.max(32768).getDouble("ArmorValue", 4);

		lifeSteal = builder
				.comment("Base Lifesteal fraction of The Voracious Pan.")
				.max(32768).getDouble("LifeSteal", 0.15);

		hungerSteal = builder
				.comment("Base Hungersteal value of The Voracious Pan.")
				.max(32768).getDouble("HungerSteal", 2);

		uniqueDamageGain = builder
				.comment("Base damage gain from unique mob kills for The Voracious Pan.")
				.max(32768).getDouble("UniqueDamageGain", 0.5);

		uniqueArmorGain = builder
				.comment("Base armor gain from unique mob kills for The Voracious Pan.")
				.max(32768).getDouble("UniqueArmorGain", 0.5);

		uniqueGainLimit = builder
				.comment("How many unique mob kills will count towards increasing the stats of The Voracious Pan.")
				.max(32768).getInt("UniqueGainLimit", 100);

		builder.popPrefix();
	}

	public EldritchPan() {
		super(EnigmaticMaterials.ELDRITCH_PAN, EldritchPan.buildProperties());

		DispenserBlock.registerBehavior(this, ArmorItem.DISPENSE_ITEM_BEHAVIOR);
	}

	/** The item attributes became a data component in 1.21. */
	private static Properties buildProperties() {
		ResourceLocation modifierId = ResourceLocation.fromNamespaceAndPath(EnigmaticLegacy.MODID,
				"weapon_modifier");
		AttributeModifier damage = new AttributeModifier(modifierId, attackDamage,
				AttributeModifier.Operation.ADD_VALUE);
		AttributeModifier speed = new AttributeModifier(modifierId, attackSpeed,
				AttributeModifier.Operation.ADD_VALUE);
		AttributeModifier armor = new AttributeModifier(modifierId, armorValue,
				AttributeModifier.Operation.ADD_VALUE);
		ItemAttributeModifiers modifiers = ItemAttributeModifiers.builder()
				.add(Attributes.ATTACK_DAMAGE, damage, EquipmentSlotGroup.MAINHAND)
				.add(Attributes.ATTACK_SPEED, speed, EquipmentSlotGroup.MAINHAND)
				.add(Attributes.ARMOR, armor, EquipmentSlotGroup.MAINHAND)
				.add(Attributes.ARMOR, armor, EquipmentSlotGroup.OFFHAND)
				.build();

		return ItemBaseTool.getDefaultProperties()
				.durability(4000)
				.rarity(Rarity.EPIC)
				.fireResistant()
				.component(DataComponents.ATTRIBUTE_MODIFIERS, modifiers);
	}

	@Override
	public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
		if (attacker.getRandom().nextDouble() < 0.0001) {
			attacker.level().playSound(null, attacker.getX(), attacker.getY(), attacker.getZ(),
					EnigmaticSounds.PAN_CLANG_FR, SoundSource.PLAYERS, 1F,
					attacker.level().random.nextFloat() * 0.2F + 0.8F);
		} else {
			attacker.level().playSound(null, attacker.getX(), attacker.getY(), attacker.getZ(),
					EnigmaticSounds.PAN_CLANG, SoundSource.PLAYERS, 0.5F,
					attacker.level().random.nextFloat() * 0.1F + 0.9F);
		}

		stack.hurtAndBreak(1, attacker, EquipmentSlot.MAINHAND);

		return true;
	}

	public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity entity) {
		if (state.getDestroySpeed(level, pos) != 0.0F) {
			stack.hurtAndBreak(2, entity, EquipmentSlot.MAINHAND);
		}

		return true;
	}

	@Override
	public void inventoryTick(ItemStack stack, Level worldIn, Entity entityIn, int itemSlot, boolean isSelected) {
		// NO-OP
	}

	@Override
	public void addTooltip(ItemStack stack, Level worldIn, TooltipData data, List<Component> tooltip) {
		if (data.shiftDown()) {
			String life = "+" + this.toString(100 * lifeSteal) + "%";
			String hunger = "+" + this.toString(hungerSteal);
			String damageGain = "+" + this.toString(uniqueDamageGain);
			String armorGain = "+" + this.toString(uniqueArmorGain);

			boolean noHunger = SuperpositionHandler.cannotHunger((EnigmaticLegacy.PROXY.getClientPlayer()));

			ItemLoreHelper.addLocalizedString(tooltip, "tooltip.enigmaticlegacy.eldritchPan1");
			ItemLoreHelper.addLocalizedString(tooltip, "tooltip.enigmaticlegacy.eldritchPan2");
			ItemLoreHelper.addLocalizedString(tooltip, "tooltip.enigmaticlegacy.void");
			ItemLoreHelper.addLocalizedString(tooltip, "tooltip.enigmaticlegacy.eldritchPan3",
					ChatFormatting.GOLD, life);

			if (!noHunger) {
				ItemLoreHelper.addLocalizedString(tooltip, "tooltip.enigmaticlegacy.eldritchPan4",
					ChatFormatting.GOLD, hunger);
			} else {
				ItemLoreHelper.addLocalizedString(tooltip, "tooltip.enigmaticlegacy.eldritchPan4_alt",
						ChatFormatting.GOLD, hunger);
			}

			ItemLoreHelper.addLocalizedString(tooltip, "tooltip.enigmaticlegacy.void");
			ItemLoreHelper.addLocalizedString(tooltip, "tooltip.enigmaticlegacy.eldritchPan5");
			ItemLoreHelper.addLocalizedString(tooltip, "tooltip.enigmaticlegacy.eldritchPan6");
			ItemLoreHelper.addLocalizedString(tooltip, "tooltip.enigmaticlegacy.void");

			if (!noHunger) {
				ItemLoreHelper.addLocalizedString(tooltip, "tooltip.enigmaticlegacy.eldritchPan7");
				ItemLoreHelper.addLocalizedString(tooltip, "tooltip.enigmaticlegacy.eldritchPan8");
			} else {
				ItemLoreHelper.addLocalizedString(tooltip, "tooltip.enigmaticlegacy.eldritchPan7_alt");
				ItemLoreHelper.addLocalizedString(tooltip, "tooltip.enigmaticlegacy.eldritchPan8_alt");
				ItemLoreHelper.addLocalizedString(tooltip, "tooltip.enigmaticlegacy.eldritchPan8p_alt");
			}
			ItemLoreHelper.addLocalizedString(tooltip, "tooltip.enigmaticlegacy.void");
			ItemLoreHelper.addLocalizedString(tooltip, "tooltip.enigmaticlegacy.eldritchPan9",
					ChatFormatting.GOLD, damageGain);
			ItemLoreHelper.addLocalizedString(tooltip, "tooltip.enigmaticlegacy.eldritchPan10",
					ChatFormatting.GOLD, armorGain);
			ItemLoreHelper.addLocalizedString(tooltip, "tooltip.enigmaticlegacy.void");
			ItemLoreHelper.indicateWorthyOnesOnly(tooltip);
		} else {
			ItemLoreHelper.addLocalizedString(tooltip, "tooltip.enigmaticlegacy.eldritchPanLore1");
			ItemLoreHelper.addLocalizedString(tooltip, "tooltip.enigmaticlegacy.void");
			ItemLoreHelper.addLocalizedString(tooltip, "tooltip.enigmaticlegacy.holdShift");
			ItemLoreHelper.addLocalizedString(tooltip, "tooltip.enigmaticlegacy.void");
			this.writeKillCount(tooltip, stack);
			ItemLoreHelper.addLocalizedString(tooltip, "tooltip.enigmaticlegacy.void");
			ItemLoreHelper.indicateCursedOnesOnly(tooltip);
		}
	}

	@Override
	public UseAnim getUseAnimation(ItemStack stack) {
		return UseAnim.BLOCK;
	}

	@Override
	public int getUseDuration(ItemStack stack, net.minecraft.world.entity.LivingEntity entity) {
		return 72000;
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level world, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);

		if (hand == InteractionHand.MAIN_HAND) {
			ItemStack offhandStack = player.getOffhandItem();

			if (offhandStack.getItem().getUseAnimation(offhandStack) == UseAnim.BLOCK)
				return InteractionResultHolder.pass(stack);
		}

		if (SuperpositionHandler.isTheCursedOne(player)) {
			player.startUsingItem(hand);
			return InteractionResultHolder.consume(stack);
		} else
			return InteractionResultHolder.pass(stack);
	}

	private void writeKillCount(List<Component> tooltip, ItemStack pan) {
		int kills = getKillCount(pan);

		ItemLoreHelper.addLocalizedString(tooltip, "tooltip.enigmaticlegacy.eldritchPanKills1",
				ChatFormatting.GOLD, kills);

		if (kills >= uniqueGainLimit) {
			ItemLoreHelper.addLocalizedString(tooltip, "tooltip.enigmaticlegacy.eldritchPanKillsMax");
		}
	}

	@Override
	public @Nullable CreativeModeTab getCreativeTab() {
		return EnigmaticTabs.MAIN;
	}

	private String toString(double value) {
		if (Math.floor(value) == value) {
			return Integer.toString((int) value);
		} else {
			return Double.toString(value);
		}
	}

	public static int getKillCount(ItemStack pan) {
		CompoundTag tag = ItemNBTHelper.getNBT(pan);

		if (tag == null || !tag.contains("PanUniqueKills", Tag.TAG_LIST))
			return 0;

		ListTag list = tag.getList("PanUniqueKills", Tag.TAG_STRING);

		return list.size();
	}

	public static List<ResourceLocation> getUniqueKills(ItemStack pan) {
		CompoundTag tag = ItemNBTHelper.getNBT(pan);

		if (tag == null || !tag.contains("PanUniqueKills", Tag.TAG_LIST))
			return Collections.emptyList();

		ListTag list = tag.getList("PanUniqueKills", Tag.TAG_STRING);

		return list.stream().map(e -> ResourceLocation.parse(((StringTag) e).getAsString())).toList();
	}

	public static void setUniqueKills(ItemStack pan, List<ResourceLocation> mobs) {
		CompoundTag tag = ItemNBTHelper.getNBT(pan);

		ListTag list = new ListTag();
		mobs.forEach(entity -> list.add(StringTag.valueOf(entity.toString())));
		tag.put("PanUniqueKills", list);

		ItemNBTHelper.setNBT(pan, tag);
	}

	public static void addUniqueKill(ItemStack pan, ResourceLocation mob) {
		CompoundTag tag = ItemNBTHelper.getNBT(pan);
		ListTag list;

		if (!tag.contains("PanUniqueKills", Tag.TAG_LIST)) {
			list = new ListTag();
		} else {
			list = tag.getList("PanUniqueKills", Tag.TAG_STRING);
		}

		list.add(StringTag.valueOf(mob.toString()));
		
		tag.put("PanUniqueKills", list);
		ItemNBTHelper.setNBT(pan, tag);
	}

	public static boolean addKillIfNotPresent(ItemStack pan, ResourceLocation mob) {
		List<ResourceLocation> kills = getUniqueKills(pan);

		if (kills.size() < 100 && !kills.contains(mob)) {
			addUniqueKill(pan, mob);
			return true;
		}

		return false;
	}

	public static Ingredient getRepairMaterial() {
		return Ingredient.of(
				Items.BEEF,
				Items.PORKCHOP,
				Items.MUTTON,
				Items.ROTTEN_FLESH,
				Items.APPLE,
				Items.GOLDEN_APPLE,
				Items.ENCHANTED_GOLDEN_APPLE,
				Items.POISONOUS_POTATO
		);
	}

	@Override
	public boolean isEnchantable(ItemStack stack) {
		return true;
	}

	@Override
	public int getEnchantmentValue() {
		return 24;
	}

}
