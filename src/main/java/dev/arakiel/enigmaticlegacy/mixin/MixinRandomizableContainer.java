package dev.arakiel.enigmaticlegacy.mixin;

import dev.arakiel.enigmaticlegacy.handlers.SpecialLootIntegration;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.storage.loot.LootTable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(RandomizableContainer.class)
public interface MixinRandomizableContainer {
	@Inject(method = "unpackLootTable", at = @At("HEAD"))
	private void enigmaticlegacy$captureLootTable(Player player, CallbackInfo info) {
		RandomizableContainer container = (RandomizableContainer) (Object) this;
		SpecialLootIntegration.capture(this, container.getLootTable());
	}

	@Inject(method = "unpackLootTable", at = @At("TAIL"))
	private void enigmaticlegacy$processLootTable(Player player, CallbackInfo info) {
		ResourceKey<LootTable> tableId = SpecialLootIntegration.take(this);
		if (tableId != null) {
			if (player instanceof ServerPlayer) {
				SpecialLootIntegration.processVanillaChest(
						(RandomizableContainer) (Object) this, player, tableId);
			} else {
				SpecialLootIntegration.defer(this, tableId);
			}
		}
	}
}
