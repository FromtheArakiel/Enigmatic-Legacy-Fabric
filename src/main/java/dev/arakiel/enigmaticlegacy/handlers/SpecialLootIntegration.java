package dev.arakiel.enigmaticlegacy.handlers;

import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;

import dev.arakiel.enigmaticlegacy.config.EnigmaticConfigHandler;
import dev.arakiel.enigmaticlegacy.registries.EnigmaticItems;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootTable;

/**
 * Player-aware post-generation loot behavior originally supplied by a Forge loot modifier.
 */
public final class SpecialLootIntegration {
	private static final Map<Object, ResourceKey<LootTable>> PENDING =
			Collections.synchronizedMap(new WeakHashMap<>());
	private static final Map<Object, ResourceKey<LootTable>> DEFERRED =
			Collections.synchronizedMap(new WeakHashMap<>());

	private SpecialLootIntegration() {
	}

	public static void capture(Object source, ResourceKey<LootTable> tableId) {
		if (tableId != null) {
			PENDING.put(source, tableId);
		}
	}

	public static ResourceKey<LootTable> take(Object source) {
		return PENDING.remove(source);
	}

	public static void defer(Object source, ResourceKey<LootTable> tableId) {
		if (tableId != null) {
			DEFERRED.put(source, tableId);
		}
	}

	public static void processDeferred(RandomizableContainer container, Player player) {
		if (!(player instanceof ServerPlayer serverPlayer)) {
			return;
		}

		ResourceKey<LootTable> tableId = DEFERRED.remove(container);
		if (tableId != null) {
			processVanillaChest(container, serverPlayer, tableId);
		}
	}

	public static void processVanillaChest(
			RandomizableContainer container,
			Player player,
			ResourceKey<LootTable> tableId
	) {
		if (!(player instanceof ServerPlayer serverPlayer)
				|| !"minecraft".equals(tableId.location().getNamespace())
				|| !tableId.location().getPath().startsWith("chests/")) {
			return;
		}

		if (EnigmaticConfigHandler.isItemEnabled(EnigmaticItems.ENIGMATIC_EYE)
				&& !SuperpositionHandler.hasPersistentTag(
						serverPlayer, "LootedArchitectEye")) {
			addItem(container, new ItemStack(EnigmaticItems.ENIGMATIC_EYE), player);
			SuperpositionHandler.setPersistentBoolean(
					serverPlayer, "LootedArchitectEye", true);
		}

		if (SuperpositionHandler.hasPersistentTag(
				serverPlayer, "LootedIchorBottle")) {
			for (int slot = 0; slot < container.getContainerSize(); slot++) {
				if (container.getItem(slot).is(EnigmaticItems.ICHOR_BOTTLE)) {
					container.removeItemNoUpdate(slot);
				}
			}
			container.setChanged();
		} else if (contains(container, EnigmaticItems.ICHOR_BOTTLE)) {
			SuperpositionHandler.setPersistentBoolean(
					serverPlayer, "LootedIchorBottle", true);
		}

		if (EnigmaticConfigHandler.isItemEnabled(EnigmaticItems.ASTRAL_FRUIT)
				&& tableId.location().equals(
						net.minecraft.world.level.storage.loot.BuiltInLootTables.END_CITY_TREASURE.location())
				&& SuperpositionHandler.isTheCursedOne(serverPlayer)
				&& !SuperpositionHandler.hasPersistentTag(
						serverPlayer, "LootedFirstEndCityChest")) {
			addItem(container, new ItemStack(EnigmaticItems.ASTRAL_FRUIT), player);
			SuperpositionHandler.setPersistentBoolean(
					serverPlayer, "LootedFirstEndCityChest", true);
		}
	}

	public static boolean shouldReplaceSuspiciousLoot(
			ResourceKey<LootTable> tableId, RandomSource random
	) {
		if (!EnigmaticConfigHandler.isItemEnabled(EnigmaticItems.EARTH_HEART)) {
			return false;
		}

		String id = tableId.location().toString();
		return switch (id) {
			case "minecraft:archaeology/desert_pyramid",
					"minecraft:archaeology/desert_well",
					"minecraft:archaeology/ocean_ruin_cold",
					"minecraft:archaeology/ocean_ruin_warm",
					"minecraft:archaeology/trail_ruins_common",
					"minecraft:archaeology/trail_ruins_rare" ->
					random.nextDouble() < EnigmaticConfigHandler.earthHeartChance;
			default -> false;
		};
	}

	private static boolean contains(RandomizableContainer container, net.minecraft.world.item.Item item) {
		for (int slot = 0; slot < container.getContainerSize(); slot++) {
			if (container.getItem(slot).is(item)) {
				return true;
			}
		}
		return false;
	}

	private static void addItem(
			RandomizableContainer container, ItemStack stack, Player player
	) {
		for (int slot = 0; slot < container.getContainerSize(); slot++) {
			if (container.getItem(slot).isEmpty()) {
				container.setItem(slot, stack);
				container.setChanged();
				return;
			}
		}
		player.drop(stack, false);
	}
}
