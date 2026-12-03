package dev.arakiel.enigmaticlegacy.etherium.items;

import dev.arakiel.enigmaticlegacy.api.items.ICreativeTabMember;
import dev.arakiel.enigmaticlegacy.registries.EnigmaticTabs;
import dev.arakiel.enigmaticlegacy.etherium.core.EtheriumUtil;
import dev.arakiel.enigmaticlegacy.etherium.core.IEtheriumConfig;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;

public class EnderRod extends Item implements ICreativeTabMember {

	public EnderRod() {
		super(EtheriumUtil.defaultProperties(EnderRod.class).stacksTo(64));
	}

	@Override
	public CreativeModeTab getCreativeTab() {
		return EnigmaticTabs.MAIN;
	}
}
