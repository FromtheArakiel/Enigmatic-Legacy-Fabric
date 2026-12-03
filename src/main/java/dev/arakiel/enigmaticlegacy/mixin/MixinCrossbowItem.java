package dev.arakiel.enigmaticlegacy.mixin;

import dev.arakiel.enigmaticlegacy.helpers.EnigmaticEnchantmentHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import dev.arakiel.enigmaticlegacy.registries.EnigmaticEnchantments;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.AbstractArrow.Pickup;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;

@Mixin(CrossbowItem.class)
public class MixinCrossbowItem {

	@Inject(method = "shootProjectile", at = @At("HEAD"))
	private void onShootProjectile(LivingEntity shooter, Projectile projectile, int speed,
			float accuracy, float power, float spread, LivingEntity target, CallbackInfo info) {
		if (!(projectile instanceof AbstractArrow arrow)) {
			return;
		}

		ItemStack crossbowStack = shooter.getMainHandItem().getItem() instanceof CrossbowItem
				? shooter.getMainHandItem() : shooter.getOffhandItem();
		int sharpshooter = EnigmaticEnchantmentHelper.getLevel(crossbowStack, EnigmaticEnchantments.SHARPSHOOTER);
		arrow.setBaseDamage(arrow.getBaseDamage() + (0.8 * sharpshooter));

		if (EnigmaticEnchantmentHelper.getLevel(crossbowStack, EnigmaticEnchantments.CEASELESS) > 0) {
			arrow.pickup = Pickup.CREATIVE_ONLY;
		}
	}

}
