package dev.arakiel.enigmaticlegacy.items;

import dev.arakiel.enigmaticlegacy.objects.Perhaps;

import net.minecraft.core.Holder;
import dev.arakiel.enigmaticlegacy.api.items.TooltipItem;
import dev.arakiel.enigmaticlegacy.api.items.TooltipData;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.function.Supplier;

import org.jetbrains.annotations.Nullable;

import dev.arakiel.enigmaticlegacy.EnigmaticLegacy;
import dev.arakiel.enigmaticlegacy.api.generic.SubscribeConfig;
import dev.arakiel.enigmaticlegacy.api.items.ISpellstone;
import dev.arakiel.enigmaticlegacy.handlers.SuperpositionHandler;
import dev.arakiel.enigmaticlegacy.helpers.ItemLoreHelper;
import dev.arakiel.enigmaticlegacy.items.generic.ItemSpellstoneCurio;
import dev.arakiel.enigmaticlegacy.config.EnigmaticConfig;
import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.core.registries.BuiltInRegistries;
import dev.arakiel.curiosfabric.api.SlotContext;

public class GolemHeart extends ItemSpellstoneCurio implements ISpellstone , TooltipItem {
	public static final List<Item> EXCLUDED_ARMOR = new ArrayList<>();
	private static String[] excludedArmorRaw = new String[0];
	public static int spellstoneCooldown;
	public static double defaultArmorBonus;
	public static double superArmorBonus;
	public static double superArmorToughnessBonus;
	public static Perhaps knockbackResistance;
	public static Perhaps meleeResistance;
	public static Perhaps explosionResistance;
	public static double vulnerabilityModifier;

	@SubscribeConfig
	public static void onConfig(EnigmaticConfig.Builder builder) {
		builder.pushPrefix("GolemHeart");

		spellstoneCooldown = builder
				.comment("Active ability cooldown for Heart of the Golem. Measured in ticks. 20 ticks equal to 1 second.")
				.getInt("Cooldown", 0);

		defaultArmorBonus = builder
				.comment("Default amount of armor points provided by Heart of the Golem.")
				.max(256)
				.getDouble("DefaultArmor", 4.0);

		superArmorBonus = builder
				.comment("The amount of armor points provided by Heart of the Golem when it's bearer has no armor equipped.")
				.max(256)
				.getDouble("SuperArmor", 16.0);

		superArmorToughnessBonus = builder
				.comment("The amount of armor toughness provided by Heart of the Golem when it's bearer has no armor equipped.")
				.max(256)
				.getDouble("SuperArmorToughness", 4.0);

		meleeResistance = builder
				.comment("Resistance to melee attacks provided by Heart of the Golem. Defined as percentage.")
				.max(100)
				.getPerhaps("MeleeResistance", 25);

		explosionResistance = builder
				.comment("Resistance to explosion damage provided by Heart of the Golem. Defined as percentage.")
				.max(100)
				.getPerhaps("ExplosionResistance", 40);

		knockbackResistance = builder
				.comment("Resistance to knockback provided by Heart of the Golem. Defined as percentage.")
				.max(100)
				.getPerhaps("KnockbackResistance", 100);

		vulnerabilityModifier = builder
				.comment("Modifier for Magic Damage vulnerability applied by Heart of the Golem. Default value of 2.0 means that player will receive twice as much damage from magic.")
				.min(1.0)
				.max(256)
				.getDouble("VulnerabilityModifier", 2.0);

		builder.popPrefix();

		excludedArmorRaw = builder.getStringList("GolemHeartExcludedArmor", builder.getCurrentCategory(), new String[] { "minecraft:elytra", "enigmaticlegacy:enigmatic_elytra" },
				"List of items that should not be counted as armor by Heart of the Golem, even when equipped in armor slots.");
	}

	public static void buildArmorExclusions() {
		Arrays.stream(excludedArmorRaw).forEach(entry -> {
			Item item = BuiltInRegistries.ITEM.get(ResourceLocation.parse(entry));

			if (item != null) {
				EXCLUDED_ARMOR.add(item);
			} else {
				EnigmaticLegacy.LOGGER.error("Could not find excluded item when parsing config: " + entry);
			}
		});
	}

	//private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(EnigmaticLegacy.MODID, "textures/models/armor/dark_armor.png");
	public Object model;

	public Multimap<Holder<Attribute>, AttributeModifier> attributesDefault = HashMultimap.create();
	public Multimap<Holder<Attribute>, AttributeModifier> attributesNoArmor = HashMultimap.create();

	public GolemHeart() {
		super(ItemSpellstoneCurio.getDefaultProperties().rarity(Rarity.UNCOMMON));

		this.immunityList.add(DamageTypes.CACTUS);
		this.immunityList.add(DamageTypes.CRAMMING);
		this.immunityList.add(DamageTypes.IN_WALL);
		this.immunityList.add(DamageTypes.FALLING_BLOCK);
		this.immunityList.add(DamageTypes.SWEET_BERRY_BUSH);

		Supplier<Float> meleeResistanceSupplier = () -> meleeResistance.asModifierInverted();
		Supplier<Float> explosionResistanceSupplier = () -> explosionResistance.asModifierInverted();
		Supplier<Float> magicVulnerabilitySupplier = () -> (float) vulnerabilityModifier;

		this.resistanceList.put(DamageTypes.GENERIC, meleeResistanceSupplier);
		this.resistanceList.put(DamageTypes.MOB_ATTACK, meleeResistanceSupplier);
		this.resistanceList.put(DamageTypes.PLAYER_ATTACK, meleeResistanceSupplier);
		this.resistanceList.put(DamageTypes.EXPLOSION, explosionResistanceSupplier);
		this.resistanceList.put(DamageTypes.PLAYER_EXPLOSION, explosionResistanceSupplier);

		this.resistanceList.put(DamageTypes.MAGIC, magicVulnerabilitySupplier);
		this.resistanceList.put(DamageTypes.WITHER, magicVulnerabilitySupplier);
		this.resistanceList.put(DamageTypes.DRAGON_BREATH, magicVulnerabilitySupplier);

		this.initAttributes();
	}

