package dev.arakiel.enigmaticlegacy.mixin;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import dev.arakiel.gemini.event.GeminiEvents;
import dev.arakiel.enigmaticlegacy.api.events.AnvilUpdateEvent;
import dev.arakiel.enigmaticlegacy.registries.EnigmaticItems;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.item.ItemStack;

/**
 * Fires {@link AnvilUpdateEvent} where Forge used to do it, so the Lore Fragment behaviour of the
 * original mod keeps working on Fabric.
 */
@Mixin(AnvilMenu.class)
public abstract class MixinAnvilMenu {

	@Shadow
	@Final
	private DataSlot cost;

	@Shadow
	private int repairItemCountCost;

	@Inject(method = "createResult", at = @At("TAIL"))
	private void enigmaticlegacy$fireAnvilUpdate(CallbackInfo info) {
		AccessorItemCombinerMenu accessor = (AccessorItemCombinerMenu) this;
		ItemStack left = accessor.enigmaticlegacy$getInputSlots().getItem(0);
		ItemStack right = accessor.enigmaticlegacy$getInputSlots().getItem(1);

		if (left.isEmpty() || left.getCount() != 1 || right.getItem() != EnigmaticItems.LORE_FRAGMENT)
			return;

		if (!right.has(DataComponents.CUSTOM_NAME) && !right.has(DataComponents.LORE))
			return;

		AnvilUpdateEvent event = new AnvilUpdateEvent(left, right, "", accessor.enigmaticlegacy$getResultSlots().getItem(0),
				this.cost.get(), accessor.enigmaticlegacy$getPlayer());
		GeminiEvents.post(event);

		if (event.getOutput() == null || event.getOutput().isEmpty())
			return;

		this.cost.set(event.getCost());
		this.repairItemCountCost = event.getMaterialCost();
		accessor.enigmaticlegacy$getResultSlots().setItem(0, event.getOutput());
	}

}
