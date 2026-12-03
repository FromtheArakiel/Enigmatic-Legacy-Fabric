package dev.arakiel.enigmaticlegacy.mixin;

import dev.arakiel.enigmaticlegacy.handlers.SpecialLootIntegration;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(RandomizableContainerBlockEntity.class)
public abstract class MixinRandomizableContainerBlockEntity {
	@Inject(method = "createMenu", at = @At("RETURN"))
	private void enigmaticlegacy$processDeferredLoot(
			int containerId,
			Inventory inventory,
			Player player,
			CallbackInfoReturnable<AbstractContainerMenu> callback
	) {
		SpecialLootIntegration.processDeferred(
				(RandomizableContainer) (Object) this,
				player
		);
	}
}
