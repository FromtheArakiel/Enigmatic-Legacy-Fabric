package dev.arakiel.enigmaticlegacy.handlers;

import dev.arakiel.enigmaticlegacy.api.items.ICreativeTabMember;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.CreativeModeTab;

/**
 * Fills the creative tabs of the mod, replacing the Forge event based approach of the original.
 */

public final class CreativeTabContents {

	private CreativeTabContents() {

	}

	public static void register() {
	}

	public static void fill(CreativeModeTab.Output entries, CreativeModeTab tab) {
		BuiltInRegistries.ITEM.stream().forEach(item -> {
			if (item instanceof ICreativeTabMember member) {
				if (member.getCreativeTab() != tab)
					return;

				member.getCreativeTabStacks().forEach(entries::accept);
			}
		});
	}

}
