package dev.arakiel.enigmaticlegacy.component;

import java.util.Collection;
import java.util.List;

import dev.arakiel.enigmaticlegacy.api.capabilities.IPlaytimeCounter;
import dev.arakiel.enigmaticlegacy.api.capabilities.PlayerPlaytimeCounter;
import dev.arakiel.enigmaticlegacy.objects.TransientPlayerData;
import dev.arakiel.enigmaticlegacy.registries.ModRegistration;
import dev.arakiel.gemini.component.ComponentFactoryRegistries;
import dev.arakiel.gemini.component.ComponentInitializers;
import dev.arakiel.gemini.component.ComponentKey;
import dev.arakiel.gemini.component.GeminiComponents;
import dev.arakiel.gemini.component.RespawnCopyStrategy;
import dev.arakiel.gemini.component.StaticComponentInitializer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;

/**
 * Gemini component declarations and their player/entity factories.
 */
public final class EnigmaticComponents implements StaticComponentInitializer, ComponentInitializers.Entity {
	private static final ResourceLocation PERSISTENT_ENTITY_DATA_ID = ModRegistration.id("persistent_entity_data");
	private static final ResourceLocation PLAYTIME_COUNTER_ID = ModRegistration.id("playtime_counter");
	private static final ResourceLocation TRANSIENT_PLAYER_DATA_ID = ModRegistration.id("transient_player_data");

	private static ComponentKey<PersistentEntityData> persistentEntityData;
	private static ComponentKey<IPlaytimeCounter> playtimeCounter;
	private static ComponentKey<TransientPlayerData> transientPlayerData;

	public EnigmaticComponents() {

	}

	public static ComponentKey<PersistentEntityData> persistentEntityData() {
		if (persistentEntityData == null) {
			persistentEntityData = GeminiComponents.key(PERSISTENT_ENTITY_DATA_ID, PersistentEntityData.class);
		}
		return persistentEntityData;
	}

	public static ComponentKey<IPlaytimeCounter> playtimeCounter() {
		if (playtimeCounter == null) {
			playtimeCounter = GeminiComponents.key(PLAYTIME_COUNTER_ID, IPlaytimeCounter.class);
		}
		return playtimeCounter;
	}

	public static ComponentKey<TransientPlayerData> transientPlayerData() {
		if (transientPlayerData == null) {
			transientPlayerData = GeminiComponents.key(TRANSIENT_PLAYER_DATA_ID, TransientPlayerData.class);
		}
		return transientPlayerData;
	}

	@Override
	public Collection<ResourceLocation> getSupportedComponentKeys() {
		return List.of(PERSISTENT_ENTITY_DATA_ID, PLAYTIME_COUNTER_ID, TRANSIENT_PLAYER_DATA_ID);
	}

	@Override
	public void finalizeStaticBootstrap() {
		persistentEntityData();
		playtimeCounter();
		transientPlayerData();
	}

	@Override
	public void registerEntityComponentFactories(ComponentFactoryRegistries.Entity registry) {
		registry.registerFor(Entity.class, persistentEntityData(), entity -> new PersistentEntityData());
		registry.registerForPlayers(playtimeCounter(), PlayerPlaytimeCounter::new, RespawnCopyStrategy.ALWAYS_COPY);
		registry.registerForPlayers(transientPlayerData(), TransientPlayerData::new, RespawnCopyStrategy.ALWAYS_COPY);
	}

}
