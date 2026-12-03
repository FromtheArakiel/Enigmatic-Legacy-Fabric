package dev.arakiel.enigmaticlegacy.api.items;

import java.util.List;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Items of the mod contribute their tooltip lines through this method, which the client side fills
 * in from {@code ItemTooltipCallback}. The original mod used {@code appendHoverText}, which cannot
 * live in the common source set because it depends on client only key state.
 */

public interface TooltipItem {
	default void addTooltip(ItemStack stack, Level level, TooltipData data, List<Component> lines) {
		// NO-OP
	}
}
