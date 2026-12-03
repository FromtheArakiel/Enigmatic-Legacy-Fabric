package dev.arakiel.enigmaticlegacy.gui.containers;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.EnchantmentMenu;

/**
 * The custom enchanting container of the original mod relied on the internals of the 1.20
 * enchanting menu, most of which are private in 1.21. The behaviour of the mod is implemented
 * through {@code MixinEnchantmentContainer} on the vanilla menu instead, so this class is kept as
 * a plain extension of it.
 */

public class EnigmaticEnchantmentContainer extends EnchantmentMenu {

	public EnigmaticEnchantmentContainer(int id, Inventory inventory, ContainerLevelAccess access) {
		super(id, inventory, access);
	}

	/** Converts a vanilla menu into this container, keeping the identifier and access. */
	public static EnigmaticEnchantmentContainer fromOld(EnchantmentMenu oldContainer, Player player) {
		return new EnigmaticEnchantmentContainer(oldContainer.containerId, player.getInventory(),
				oldContainer.access);
	}

}
