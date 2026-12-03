package dev.arakiel.enigmaticlegacy.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import dev.arakiel.enigmaticlegacy.EnigmaticLegacy;
import dev.arakiel.enigmaticlegacy.gui.AcknowlegmentNameRenderer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import vazkii.patchouli.client.book.gui.BookTextRenderer;
import vazkii.patchouli.client.book.gui.GuiBook;
import vazkii.patchouli.client.book.gui.GuiBookLanding;

@Pseudo
@Mixin(targets = "vazkii.patchouli.client.book.gui.GuiBookLanding")
public abstract class MixinGuiBookLanding {
	@Shadow(remap = false)
	BookTextRenderer text;

	AcknowlegmentNameRenderer renderer;

	@Inject(method = "init", at = @At("RETURN"), cancellable = false, require = 1, remap = true)
	private void onInit(CallbackInfo info) {
		if (EnigmaticLegacy.MODID.equals(((GuiBook) (Object) this).book.id.getNamespace())) {
			this.renderer = new AcknowlegmentNameRenderer((GuiBook) (Object) this, () -> Minecraft.getInstance().font);
		}
	}

	@Inject(method = "drawHeader", at = @At("HEAD"), cancellable = true, require = 1, remap = false)
	private void onDrawHeader(GuiGraphics graphics, CallbackInfo info) {
		if (EnigmaticLegacy.MODID.equals(((GuiBook) (Object) this).book.id.getNamespace())) {
			info.cancel();
			this.renderer.drawHeader(graphics);
		}
	}

}
