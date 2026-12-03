package dev.arakiel.enigmaticlegacy.items.generic;

import java.util.Set;

import dev.arakiel.enigmaticlegacy.api.items.ICreativeTabMember;
import dev.arakiel.enigmaticlegacy.api.materials.EnigmaticMaterials;
import dev.arakiel.enigmaticlegacy.registries.EnigmaticTabs;
import com.google.common.collect.Sets;

import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.Tier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public abstract class ItemBaseTool extends DiggerItem implements ICreativeTabMember {
	public Set<TagKey<Block>> effectiveTags;
	private final Tier tier;

	public ItemBaseTool(float attackDamageIn, float attackSpeedIn, Tier tier, Properties builder, Set<TagKey<Block>> effectiveBlocksIn) {
		super(tier, effectiveBlocksIn.stream().findAny().get(),
				ItemBaseTool.withAttributes(builder, tier, attackDamageIn, attackSpeedIn));
		this.tier = tier;
		this.effectiveTags = effectiveBlocksIn;
	}

	/** The tool attributes are a data component in 1.21. */
	static Properties withAttributes(Properties builder, Tier tier, float attackDamage, float attackSpeed) {
		return builder.component(net.minecraft.core.component.DataComponents.ATTRIBUTE_MODIFIERS,
				DiggerItem.createAttributes(tier, attackDamage, attackSpeed));
	}

	@SuppressWarnings("unchecked")
	public ItemBaseTool(Tier tier) {
		this(4F, -2.8F, tier, ItemBaseTool.getDefaultProperties(), Sets.newHashSet(BlockTags.MINEABLE_WITH_PICKAXE));
	}

	@SuppressWarnings("unchecked")
	public ItemBaseTool() {
		this(4F, -2.8F, EnigmaticMaterials.ETHERIUM, ItemBaseTool.getDefaultProperties(), Sets.newHashSet(BlockTags.MINEABLE_WITH_PICKAXE));
	}

	@Override
	public boolean isCorrectToolForDrops(ItemStack stack, BlockState blockIn) {
		return super.isCorrectToolForDrops(stack, blockIn) || this.hasAnyTag(blockIn, this.effectiveTags);
	}

	@Override
	public float getDestroySpeed(ItemStack stack, BlockState state) {
		return !this.hasAnyTag(state, this.effectiveTags) ? super.getDestroySpeed(stack, state)
				: this.tier.getSpeed();
	}

	protected boolean hasAnyTag(BlockState state, Set<TagKey<Block>> tags) {
		return tags.stream().anyMatch(tag -> this.hasTag(state, tag));
	}

	protected boolean hasTag(BlockState state, TagKey<Block> tag) {
		return state.is(tag);
	}
	@Override
	public CreativeModeTab getCreativeTab() {
		return EnigmaticTabs.MAIN;
	}

	public static Properties getDefaultProperties() {
		Properties props = new Item.Properties();

		props.stacksTo(1);
		props.rarity(Rarity.COMMON);

		return props;
	}

}
