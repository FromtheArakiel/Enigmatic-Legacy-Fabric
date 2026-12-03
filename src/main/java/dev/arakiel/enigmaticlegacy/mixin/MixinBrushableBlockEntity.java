package dev.arakiel.enigmaticlegacy.mixin;

import dev.arakiel.enigmaticlegacy.handlers.SpecialLootIntegration;
import dev.arakiel.enigmaticlegacy.registries.EnigmaticItems;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BrushableBlockEntity;
import net.minecraft.world.level.storage.loot.LootTable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BrushableBlockEntity.class)
public class MixinBrushableBlockEntity {
	@Shadow
	private ItemStack item;
	@Shadow
	private ResourceKey<LootTable> lootTable;

	@Inject(method = "unpackLootTable", at = @At("HEAD"))
	private void enigmaticlegacy$captureLootTable(Player player, CallbackInfo info) {
		SpecialLootIntegration.capture(this, this.lootTable);
	}

	@Inject(method = "unpackLootTable", at = @At("TAIL"))
	private void enigmaticlegacy$replaceSuspiciousLoot(Player player, CallbackInfo info) {
		ResourceKey<LootTable> tableId = SpecialLootIntegration.take(this);
		BrushableBlockEntity brushable = (BrushableBlockEntity) (Object) this;

		if (tableId != null && SpecialLootIntegration.shouldReplaceSuspiciousLoot(
				tableId, brushable.getLevel().random)) {
			this.item = new ItemStack(EnigmaticItems.EARTH_HEART);
			brushable.setChanged();
		}
	}
}
