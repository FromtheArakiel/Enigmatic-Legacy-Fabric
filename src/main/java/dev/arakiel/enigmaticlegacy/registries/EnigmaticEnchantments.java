package dev.arakiel.enigmaticlegacy.registries;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.enchantment.Enchantment;

/**
 * Enchantments became a data driven registry in 1.21, so the definitions of the original mod are
 * rebuilt here as code registered entries.
 */

public class EnigmaticEnchantments {
	public static final ResourceKey<Enchantment> SHARPSHOOTER = key("sharpshooter");
	public static final ResourceKey<Enchantment> CEASELESS = key("ceaseless");
	public static final ResourceKey<Enchantment> TORRENT = key("torrent");
	public static final ResourceKey<Enchantment> WRATH = key("wrath");
	public static final ResourceKey<Enchantment> SLAYER = key("slayer");
	public static final ResourceKey<Enchantment> NEMESIS = key("nemesis");
	public static final ResourceKey<Enchantment> ETERNAL_BINDING = key("eternal_binding");
	public static final ResourceKey<Enchantment> SORROW = key("sorrow");

	private EnigmaticEnchantments() {

	}

	private static ResourceKey<Enchantment> key(String name) {
		return ResourceKey.create(Registries.ENCHANTMENT, ModRegistration.id(name));
	}

}
