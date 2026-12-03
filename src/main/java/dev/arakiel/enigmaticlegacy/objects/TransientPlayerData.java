package dev.arakiel.enigmaticlegacy.objects;

import dev.arakiel.enigmaticlegacy.component.EnigmaticComponents;
import dev.arakiel.enigmaticlegacy.handlers.SuperpositionHandler;
import dev.arakiel.enigmaticlegacy.items.BlazingCore;
import dev.arakiel.enigmaticlegacy.registries.EnigmaticItems;
import dev.arakiel.gemini.component.ComponentProvider;
import dev.arakiel.gemini.component.ComponentSync;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;

/**
 * Per-player state stored as a synchronized Gemini component.
 */
public class TransientPlayerData implements ComponentSync.AutoSyncedComponent {
	private final Player player;
	private int fireImmunityTimer;
	private int fireImmunityTimerCap;
	public int spellstoneCooldown;
	private int fireImmunityTimerLast;
	private boolean consumedForbiddenFruit;
	private boolean disabledMagnetEffects;
	private boolean unlockedNarrator;
	private boolean elytraBoosting;
	private boolean hasEyeOfNebulaPower;
	public boolean needsSync;

	public static TransientPlayerData get(Player player) {
		return EnigmaticComponents.transientPlayerData().get(player);
	}

	public TransientPlayerData(Player player) {
		this.player = player;
		this.fireImmunityTimerCap = 300 * 100 + this.getFireDiff();
	}

	public void syncToClients(float blockRadius) {
		EnigmaticComponents.transientPlayerData().sync(this.player);
	}

	public void syncToAllClients() {
		EnigmaticComponents.transientPlayerData().sync(this.player);
	}

	public void syncToPlayer() {
		if (this.player instanceof ServerPlayer) {
			EnigmaticComponents.transientPlayerData().sync(this.player);
		}
	}

	public void syncToPlayer(ServerPlayer player) {
		EnigmaticComponents.transientPlayerData().syncWith(player, (ComponentProvider) this.player);
	}

	public void syncToServer() {
		// Player components are server-authoritative.
	}

	public int getFireDiff() {
		return 20 * 100;
	}

	public int getFireImmunityTimerLast() {
		return this.fireImmunityTimerLast;
	}

	public void setFireImmunityTimerLast(int fireImmunityTimerLast) {
		this.fireImmunityTimerLast = fireImmunityTimerLast;
	}

	public int getFireImmunityTimerCap() {
		return this.fireImmunityTimerCap;
	}

	public float getFireImmunityFraction(float partialTick) {
		double coolFiller;

		if (BlazingCore.traitorBar) {
			coolFiller = SuperpositionHandler.parabolicFunction(0,
					this.fireImmunityTimerCap - this.getFireDiff(), this.fireImmunityTimerLast);
		} else {
			coolFiller = SuperpositionHandler.flippedParabolicFunction(0,
					this.fireImmunityTimerCap - this.getFireDiff(), this.fireImmunityTimerLast);
		}

		return (float) coolFiller;
	}

	public int getFireImmunityTimer() {
		return this.fireImmunityTimer;
	}

	public int getSpellstoneCooldown() {
		return this.spellstoneCooldown;
	}

	public void setFireImmunityTimer(int fireImmunityTimer) {
		int newValue = Math.min(Math.max(fireImmunityTimer, 0), this.fireImmunityTimerCap);
		if (newValue != this.fireImmunityTimer) {
			this.needsSync = true;
		}
		this.fireImmunityTimerLast = fireImmunityTimer;
		this.fireImmunityTimer = newValue;
	}

	public void setSpellstoneCooldown(int spellstoneCooldown) {
		int newValue = Math.max(spellstoneCooldown, 0);
		if (this.spellstoneCooldown != newValue) {
			this.needsSync = true;
			this.spellstoneCooldown = newValue;
			for (Item spellstone : EnigmaticItems.SPELLSTONES) {
					if (spellstone == EnigmaticItems.ENIGMATIC_ITEM) {
						continue;
					}
				this.player.getCooldowns().addCooldown(spellstone, this.spellstoneCooldown);
			}
		}
	}

	public Boolean getConsumedForbiddenFruit() {
		return this.consumedForbiddenFruit;
	}

	public void setConsumedForbiddenFruit(Boolean consumedForbiddenFruit) {
		this.consumedForbiddenFruit = Boolean.TRUE.equals(consumedForbiddenFruit);
	}

	public Boolean getDisabledMagnetRingEffects() {
		return this.disabledMagnetEffects;
	}

	public void setDisabledMagnetRingEffects(Boolean disabledMagnetEffects) {
		this.disabledMagnetEffects = Boolean.TRUE.equals(disabledMagnetEffects);
	}

	public boolean isElytraBoosting() {
		return this.elytraBoosting;
	}

	public void setElytraBoosting(boolean elytraBoosting) {
		this.elytraBoosting = elytraBoosting;
	}

	public Boolean getUnlockedNarrator() {
		return this.unlockedNarrator;
	}

	public void setUnlockedNarrator(Boolean unlockedNarrator) {
		this.unlockedNarrator = Boolean.TRUE.equals(unlockedNarrator);
	}

	public boolean hasEyeOfNebulaPower() {
		return this.hasEyeOfNebulaPower;
	}

	public void setEyeOfNebulaPower(boolean hasOrNo) {
		this.hasEyeOfNebulaPower = hasOrNo;
	}

	public Player getPlayer() {
		return this.player;
	}

	@Override
	public void readFromNbt(CompoundTag tag, HolderLookup.Provider registries) {
		this.spellstoneCooldown = tag.getInt("spellstoneCooldown");
		this.fireImmunityTimer = tag.getInt("fireImmunityTimer");
		this.fireImmunityTimerCap = tag.contains("fireImmunityTimerCap")
				? tag.getInt("fireImmunityTimerCap") : 300 * 100 + this.getFireDiff();
		this.fireImmunityTimerLast = tag.getInt("fireImmunityTimerLast");
		this.consumedForbiddenFruit = tag.getBoolean("consumedForbiddenFruit");
		this.disabledMagnetEffects = tag.getBoolean("disabledMagnetEffects");
		this.unlockedNarrator = tag.getBoolean("unlockedNarrator");
		this.elytraBoosting = tag.getBoolean("elytraBoosting");
		this.hasEyeOfNebulaPower = tag.getBoolean("eyeOfNebulaPower");
	}

	@Override
	public void writeToNbt(CompoundTag tag, HolderLookup.Provider registries) {
		tag.putInt("spellstoneCooldown", this.spellstoneCooldown);
		tag.putInt("fireImmunityTimer", this.fireImmunityTimer);
		tag.putInt("fireImmunityTimerCap", this.fireImmunityTimerCap);
		tag.putInt("fireImmunityTimerLast", this.fireImmunityTimerLast);
		tag.putBoolean("consumedForbiddenFruit", this.consumedForbiddenFruit);
		tag.putBoolean("disabledMagnetEffects", this.disabledMagnetEffects);
		tag.putBoolean("unlockedNarrator", this.unlockedNarrator);
		tag.putBoolean("elytraBoosting", this.elytraBoosting);
		tag.putBoolean("eyeOfNebulaPower", this.hasEyeOfNebulaPower);
	}

}
