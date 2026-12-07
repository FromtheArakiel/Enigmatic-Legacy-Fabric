package dev.arakiel.enigmaticlegacy.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import dev.arakiel.enigmaticlegacy.items.EndAnchor;
import dev.arakiel.enigmaticlegacy.items.InfernalShield;
import dev.arakiel.gemini.event.GeminiEvents;
import dev.arakiel.gemini.event.entity.player.PlayerTickEvent;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

@Mixin(Player.class)
public abstract class MixinPlayer extends LivingEntity {

	protected MixinPlayer(EntityType<? extends LivingEntity> type, Level world) {
		super(type, world);
		throw new IllegalStateException("Can't touch this");
	}

	@Inject(method = "disableShield", at = @At("HEAD"), cancellable = true)
	private void onDisableShield(CallbackInfo info) {
		if (this.useItem != null && this.useItem.getItem() instanceof InfernalShield) {
			info.cancel();
		}
	}

	@Inject(method = "tick", at = @At("HEAD"))
	private void onPlayerTickStart(CallbackInfo info) {
		GeminiEvents.post(new PlayerTickEvent((Player) (Object) this, PlayerTickEvent.Phase.PRE));
	}

	@Inject(method = "tick", at = @At("TAIL"))
	private void onPlayerTickEnd(CallbackInfo info) {
		GeminiEvents.post(new PlayerTickEvent((Player) (Object) this, PlayerTickEvent.Phase.POST));
	}

}
