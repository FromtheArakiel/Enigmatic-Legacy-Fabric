package dev.arakiel.enigmaticlegacy.config;

import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

import com.google.common.collect.Multimap;

import dev.arakiel.enigmaticlegacy.EnigmaticLegacy;
import dev.arakiel.enigmaticlegacy.api.items.IPerhaps;
import dev.arakiel.enigmaticlegacy.config.EnigmaticConfigDefinitions.Client;
import dev.arakiel.enigmaticlegacy.config.EnigmaticConfigDefinitions.Common;
import dev.arakiel.enigmaticlegacy.handlers.SuperpositionHandler;
import dev.arakiel.gemini.config.ConfigHandle;
import dev.arakiel.gemini.config.GeminiConfig;
import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public class EnigmaticConfigHandler {
	private static final Pattern LEGACY_ENTRY_STORAGE = Pattern.compile(
			"(?ms)^entries\\s*=\\s*\\[.*?\\]\\s*(?:\\R|$)");
	private static final Map<Field, Boolean> ITEMS_OPTIONS = new HashMap<>();
	private static final List<ResourceLocation> BOSSES = new ArrayList<>();

	private static ConfigHandle<Common> commonHandle;

	public enum TextOverflowMode {
		OVERFLOW,
		TRUNCATE,
		RESIZE
	}

	public static boolean customDungeonLootEnabled;
	public static boolean bonusWoolRecipesEnabled;
	public static boolean disableAOEShiftSuppression;
	public static boolean retriggerRecipeUnlocks;
	public static boolean crashOnUnnamedPool;

	public static int soulCrystalsMode;
	public static int maxSoulCrystalLoss;
	public static double earthHeartChance;

	public static TextOverflowMode acknowledgmentOverflowMode;
	public static boolean angelBlessingDoubleJump;
	public static boolean disableQuoteSubtitles;

	public static void initialize() {
		removeLegacyEntryStorage(GeminiConfig.root()
				.resolve(EnigmaticLegacy.MODID)
				.resolve("common.toml"));
		commonHandle = GeminiConfig.register(Common.class);
		applyCommon(commonHandle.value());
		commonHandle.addListener(EnigmaticConfigHandler::applyCommon);

		if (FabricLoader.getInstance().getEnvironmentType() != EnvType.CLIENT) {
			return;
		}

		removeLegacyEntryStorage(GeminiConfig.root()
				.resolve(EnigmaticLegacy.MODID)
				.resolve("client.toml"));
		ConfigHandle<Client> client = GeminiConfig.register(Client.class);
		applyClient(client.value());
		client.addListener(EnigmaticConfigHandler::applyClient);
	}

	private static void applyCommon(Common config) {
		customDungeonLootEnabled = config.CustomDungeonLootEnabled;
		bonusWoolRecipesEnabled = config.BonusWoolRecipesEnabled;
		crashOnUnnamedPool = config.CrashOnUnnamedPool;
		disableAOEShiftSuppression = config.DisableAOEShiftSuppression;
		retriggerRecipeUnlocks = config.RetriggerRecipeUnlocks;
		soulCrystalsMode = config.SoulCrystalsMode;
		maxSoulCrystalLoss = config.MaxSoulCrystalLoss;
		earthHeartChance = config.CustomLootEarthHeartChance;

		ITEMS_OPTIONS.clear();
		Multimap<String, Field> accessibilityGeneratorMap =
				SuperpositionHandler.accessibilityGeneratorMap();
		for (String itemName : accessibilityGeneratorMap.keySet()) {
			String optionName = itemName.replaceAll("[^a-zA-Z0-9]", "") + "Enabled";
			boolean enabled = readItemEnabled(optionName);
			for (Field associatedField : accessibilityGeneratorMap.get(itemName)) {
				ITEMS_OPTIONS.put(associatedField, enabled);
			}
		}

		BOSSES.clear();
		config.CompleteBossList.stream()
				.map(ResourceLocation::parse)
				.forEach(BOSSES::add);

		for (var consumer : ConfigHolders.COMMON) {
			consumer.accept(config);
		}
	}

	private static boolean readItemEnabled(String optionName) {
		try {
			return (boolean) commonHandle.get(optionName);
		} catch (IllegalArgumentException exception) {
			throw new IllegalStateException(
					"Configurable item has no matching Gemini field: " + optionName,
					exception);
		}
	}

	private static void applyClient(Client config) {
		acknowledgmentOverflowMode = config.AcknowledgmentOverflowMode;
		angelBlessingDoubleJump = config.AngelBlessingDoubleJump;
		disableQuoteSubtitles = config.DisableQuoteSubtitles;

		for (var consumer : ConfigHolders.CLIENT) {
			consumer.accept(config);
		}
	}

	public static boolean isItemEnabled(Object item) {
		if (item == null) {
			return false;
		}

		for (Map.Entry<Field, Boolean> entry : ITEMS_OPTIONS.entrySet()) {
			try {
				Object optionalItem = entry.getKey().get(null);
				if (item == optionalItem) {
					return entry.getValue();
				}
			} catch (IllegalAccessException exception) {
				throw new IllegalStateException("Cannot read configurable item field", exception);
			}
		}

		return !(item instanceof IPerhaps perhaps) || perhaps.isForMortals();
	}

	public static boolean isBoss(LivingEntity entity) {
		return BOSSES.stream()
				.anyMatch(id -> id.equals(BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType())));
	}

	public static boolean isBossOrPlayer(LivingEntity entity) {
		return entity instanceof Player || isBoss(entity);
	}

	private static void removeLegacyEntryStorage(Path path) {
		if (!Files.exists(path)) {
			return;
		}

		try {
			String content = Files.readString(path);
			String cleaned = LEGACY_ENTRY_STORAGE.matcher(content).replaceFirst("");
			if (!cleaned.equals(content)) {
				Files.writeString(path, cleaned);
				EnigmaticLegacy.LOGGER.info(
						"Removed legacy encoded config storage from " + path.getFileName());
			}
		} catch (IOException exception) {
			throw new IllegalStateException("Failed to upgrade config " + path, exception);
		}
	}
}
