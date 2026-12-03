package dev.arakiel.enigmaticlegacy.etherium.items;

import dev.arakiel.enigmaticlegacy.api.items.ICreativeTabMember;
import dev.arakiel.enigmaticlegacy.config.EtheriumConfigHandler;
import dev.arakiel.enigmaticlegacy.registries.EnigmaticTabs;
import dev.arakiel.enigmaticlegacy.etherium.core.EtheriumUtil;
import dev.arakiel.enigmaticlegacy.etherium.core.IEtheriumConfig;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;

public class EtheriumOre extends Item implements ICreativeTabMember {

	public EtheriumOre() {
		super(EtheriumUtil.defaultProperties(EtheriumOre.class).stacksTo(64).fireResistant());
	}

	@Override
	public CreativeModeTab getCreativeTab() {
		return EnigmaticTabs.MAIN;
	}

}
