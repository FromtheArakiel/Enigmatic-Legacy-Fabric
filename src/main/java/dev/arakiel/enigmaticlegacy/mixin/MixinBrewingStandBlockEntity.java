package dev.arakiel.enigmaticlegacy.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import dev.arakiel.enigmaticlegacy.brewing.ModBrewingRecipes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.PotionBrewing;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BrewingStandBlockEntity;

/**
 * Teaches the brewing stand about the brewing recipes of the mod, which the Forge brewing registry
 * of the original handled.
 */

@Mixin(BrewingStandBlockEntity.class)
public abstract class MixinBrewingStandBlockEntity {

	@Inject(
			method = "isBrewable(Lnet/minecraft/world/item/alchemy/PotionBrewing;Lnet/minecraft/core/NonNullList;)Z",
			at = @At("RETURN"),
			cancellable = true)
	private static void enigmaticlegacy$isBrewable(PotionBrewing brewing, NonNullList<ItemStack> items,
			CallbackInfoReturnable<Boolean> cir) {
		if (!cir.getReturnValueZ() && ModBrewingRecipes.hasRecipe(items)) {
			cir.setReturnValue(true);
		}
	}

	@Inject(
			method = "doBrew(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/NonNullList;)V",
			at = @At("HEAD"),
			cancellable = true)
	private static void enigmaticlegacy$doBrew(Level level, BlockPos pos, NonNullList<ItemStack> items,
			CallbackInfo cir) {
		if (ModBrewingRecipes.applyBrew(level.potionBrewing(), items)) {
			cir.cancel();
		}
	}

}
