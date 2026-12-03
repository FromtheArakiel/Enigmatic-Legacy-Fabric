package dev.arakiel.enigmaticlegacy.registries;

import dev.arakiel.enigmaticlegacy.handlers.LootFunctionRevelation;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;

public class EnigmaticLootFunctions {
	public static final LootItemFunctionType<LootFunctionRevelation> REVELATION = Registry.register(
			BuiltInRegistries.LOOT_FUNCTION_TYPE, ModRegistration.id("revelation"),
			new LootItemFunctionType<>(LootFunctionRevelation.CODEC));

	private EnigmaticLootFunctions() {

	}

	public static void init() {
		// Touches the class so the loot function is registered during mod initialisation.
	}

}
