package dev.arakiel.enigmaticlegacy.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import dev.arakiel.enigmaticlegacy.items.EndAnchor;
import dev.arakiel.enigmaticlegacy.objects.AnchorSearchResult;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.portal.DimensionTransition;
import net.minecraft.world.phys.Vec3;

@Mixin(ServerPlayer.class)
public class MixinServerPlayer {

	@Inject(method = "findRespawnPositionAndUseSpawnBlock", at = @At("HEAD"), cancellable = true)
	private void onFindRespawnPositionAndUseSpawnBlock(boolean keep, DimensionTransition.PostDimensionTransition postTransition,
			CallbackInfoReturnable<DimensionTransition> info) {
		ServerPlayer player = (ServerPlayer) (Object) this;
		ServerLevel level = (ServerLevel) player.level();
		BlockPos pos = player.getRespawnPosition();
		float angle = player.getRespawnAngle();
		boolean forced = player.isRespawnForced();

		AnchorSearchResult result = EndAnchor.findAndUseEndAnchor(level, pos, angle, forced, keep);

		if (result.found() && result.location().isPresent()) {
			Vec3 location = result.location().get();
			info.setReturnValue(new DimensionTransition(level, location, Vec3.ZERO, angle, 0.0F, postTransition));
		}
	}

}
