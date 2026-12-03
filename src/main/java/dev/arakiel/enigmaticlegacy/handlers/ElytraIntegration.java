package dev.arakiel.enigmaticlegacy.handlers;

import dev.arakiel.enigmaticlegacy.registries.EnigmaticItems;
import net.fabricmc.fabric.api.entity.event.v1.EntityElytraEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ElytraItem;
import net.minecraft.world.item.ItemStack;

/**
 * Grants elytra flight for the Majestic Elytra, which the original delegated to the Caelus API.
 * Fabric API provides the two hooks below instead.
 */

public final class ElytraIntegration {

	private ElytraIntegration() {

	}

	public static void register() {
		EntityElytraEvents.ALLOW.register(ElytraIntegration::hasEnigmaticElytra);
		EntityElytraEvents.CUSTOM.register(ElytraIntegration::tickEnigmaticElytra);
	}

	private static boolean tickEnigmaticElytra(LivingEntity entity, boolean tickElytra) {
		ItemStack stack = SuperpositionHandler.getEnigmaticElytra(entity);
		if (stack == null || !stack.is(EnigmaticItems.ENIGMATIC_ELYTRA)
				|| !ElytraItem.isFlyEnabled(stack)) {
			return false;
		}

		if (tickElytra && entity.isFallFlying() && entity.getFallFlyingTicks() > 0) {
			EnigmaticItems.ENIGMATIC_ELYTRA.elytraFlightTick(
					stack, entity, entity.getFallFlyingTicks());
		}
		return true;
	}

	private static boolean hasEnigmaticElytra(LivingEntity entity) {
		ItemStack stack = SuperpositionHandler.getEnigmaticElytra(entity);

		return stack != null && !stack.isEmpty() && stack.is(EnigmaticItems.ENIGMATIC_ELYTRA)
				&& ElytraItem.isFlyEnabled(stack);
	}

}
