package dev.arakiel.enigmaticlegacy.mixin;

import dev.arakiel.enigmaticlegacy.handlers.SuperpositionHandler;
import dev.arakiel.enigmaticlegacy.items.EnigmaticAmulet;
import dev.arakiel.enigmaticlegacy.items.OceanStone;
import dev.arakiel.enigmaticlegacy.registries.EnigmaticItems;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * Restores Forge's SWIM_SPEED semantics using the same additive-base and total multipliers.
 */
@Mixin(LivingEntity.class)
public class MixinLivingEntitySwimSpeed {
	@ModifyVariable(method = "travel", at = @At("HEAD"), argsOnly = true)
	private Vec3 enigmaticlegacy$applySwimSpeed(Vec3 travelVector) {
		LivingEntity entity = (LivingEntity) (Object) this;
		if (!(entity instanceof Player player) || !entity.isInWater()) {
			return travelVector;
		}

		double baseMultiplier = 1.0D;
		double totalMultiplier = 1.0D;

		if (SuperpositionHandler.hasCurio(player, EnigmaticItems.OCEAN_STONE)) {
			baseMultiplier += OceanStone.swimminSpeedBoost.asMultiplier(false);
		}
		if (EnigmaticItems.ENIGMATIC_AMULET.hasColor(player, EnigmaticAmulet.AmuletColor.BLUE)) {
			totalMultiplier += 0.25D;
		}
		if (SuperpositionHandler.hasCurio(player, EnigmaticItems.THE_CUBE)) {
			totalMultiplier += 1.0D;
		}

		double multiplier = baseMultiplier * totalMultiplier;
		if (multiplier == 1.0D) {
			return travelVector;
		}
		return new Vec3(
				travelVector.x * multiplier,
				travelVector.y,
				travelVector.z * multiplier
		);
	}
}
