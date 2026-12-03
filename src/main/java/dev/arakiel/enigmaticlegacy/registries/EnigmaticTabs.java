package dev.arakiel.enigmaticlegacy.registries;

import dev.arakiel.enigmaticlegacy.EnigmaticLegacy;
import dev.arakiel.enigmaticlegacy.handlers.CreativeTabContents;
import dev.arakiel.gemini.creative.GeminiCreativeTabs;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

public class EnigmaticTabs {
	public static ResourceKey<CreativeModeTab> MAIN_KEY;
	public static ResourceKey<CreativeModeTab> POTIONS_KEY;
	public static CreativeModeTab MAIN;
	public static CreativeModeTab POTIONS;

	static {
		MAIN_KEY = GeminiCreativeTabs.register(
				ModRegistration.id("tab_main"),
				Component.translatable("itemGroup.enigmaticCreativeTab"),
				() -> new ItemStack(EnigmaticItems.ENIGMATIC_ITEM),
				output -> CreativeTabContents.fill(output, MAIN));
		POTIONS_KEY = GeminiCreativeTabs.register(
				ModRegistration.id("tab_potions"),
				Component.translatable("itemGroup.enigmaticPotionCreativeTab"),
				() -> new ItemStack(EnigmaticItems.RECALL_POTION),
				output -> CreativeTabContents.fill(output, POTIONS));
		MAIN = BuiltInRegistries.CREATIVE_MODE_TAB.get(MAIN_KEY);
		POTIONS = BuiltInRegistries.CREATIVE_MODE_TAB.get(POTIONS_KEY);
	}

	private EnigmaticTabs() {

	}

	public static void init() {
		EnigmaticLegacy.LOGGER.info("Creative tabs registered.");
	}

}
