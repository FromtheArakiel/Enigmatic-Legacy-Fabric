package dev.arakiel.enigmaticlegacy.registries;

import java.util.function.Supplier;

import dev.arakiel.enigmaticlegacy.EnigmaticLegacy;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;

/**
 * Registration helper replacing the deferred registries of the original mod.
 */

public final class ModRegistration {

	private ModRegistration() {

	}

	public static ResourceLocation id(String path) {
		return ResourceLocation.fromNamespaceAndPath(EnigmaticLegacy.MODID, path);
	}

	public static <T> T register(Registry<? super T> registry, String name, Supplier<T> supplier) {
		return Registry.register(registry, ModRegistration.id(name), supplier.get());
	}

}
