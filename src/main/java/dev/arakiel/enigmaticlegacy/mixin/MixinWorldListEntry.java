package dev.arakiel.enigmaticlegacy.mixin;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import dev.arakiel.enigmaticlegacy.EnigmaticLegacy;
import dev.arakiel.enigmaticlegacy.client.ClientWorldHelper;
import dev.arakiel.enigmaticlegacy.handlers.SuperpositionHandler;

import net.minecraft.client.gui.screens.worldselection.WorldSelectionList;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.storage.LevelSummary;

@Mixin(WorldSelectionList.WorldListEntry.class)
public class MixinWorldListEntry {
	@Shadow @Final
	LevelSummary summary;
	private Component cachedInfo;

	@Redirect(method = "render", at = @At(value = "INVOKE", target =
			"Lnet/minecraft/world/level/storage/LevelSummary;getInfo()"
					+ "Lnet/minecraft/network/chat/Component;"))
	private Component getAltInfo(LevelSummary summary) {
		if (this.cachedInfo == null) {
			this.cachedInfo = ClientWorldHelper.getAltInfo(summary);
		}

		return this.cachedInfo;
	}

	@Inject(method = "joinWorld", at = @At("HEAD"), cancellable = true)
	private void onJoinWorld(CallbackInfo info) {
		if (SuperpositionHandler.isWorldFractured(ClientWorldHelper.getSaveFolder(this.summary))) {
			dev.arakiel.enigmaticlegacy.proxy.ClientRuntime.INSTANCE.displayPermadeathScreen();
			info.cancel();
		}
	}

}
