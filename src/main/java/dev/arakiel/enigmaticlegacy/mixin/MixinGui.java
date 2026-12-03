package dev.arakiel.enigmaticlegacy.mixin;

import dev.arakiel.enigmaticlegacy.EnigmaticLegacy;
import dev.arakiel.enigmaticlegacy.handlers.SuperpositionHandler;
import dev.arakiel.enigmaticlegacy.items.ForbiddenFruit;
import dev.arakiel.enigmaticlegacy.items.OceanStone;
import dev.arakiel.enigmaticlegacy.objects.TransientPlayerData;
import dev.arakiel.enigmaticlegacy.registries.EnigmaticItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public class MixinGui {
	private static final ResourceLocation FIRE_BAR = ResourceLocation.fromNamespaceAndPath(
			EnigmaticLegacy.MODID, "textures/gui/firebar.png");
	private static final ResourceLocation GENERIC_ICONS = ResourceLocation.fromNamespaceAndPath(
			EnigmaticLegacy.MODID, "textures/gui/generic_icons.png");

	@Inject(method = "renderExperienceBar", at = @At("HEAD"), cancellable = true)
	private void enigmaticlegacy$renderFireBar(GuiGraphics graphics, int x, CallbackInfo info) {
		Minecraft minecraft = Minecraft.getInstance();
		if (minecraft.player == null) {
			return;
		}

		TransientPlayerData data = TransientPlayerData.get(minecraft.player);
		if (data.getFireImmunityTimer() <= 0
				|| !SuperpositionHandler.hasCurio(minecraft.player, EnigmaticItems.BLAZING_CORE)) {
			return;
		}

		info.cancel();
		int width = minecraft.getWindow().getGuiScaledWidth();
		int height = minecraft.getWindow().getGuiScaledHeight();
		int left = width / 2 - 91;
		int top = height - 32 + 3;
		int filled = (int) (data.getFireImmunityFraction(1.0F) * 183.0F);

		graphics.blit(FIRE_BAR, left, top, 0, 0, 182, 5, 256, 256);
		if (filled > 0) {
			graphics.blit(FIRE_BAR, left, top, 0, 5, filled, 5, 256, 256);
		}

		Component title = Component.translatable("gui.enigmaticlegacy.blazing_core_bar_title");
		int titleX = (width - minecraft.font.width(title)) / 2;
		int titleY = height - 35;
		graphics.drawString(minecraft.font, title, titleX + 1, titleY, 5832704);
		graphics.drawString(minecraft.font, title, titleX - 1, titleY, 5832704);
		graphics.drawString(minecraft.font, title, titleX, titleY + 1, 5832704);
		graphics.drawString(minecraft.font, title, titleX, titleY - 1, 5832704);
		graphics.drawString(minecraft.font, title, titleX, titleY, 16770638);
	}

	@Inject(method = "renderFood", at = @At("HEAD"), cancellable = true)
	private void enigmaticlegacy$renderForbiddenFruitBar(
			GuiGraphics graphics, Player player, int foodX, int foodY, CallbackInfo info
	) {
		if (!EnigmaticItems.FORBIDDEN_FRUIT.haveConsumedFruit(player)) {
			return;
		}

		if (!ForbiddenFruit.renderHungerBar) {
			info.cancel();
			return;
		}

		if (player.isCreative() || player.isSpectator()
				|| !ForbiddenFruit.replaceHungerBar) {
			return;
		}

		info.cancel();
		Minecraft minecraft = Minecraft.getInstance();
		int left = minecraft.getWindow().getGuiScaledWidth() / 2 + 91;
		int top = minecraft.getWindow().getGuiScaledHeight() - 39;

		for (int index = 0; index < 10; index++) {
			graphics.blit(GENERIC_ICONS, left - index * 8 - 9, top,
					0, 0, 9, 9, 256, 256);
		}
	}

	@Redirect(
			method = "renderPlayerHealth",
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/client/gui/GuiGraphics;"
							+ "blitSprite(Lnet/minecraft/resources/ResourceLocation;IIII)V"
			)
	)
	private void enigmaticlegacy$suppressAirBubbles(
			GuiGraphics graphics,
			ResourceLocation sprite,
			int x,
			int y,
			int width,
			int height
	) {
		Minecraft minecraft = Minecraft.getInstance();
		if (minecraft.player != null
				&& OceanStone.preventOxygenBarRender
				&& (SuperpositionHandler.hasCurio(minecraft.player, EnigmaticItems.OCEAN_STONE)
						|| SuperpositionHandler.hasCurio(minecraft.player, EnigmaticItems.VOID_PEARL)
						|| SuperpositionHandler.hasCurio(minecraft.player, EnigmaticItems.THE_CUBE))
				&& (sprite.getPath().contains("air"))) {
			return;
		}

		graphics.blitSprite(sprite, x, y, width, height);
	}
}
