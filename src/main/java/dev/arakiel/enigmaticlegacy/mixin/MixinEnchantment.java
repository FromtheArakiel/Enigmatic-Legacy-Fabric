package dev.arakiel.enigmaticlegacy.mixin;

import dev.arakiel.enigmaticlegacy.items.TheAcknowledgment;
import dev.arakiel.enigmaticlegacy.items.EldritchPan;
import dev.arakiel.enigmaticlegacy.items.InfernalShield;
import dev.arakiel.enigmaticlegacy.api.items.IBindable;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Enchantment.class)
public class MixinEnchantment {
	private static final String BANE_OF_ARTHROPODS =
			"enchantment.minecraft.bane_of_arthropods";
	private static final String UNBREAKING = "enchantment.minecraft.unbreaking";
	private static final String ETERNAL_BINDING =
			"enchantment.enigmaticlegacy.eternal_binding";

	@Inject(method = "canEnchant", at = @At("HEAD"), cancellable = true)
	private void enigmaticlegacy$canAcknowledgmentEnchant(
			ItemStack stack, CallbackInfoReturnable<Boolean> info
	) {
		if (stack.getItem() instanceof TheAcknowledgment acknowledgment) {
			if (acknowledgment.allowsAllEnchantments()) {
				info.setReturnValue(!hasDescriptionKey(
						(Enchantment) (Object) this, UNBREAKING));
			} else {
				info.setReturnValue(hasDescriptionKey(
						(Enchantment) (Object) this, BANE_OF_ARTHROPODS));
			}
		} else if (stack.getItem() instanceof EldritchPan) {
			info.setReturnValue(((Enchantment) (Object) this)
					.canEnchant(new ItemStack(Items.DIAMOND_SWORD)));
		} else if (stack.getItem() instanceof InfernalShield) {
			info.setReturnValue(((Enchantment) (Object) this)
					.canEnchant(new ItemStack(Items.SHIELD)));
		} else if (stack.getItem() instanceof IBindable
				&& hasDescriptionKey((Enchantment) (Object) this, ETERNAL_BINDING)) {
			info.setReturnValue(true);
		}
	}

	private static boolean hasDescriptionKey(Enchantment enchantment, String key) {
		return enchantment.description().getContents() instanceof TranslatableContents contents
				&& key.equals(contents.getKey());
	}
}
