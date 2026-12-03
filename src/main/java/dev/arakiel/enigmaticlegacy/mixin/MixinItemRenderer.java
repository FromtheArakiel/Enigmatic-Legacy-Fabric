package dev.arakiel.enigmaticlegacy.mixin;

import dev.arakiel.enigmaticlegacy.client.ClientHeldItemModels;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(ItemRenderer.class)
public class MixinItemRenderer {
	@ModifyVariable(method = "render", at = @At("HEAD"), argsOnly = true)
	private BakedModel enigmaticlegacy$selectHeldModel(
			BakedModel model,
			ItemStack stack,
			net.minecraft.world.item.ItemDisplayContext context
	) {
		return ClientHeldItemModels.select(model, stack, context);
	}
}
