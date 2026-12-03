package dev.arakiel.enigmaticlegacy.mixin;

import dev.arakiel.gemini.event.GeminiEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import dev.arakiel.enigmaticlegacy.api.events.SummonedEntityEvent;

import net.minecraft.advancements.critereon.SummonedEntityTrigger;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

@Mixin(SummonedEntityTrigger.class)
public class MixinSummonedEntityTrigger {

	@Inject(method = "trigger", at = @At("HEAD"))
	private void onTrigger(ServerPlayer player, Entity entity, CallbackInfo info) {
		GeminiEvents.post(new SummonedEntityEvent(player, entity));
	}

}
