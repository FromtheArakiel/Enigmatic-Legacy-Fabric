package dev.arakiel.enigmaticlegacy.registries;

import dev.arakiel.enigmaticlegacy.gui.containers.LoreInscriberContainer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;

public class EnigmaticMenus {
	public static final MenuType<LoreInscriberContainer> LORE_INSCRIBER_CONTAINER = ModRegistration.register(
			BuiltInRegistries.MENU, "lore_inscriber_container",
			() -> new MenuType<>(LoreInscriberContainer::new, FeatureFlags.VANILLA_SET));

	private EnigmaticMenus() {

	}

}
