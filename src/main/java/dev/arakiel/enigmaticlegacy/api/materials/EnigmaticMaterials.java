package dev.arakiel.enigmaticlegacy.api.materials;

import net.minecraft.resources.ResourceLocation;
import java.util.Objects;
import java.util.function.Supplier;

import dev.arakiel.enigmaticlegacy.EnigmaticLegacy;
import dev.arakiel.enigmaticlegacy.etherium.core.IEtheriumConfig;
import dev.arakiel.enigmaticlegacy.items.EldritchPan;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/**
 * Tools material provider. The harvest level of the original is expressed through the
 * "incorrect blocks for drops" tag of 1.21.
 * @author Integral
 */

public enum EnigmaticMaterials implements Tier {
	ELDRITCH_PAN(0, 4000, 6.0F, 3.0F, 24, EldritchPan::getRepairMaterial),
	FORBIDDEN_AXE(0, 2000, 6.0F, 3.0F, 16, () -> Ingredient.EMPTY),
	ENDER_SLAYER(0, 2000, 6.0F, 3.0F, 16, () -> Ingredient.of(Blocks.OBSIDIAN)),
	ETHERIUM(5, 3000, 8.0F, 5.0F, 32, () -> getEtheriumConfig().getRepairMaterial()),
	CREATION(6, 10000, 32.0F, 0.0F, 40, () -> Ingredient.EMPTY);

	public static final TagKey<Block> INCORRECT_FOR_ETHERIUM = TagKey.create(
			net.minecraft.core.registries.Registries.BLOCK,
			net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(EnigmaticLegacy.MODID,
					"incorrect_for_etherium_tool"));
	public static final TagKey<Block> INCORRECT_FOR_CREATION = TagKey.create(
			net.minecraft.core.registries.Registries.BLOCK,
			net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(EnigmaticLegacy.MODID,
					"incorrect_for_creation_tool"));

	private static IEtheriumConfig etheriumConfig;

	private final int harvestLevel;
	private final int maxUses;
	private final float efficiency;
	private final float attackDamage;
	private final int enchantability;
	private final Supplier<Ingredient> repairMaterial;

	private EnigmaticMaterials(int harvestLevelIn, int maxUsesIn, float efficiencyIn, float attackDamageIn,
			int enchantabilityIn, Supplier<Ingredient> repairMaterialIn) {
		this.harvestLevel = harvestLevelIn;
		this.maxUses = maxUsesIn;
		this.efficiency = efficiencyIn;
		this.attackDamage = attackDamageIn;
		this.enchantability = enchantabilityIn;
		this.repairMaterial = repairMaterialIn;
	}

	@Override
	public int getUses() {
		return this.maxUses;
	}

	@Override
	public float getSpeed() {
		return this.efficiency;
	}

	@Override
	public float getAttackDamageBonus() {
		return this.attackDamage;
	}

	@Override
	public TagKey<Block> getIncorrectBlocksForDrops() {
		return switch (this.harvestLevel) {
			case 5 -> EnigmaticMaterials.INCORRECT_FOR_ETHERIUM;
			case 6 -> EnigmaticMaterials.INCORRECT_FOR_CREATION;
			default -> net.minecraft.tags.BlockTags.INCORRECT_FOR_WOODEN_TOOL;
		};
	}

	@Override
	public int getEnchantmentValue() {
		return this.enchantability;
	}

	@Override
	public Ingredient getRepairIngredient() {
		return this.repairMaterial.get();
	}

	public static IEtheriumConfig getEtheriumConfig() {
		return etheriumConfig;
	}

	public static void setEtheriumConfig(IEtheriumConfig config) {
		etheriumConfig = Objects.requireNonNull(config);
	}

}
