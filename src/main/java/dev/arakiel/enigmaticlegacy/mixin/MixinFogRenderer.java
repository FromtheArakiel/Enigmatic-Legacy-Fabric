package dev.arakiel.enigmaticlegacy.mixin;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.arakiel.enigmaticlegacy.effects.MoltenHeartEffect;
import dev.arakiel.enigmaticlegacy.handlers.SuperpositionHandler;
import dev.arakiel.enigmaticlegacy.items.BlazingCore;
import dev.arakiel.enigmaticlegacy.registries.EnigmaticEffects;
import dev.arakiel.enigmaticlegacy.registries.EnigmaticItems;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.world.level.material.FogType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FogRenderer.class)
public class MixinFogRenderer {
	@Inject(method = "setupFog", at = @At("TAIL"))
	private static void enigmaticlegacy$adjustLavaFog(
			Camera camera,
			FogRenderer.FogMode mode,
			float viewDistance,
			boolean thickFog,
			float partialTick,
			CallbackInfo info
	) {
		Minecraft minecraft = Minecraft.getInstance();
		if (camera.getFluidInCamera() != FogType.LAVA || minecraft.player == null) {
			return;
		}

		if (minecraft.player.hasEffect(EnigmaticEffects.MOLTEN_HEART)) {
			RenderSystem.setShaderFogStart(0.0F);
			RenderSystem.setShaderFogEnd((float) MoltenHeartEffect.lavafogDensity);
		} else if (SuperpositionHandler.hasCurio(
				minecraft.player, EnigmaticItems.BLAZING_CORE)) {
			RenderSystem.setShaderFogStart(0.0F);
			RenderSystem.setShaderFogEnd((float) BlazingCore.lavafogDensity);
		}
	}
}
