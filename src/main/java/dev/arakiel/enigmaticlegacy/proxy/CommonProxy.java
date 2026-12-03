package dev.arakiel.enigmaticlegacy.proxy;

import java.util.UUID;

import dev.arakiel.enigmaticlegacy.api.network.EnigmaticServer;
import dev.arakiel.enigmaticlegacy.handlers.SuperpositionHandler;
import dev.arakiel.enigmaticlegacy.quotes.Quote;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

public class CommonProxy {
	public void displayPermadeathScreen() {
		// NO-OP
	}

	public void clearTransientData() {
		// Gemini components own player-state cleanup.
	}

	public void handleItemPickup(int pickuper_id, int item_id) {
		// NO-OP
	}

	public void handleSlotUnlocked(String type) {
		// NO-OP
	}

	public void playQuote(Quote quote, int delayTicks) {
		// NO-OP
	}

	public void markPatchouliEntry(String entryId, boolean read) {
		// NO-OP
	}

	public void forcePatchouliScale() {
		// NO-OP
	}

	public void loadComplete() {
		// NO-OP
	}

	public void initAuxiliaryRender() {
		// NO-OP
	}

	public boolean isInVanillaDimension(Player player) {
		ServerPlayer serverPlayer = (ServerPlayer) player;
		return serverPlayer.level().dimension().equals(this.getOverworldKey())
				|| serverPlayer.level().dimension().equals(this.getNetherKey())
				|| serverPlayer.level().dimension().equals(this.getEndKey());
	}

	public boolean isInDimension(Player player, ResourceKey<Level> world) {
		ServerPlayer serverPlayer = (ServerPlayer) player;
		return serverPlayer.level().dimension().equals(world);
	}

	public Level getCentralWorld() {
		return SuperpositionHandler.getOverworld();
	}

	public ResourceKey<Level> getOverworldKey() {
		return Level.OVERWORLD;
	}

	public ResourceKey<Level> getNetherKey() {
		return Level.NETHER;
	}

	public ResourceKey<Level> getEndKey() {
		return Level.END;
	}

	public UseAnim getVisualBlockAction() {
		return UseAnim.BOW;
	}

	public Player getPlayer(UUID playerID) {
		return EnigmaticServer.getPlayer(playerID);
	}

	public Player getClientPlayer() {
		return null;
	}

	public String getClientUsername() {
		return null;
	}

	public void pushRevelationToast(ItemStack renderedStack, int xp, int knowledge) {
		// NO-OP
	}

	public void initEntityRendering() {
		// NO-OP
	}

	public void registerRenderLayers() {
		// NO-OP
	}

	public void spawnBonemealParticles(Level world, BlockPos pos, int data) {
		// NO-OP
	}

	public void updateInfinitumCounters() {
		// NO-OP
	}

	public void displayReviveAnimation(int entityID, int reviveType) {
		// NO-OP
	}

	/** Whether the client has a level fully loaded, i.e. is not on a loading screen. */
	public boolean isClientLevelReady() {
		return false;
	}

	public void registerItemRenderers() {
		// NO-OP
	}

	public void registerModelLayers() {
		// NO-OP
	}

	public void registerKeyBinds() {
		// NO-OP
	}

	public void handleClientTick() {
		// NO-OP
	}

	public void registerTooltipProviders() {
		// NO-OP
	}

	public void initClientSetup() {
		// NO-OP
	}

	public ResourceLocation getEmptySlotIcon(String slot) {
		return null;
	}

}
