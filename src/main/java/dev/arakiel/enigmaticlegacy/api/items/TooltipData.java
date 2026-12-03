package dev.arakiel.enigmaticlegacy.api.items;

/**
 * The client side key state an item tooltip may depend on.
 */

public record TooltipData(boolean shiftDown, boolean controlDown, boolean altDown) {
	public static final TooltipData NONE = new TooltipData(false, false, false);
}
