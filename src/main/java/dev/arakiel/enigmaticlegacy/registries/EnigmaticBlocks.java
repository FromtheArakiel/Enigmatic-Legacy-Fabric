package dev.arakiel.enigmaticlegacy.registries;

import dev.arakiel.enigmaticlegacy.blocks.BlockAstralDust;
import dev.arakiel.enigmaticlegacy.blocks.BlockBigLamp;
import dev.arakiel.enigmaticlegacy.blocks.BlockCosmicCake;
import dev.arakiel.enigmaticlegacy.blocks.BlockEndAnchor;
import dev.arakiel.enigmaticlegacy.blocks.BlockMassiveLamp;
import dev.arakiel.enigmaticlegacy.blocks.BlockStarFabric;
import dev.arakiel.enigmaticlegacy.etherium.blocks.BlockEtherium;
import dev.arakiel.enigmaticlegacy.items.CosmicCake;
import dev.arakiel.enigmaticlegacy.items.EndAnchor;
import dev.arakiel.enigmaticlegacy.items.generic.GenericBlockItem;
import dev.arakiel.gemini.registration.container.BlockRegistryContainer;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.Block;

public class EnigmaticBlocks implements BlockRegistryContainer {
	public static final BlockMassiveLamp MASSIVE_LAMP = new BlockMassiveLamp();

	public static final BlockMassiveLamp MASSIVE_SHROOMLAMP = new BlockMassiveLamp();

	public static final BlockMassiveLamp MASSIVE_REDSTONELAMP = new BlockMassiveLamp();

	public static final BlockBigLamp BIG_LAMP = new BlockBigLamp();

	public static final BlockBigLamp BIG_SHROOMLAMP = new BlockBigLamp();

	public static final BlockBigLamp BIG_REDSTONELAMP = new BlockBigLamp();

	public static final BlockEtherium ETHERIUM_BLOCK = new BlockEtherium();

	public static final BlockCosmicCake COSMIC_CAKE = new BlockCosmicCake();

	public static final BlockAstralDust ASTRAL_BLOCK = new BlockAstralDust();

	public static final BlockEndAnchor END_ANCHOR = new BlockEndAnchor();

	public static final BlockStarFabric STAR_FABRIC = new BlockStarFabric();

	@Override
	public BlockItem createBlockItem(Block block, String identifier) {
		if (block == COSMIC_CAKE) {
			return new CosmicCake();
		}
		if (block == END_ANCHOR) {
			return new EndAnchor();
		}
		if (block == ETHERIUM_BLOCK) {
			return new GenericBlockItem(block, GenericBlockItem.getDefaultProperties().rarity(Rarity.RARE));
		}
		if (block == ASTRAL_BLOCK || block == STAR_FABRIC) {
			return new GenericBlockItem(block,
					GenericBlockItem.getDefaultProperties().rarity(Rarity.EPIC));
		}
		return new GenericBlockItem(block, new Item.Properties());
	}

}