	private void initAttributes() {
		this.attributesDefault.put(Attributes.ARMOR, new AttributeModifier(ResourceLocation.fromNamespaceAndPath(EnigmaticLegacy.MODID, "golemheart_dab"), defaultArmorBonus, AttributeModifier.Operation.ADD_VALUE));
		this.attributesDefault.put(Attributes.KNOCKBACK_RESISTANCE, new AttributeModifier(ResourceLocation.fromNamespaceAndPath(EnigmaticLegacy.MODID, "golemheart_kr"), knockbackResistance.asModifier(false), AttributeModifier.Operation.ADD_VALUE));

		this.attributesNoArmor.put(Attributes.ARMOR, new AttributeModifier(ResourceLocation.fromNamespaceAndPath(EnigmaticLegacy.MODID, "golemheart_sab"), superArmorBonus, AttributeModifier.Operation.ADD_VALUE));
		this.attributesNoArmor.put(Attributes.ARMOR_TOUGHNESS, new AttributeModifier(ResourceLocation.fromNamespaceAndPath(EnigmaticLegacy.MODID, "golemheart_stb"), superArmorToughnessBonus, AttributeModifier.Operation.ADD_VALUE));
		this.attributesNoArmor.put(Attributes.KNOCKBACK_RESISTANCE, new AttributeModifier(ResourceLocation.fromNamespaceAndPath(EnigmaticLegacy.MODID, "golemheart_kr"), knockbackResistance.asModifier(false), AttributeModifier.Operation.ADD_VALUE));
	}

	@Override
	public void addTooltip(ItemStack stack, Level worldIn, TooltipData data, List<Component> list) {
		ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.void");

		if (data.shiftDown()) {
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.golemHeart1");
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.golemHeart2");
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.void");
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.golemHeartCooldown", ChatFormatting.GOLD, ((spellstoneCooldown)) / 20.0F);
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.void");
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.golemHeart3");
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.golemHeart4", ChatFormatting.GOLD, (int) defaultArmorBonus);
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.golemHeart5");
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.golemHeart6", ChatFormatting.GOLD, (int) superArmorBonus, (int) superArmorToughnessBonus);
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.golemHeart7", ChatFormatting.GOLD, explosionResistance.asPercentage() + "%");
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.golemHeart8", ChatFormatting.GOLD, meleeResistance.asPercentage() + "%");
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.golemHeart9", ChatFormatting.GOLD, knockbackResistance.asPercentage() + "%");
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.golemHeart10");
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.golemHeart11");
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
	public void onUnequip(SlotContext context, ItemStack newStack, ItemStack stack) {
		if (context.entity() instanceof ServerPlayer player) {
			AttributeMap map = player.getAttributes();
			map.removeAttributeModifiers(this.attributesDefault);
			map.removeAttributeModifiers(this.attributesNoArmor);
		}
	}

	@Override
	public void curioTick(SlotContext context, ItemStack stack) {
		if (context.entity() instanceof ServerPlayer player) {
			AttributeMap map = player.getAttributes();

			if (SuperpositionHandler.hasAnyArmor(player)) {
				// Removes attributes
				map.removeAttributeModifiers(this.attributesDefault);
				map.removeAttributeModifiers(this.attributesNoArmor);

				// Applies new attributes
				map.addTransientAttributeModifiers(this.attributesDefault);
			} else {
				// Removes attributes
				map.removeAttributeModifiers(this.attributesDefault);
				map.removeAttributeModifiers(this.attributesNoArmor);

				// Applies new attributes
				map.addTransientAttributeModifiers(this.attributesNoArmor);
			}

		}
	}

	/*
	 @Override
	 protected DarkArmorModel getModel() {

		 if (this.model == null) {
			 this.model = new DarkArmorModel(EquipmentSlot.MAINHAND);
		 }

		boolean shouldUpdate = false;

		for (AnchorType anchorType : AnchorType.values()) {

			float offsetX = 0F, offsetY = 0F, offsetZ = 0F;

			offsetX = ArmorOffsetConfig.x(anchorType);
			offsetY = ArmorOffsetConfig.y(anchorType);
			offsetZ = ArmorOffsetConfig.z(anchorType);

			if (SpecialArmorModelRenderer.offsetMap.getOrDefault(anchorType.name + "_x", -32768F) != offsetX || SpecialArmorModelRenderer.offsetMap.getOrDefault(anchorType.name + "_y", -32768F) != offsetY || SpecialArmorModelRenderer.offsetMap.getOrDefault(anchorType.name + "_z", -32768F) != offsetZ) {
				SpecialArmorModelRenderer.offsetMap.put(anchorType.name + "_x", offsetX);
				SpecialArmorModelRenderer.offsetMap.put(anchorType.name + "_y", offsetY);
				SpecialArmorModelRenderer.offsetMap.put(anchorType.name + "_z", offsetZ);

				shouldUpdate = true;
			}

		}

		if (shouldUpdate)
			this.model = new DarkArmorModel(EquipmentSlot.MAINHAND);

	     return (DarkArmorModel) this.model;
	 }
	 */
}
