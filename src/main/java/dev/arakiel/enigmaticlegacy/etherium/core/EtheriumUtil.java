package dev.arakiel.enigmaticlegacy.etherium.core;

import dev.arakiel.enigmaticlegacy.config.EtheriumConfigHandler;
import dev.arakiel.enigmaticlegacy.etherium.blocks.BlockEtherium;
import dev.arakiel.enigmaticlegacy.etherium.items.EnderRod;
import dev.arakiel.enigmaticlegacy.etherium.items.EtheriumArmor;
import dev.arakiel.enigmaticlegacy.etherium.items.EtheriumAxe;
import dev.arakiel.enigmaticlegacy.etherium.items.EtheriumIngot;
import dev.arakiel.enigmaticlegacy.etherium.items.EtheriumNugget;
import dev.arakiel.enigmaticlegacy.etherium.items.EtheriumOre;
import dev.arakiel.enigmaticlegacy.etherium.items.EtheriumPickaxe;
import dev.arakiel.enigmaticlegacy.etherium.items.EtheriumScraps;
import dev.arakiel.enigmaticlegacy.etherium.items.EtheriumScythe;
import dev.arakiel.enigmaticlegacy.etherium.items.EtheriumShovel;
import dev.arakiel.enigmaticlegacy.etherium.items.EtheriumSword;

import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.Rarity;

public class EtheriumUtil {

	public static Properties defaultProperties(Class<?> itemClass) {
		IEtheriumConfig config = EtheriumConfigHandler.instance();
		Properties props = new Item.Properties();

		props.stacksTo(1);
		props.rarity(Rarity.RARE);

		return props;
	}

	private static boolean isAmong(Class<?> theClass, Class<?>... classList) {
		for (Class<?> someClass : classList) {
			if (theClass == someClass)
				return true;
		}

		return false;
	}

}
