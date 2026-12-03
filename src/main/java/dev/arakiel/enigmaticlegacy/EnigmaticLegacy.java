package dev.arakiel.enigmaticlegacy;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import dev.arakiel.enigmaticlegacy.api.capabilities.PlayerPlaytimeCounter;
import dev.arakiel.gemini.event.GeminiEvents;
import dev.arakiel.gemini.config.GeminiConfig;
import dev.arakiel.enigmaticlegacy.api.materials.EnigmaticArmorMaterials;
import dev.arakiel.enigmaticlegacy.api.materials.EnigmaticMaterials;
import dev.arakiel.enigmaticlegacy.api.network.EnigmaticNetwork;
import dev.arakiel.enigmaticlegacy.api.network.EnigmaticServer;
import dev.arakiel.curiosfabric.api.event.CuriosEventBus;
import dev.arakiel.enigmaticlegacy.config.EtheriumConfigHandler;
import dev.arakiel.enigmaticlegacy.config.EnigmaticConfigHandler;
import dev.arakiel.enigmaticlegacy.crafting.HiddenRecipe;
import dev.arakiel.enigmaticlegacy.etherium.core.EtheriumEventHandler;
import dev.arakiel.enigmaticlegacy.handlers.CreativeTabContents;
import dev.arakiel.enigmaticlegacy.handlers.EnigmaticEventHandler;
import dev.arakiel.enigmaticlegacy.handlers.EnigmaticPackets;
import dev.arakiel.enigmaticlegacy.handlers.LootTableIntegration;
import dev.arakiel.enigmaticlegacy.handlers.SoulArchive;
import dev.arakiel.enigmaticlegacy.helpers.PotionHelper;
import dev.arakiel.enigmaticlegacy.items.GolemHeart;
import dev.arakiel.enigmaticlegacy.objects.LoggerWrapper;
import dev.arakiel.enigmaticlegacy.objects.RegisteredMeleeAttack;
import dev.arakiel.enigmaticlegacy.proxy.CommonProxy;
import dev.arakiel.enigmaticlegacy.registries.EnigmaticBlocks;
import dev.arakiel.enigmaticlegacy.registries.EnigmaticDamageTypes;
import dev.arakiel.enigmaticlegacy.registries.EnigmaticEffects;
import dev.arakiel.enigmaticlegacy.registries.EnigmaticEnchantments;
import dev.arakiel.enigmaticlegacy.registries.EnigmaticEntities;
import dev.arakiel.enigmaticlegacy.registries.EnigmaticItems;
import dev.arakiel.enigmaticlegacy.registries.EnigmaticLootFunctions;
import dev.arakiel.enigmaticlegacy.registries.EnigmaticMenus;
import dev.arakiel.enigmaticlegacy.registries.EnigmaticPotions;
import dev.arakiel.enigmaticlegacy.registries.EnigmaticRecipes;
import dev.arakiel.enigmaticlegacy.registries.EnigmaticSounds;
import dev.arakiel.enigmaticlegacy.registries.EnigmaticTabs;
import dev.arakiel.enigmaticlegacy.registries.EnigmaticTiles;
import dev.arakiel.enigmaticlegacy.triggers.BeheadingTrigger;
import dev.arakiel.enigmaticlegacy.triggers.CursedInventoryChangedTrigger;
import dev.arakiel.enigmaticlegacy.triggers.CursedRingEquippedTrigger;
import dev.arakiel.enigmaticlegacy.triggers.ForbiddenFruitTrigger;
import dev.arakiel.enigmaticlegacy.triggers.RevelationGainTrigger;
import dev.arakiel.enigmaticlegacy.triggers.RevelationTomeBurntTrigger;
import dev.arakiel.enigmaticlegacy.triggers.UseUnholyGrailTrigger;
import dev.arakiel.gemini.registration.GeminiRegistration;
import dev.arakiel.curiosfabric.common.util.EquipCurioTrigger;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import dev.arakiel.enigmaticlegacy.api.events.TickEvent;
import dev.arakiel.gemini.integration.GeminiIntegrations;
import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.stats.StatFormatter;
import net.minecraft.stats.Stats;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Blocks;

public class EnigmaticLegacy implements ModInitializer {
	public static final String MODID = "enigmaticlegacy";
	public static final String VERSION = "1.0.0";
	public static final String RELEASE_TYPE = "Release";
	public static final String NAME = "Enigmatic Legacy";

	public static final int HOW_COOL_I_AM = Integer.MAX_VALUE;
	public static final LoggerWrapper LOGGER = new LoggerWrapper("Enigmatic Legacy");
	public static final UUID SOUL_OF_THE_ARCHITECT = UUID.fromString("bfa45411-874a-4ee0-b3bd-00c716059d95");
	/** Swapped to {@code ClientProxy} by the client entrypoint; stays common on the server. */
	public static volatile CommonProxy PROXY = new CommonProxy();

	public static EnigmaticLegacy enigmaticLegacy;

	public static EnigmaticEventHandler enigmaticHandler;
	public static List<ResourceKey<DamageType>> damageTypesFire = new ArrayList<>();

	public static EtheriumConfigHandler etheriumConfig;

	@Override
	public void onInitialize() {
		LOGGER.info("Constructing mod instance...");
		GeminiEvents.init();
		GeminiConfig.init();

		enigmaticLegacy = this;

		EnigmaticConfigHandler.initialize();
		etheriumConfig = new EtheriumConfigHandler();

		EnigmaticMaterials.setEtheriumConfig(etheriumConfig);
		EnigmaticArmorMaterials.setEtheriumConfig(etheriumConfig);

		enigmaticHandler = new EnigmaticEventHandler();

		GeminiRegistration.register(EnigmaticEntities.class, MODID);
		GeminiRegistration.register(EnigmaticBlocks.class, MODID);
		GeminiRegistration.register(EnigmaticTiles.class, MODID);
		GeminiRegistration.register(EnigmaticSounds.class, MODID);
		EnigmaticSounds.init();
		GeminiRegistration.register(EnigmaticItems.class, MODID);
		this.loadClass(EnigmaticMenus.class);
		this.loadClass(EnigmaticEffects.class);
		this.loadClass(EnigmaticRecipes.class);
		this.loadClass(EnigmaticEntities.class);
		this.loadClass(EnigmaticEnchantments.class);
		this.loadClass(EnigmaticTabs.class);

		LOGGER.info("Registering packets...");
		EnigmaticPackets.register();
		EnigmaticNetwork.init();
		EnigmaticLootFunctions.init();
		EnigmaticRecipes.init();
		dev.arakiel.enigmaticlegacy.objects.EnabledCondition.register();

		GeminiEvents.register(enigmaticHandler);
		CuriosEventBus.register(dev.arakiel.curiosfabric.api.event.DropRulesEvent.class, enigmaticHandler::onCurioDrops);
		GeminiEvents.register(new EtheriumEventHandler(etheriumConfig, EnigmaticItems.ETHERIUM_ORE));
		dev.arakiel.enigmaticlegacy.handlers.ElytraIntegration.register();

		ServerLifecycleEvents.SERVER_STARTING.register(this::onServerStart);
		ServerLifecycleEvents.SERVER_STARTED.register(this::onServerStarted);
		ServerLifecycleEvents.SERVER_STOPPED.register(server -> EnigmaticServer.set(null));
		ServerTickEvents.START_SERVER_TICK.register(server -> GeminiEvents.post(new TickEvent.ServerTickEvent(TickEvent.Phase.START)));
		ServerTickEvents.END_SERVER_TICK.register(server -> GeminiEvents.post(new TickEvent.ServerTickEvent(TickEvent.Phase.END)));

		this.setup();

		LootTableIntegration.register();

		LOGGER.info("Mod instance constructed successfully.");
	}

	private void loadClass(Class<?> theClass) {
		try {
			Class.forName(theClass.getName());
		} catch (ClassNotFoundException ex) {
			throw new IllegalStateException("This can't be hapenning.", ex);
		}
	}

	private void setup() {
		LOGGER.info("Initializing common setup phase...");

		this.loadClass(EnigmaticLootFunctions.class);
		this.loadClass(EnigmaticDamageTypes.class);
		this.loadClass(EnigmaticPotions.class);

		GolemHeart.buildArmorExclusions();

		damageTypesFire.add(DamageTypes.LAVA);
		damageTypesFire.add(DamageTypes.IN_FIRE);
		damageTypesFire.add(DamageTypes.ON_FIRE);

		LOGGER.info("Registering triggers...");
		registerTrigger(MODID, "unholy_grail_drink", UseUnholyGrailTrigger.INSTANCE);
		registerTrigger(MODID, "forbidden_axe_beheading", BeheadingTrigger.INSTANCE);
		registerTrigger(MODID, "embrace_revelation", RevelationGainTrigger.INSTANCE);
		registerTrigger(MODID, "equip_cursed_ring", CursedRingEquippedTrigger.INSTANCE);
		registerTrigger(MODID, "revelation_tome_burnt", RevelationTomeBurntTrigger.INSTANCE);
		registerTrigger(MODID, "consume_forbidden_fruit", ForbiddenFruitTrigger.INSTANCE);
		registerTrigger(MODID, "cursed_inventory_changed", CursedInventoryChangedTrigger.INSTANCE);
		registerTrigger("curios", "equip_curio", EquipCurioTrigger.INSTANCE);

		LOGGER.info("Registering stats...");
		Registry.register(BuiltInRegistries.CUSTOM_STAT, PlayerPlaytimeCounter.TIME_WITH_CURSES_STAT,
				PlayerPlaytimeCounter.TIME_WITH_CURSES_STAT);
		Stats.CUSTOM.get(PlayerPlaytimeCounter.TIME_WITH_CURSES_STAT, StatFormatter.TIME);

		Registry.register(BuiltInRegistries.CUSTOM_STAT, PlayerPlaytimeCounter.TIME_WITHOUT_CURSES_STAT,
				PlayerPlaytimeCounter.TIME_WITHOUT_CURSES_STAT);
		Stats.CUSTOM.get(PlayerPlaytimeCounter.TIME_WITHOUT_CURSES_STAT, StatFormatter.TIME);

		this.onLoadComplete();

		CreativeTabContents.register();

		LOGGER.info("Common setup phase finished successfully.");
	}

	private static <T extends CriterionTrigger<?>> T registerTrigger(
			String namespace,
			String path,
			T trigger
	) {
		return Registry.register(
				BuiltInRegistries.TRIGGER_TYPES,
				ResourceLocation.fromNamespaceAndPath(namespace, path),
				trigger
		);
	}

	private void onLoadComplete() {
		LOGGER.info("Initializing load completion phase...");

		EnigmaticItems.SPELLSTONES.add(EnigmaticItems.ANGEL_BLESSING);
		EnigmaticItems.SPELLSTONES.add(EnigmaticItems.GOLEM_HEART);
		EnigmaticItems.SPELLSTONES.add(EnigmaticItems.OCEAN_STONE);
		EnigmaticItems.SPELLSTONES.add(EnigmaticItems.BLAZING_CORE);
		EnigmaticItems.SPELLSTONES.add(EnigmaticItems.EYE_OF_NEBULA);
		EnigmaticItems.SPELLSTONES.add(EnigmaticItems.VOID_PEARL);
		EnigmaticItems.SPELLSTONES.add(EnigmaticItems.THE_CUBE);
		EnigmaticItems.SPELLSTONES.add(EnigmaticItems.ENIGMATIC_ITEM);

		LOGGER.info("Registering brewing recipes...");

		if (EnigmaticConfigHandler.isItemEnabled(EnigmaticItems.RECALL_POTION)) {
			PotionHelper.registerSpecialRecipe(
					Ingredient.of(PotionHelper.createVanillaPotion(Items.POTION, Potions.AWKWARD)),
					Ingredient.of(Items.ENDER_EYE), new ItemStack(EnigmaticItems.RECALL_POTION), "recall_potion");
		}

		if (EnigmaticConfigHandler.isItemEnabled(EnigmaticItems.TWISTED_POTION)) {
			PotionHelper.registerSpecialRecipe(Ingredient.of(EnigmaticItems.RECALL_POTION),
					Ingredient.of(EnigmaticItems.TWISTED_HEART), new ItemStack(EnigmaticItems.TWISTED_POTION),
					"twisted_potion");
		}

		if (EnigmaticConfigHandler.isItemEnabled(EnigmaticItems.COMMON_POTION)) {
			PotionHelper.registerCommonPotions();
		}

		if (EnigmaticConfigHandler.isItemEnabled(EnigmaticItems.ULTIMATE_POTION)) {
			PotionHelper.registerBasicUltimatePotions();
			PotionHelper.registerSplashUltimatePotions();
			PotionHelper.registerLingeringUltimatePotions();
		}

		if (EnigmaticConfigHandler.isItemEnabled(EnigmaticItems.THE_CUBE)) {
			HiddenRecipe.addRecipe(new ItemStack(EnigmaticItems.THE_CUBE),
					new ItemStack(EnigmaticItems.GOLEM_HEART), new ItemStack(EnigmaticItems.COSMIC_HEART), new ItemStack(EnigmaticItems.BLAZING_CORE),
					new ItemStack(EnigmaticItems.ANGEL_BLESSING), new ItemStack(Blocks.OBSIDIAN), new ItemStack(EnigmaticItems.EYE_OF_NEBULA),
					new ItemStack(EnigmaticItems.OCEAN_STONE), new ItemStack(EnigmaticItems.COSMIC_HEART), new ItemStack(EnigmaticItems.VOID_PEARL));
		}

		if (EnigmaticConfigHandler.isItemEnabled(EnigmaticItems.ASCENSION_AMULET)) {
			HiddenRecipe.addRecipe(new ItemStack(EnigmaticItems.ASCENSION_AMULET),
					new ItemStack(Items.AMETHYST_SHARD), new ItemStack(EnigmaticItems.ASTRAL_DUST), new ItemStack(Items.AMETHYST_SHARD),
					new ItemStack(EnigmaticItems.ETHERIUM_INGOT), new ItemStack(EnigmaticItems.ENIGMATIC_AMULET), new ItemStack(EnigmaticItems.ETHERIUM_INGOT),
					new ItemStack(Items.DRAGON_BREATH), new ItemStack(EnigmaticItems.COSMIC_HEART), new ItemStack(Items.DRAGON_BREATH));
		}

		if (EnigmaticConfigHandler.isItemEnabled(EnigmaticItems.ELDRITCH_AMULET)) {
			HiddenRecipe.addRecipe(new ItemStack(EnigmaticItems.ELDRITCH_AMULET),
					new ItemStack(EnigmaticItems.EVIL_ESSENCE), new ItemStack(EnigmaticItems.ABYSSAL_HEART), new ItemStack(EnigmaticItems.EVIL_ESSENCE),
					new ItemStack(Items.NETHERITE_INGOT), new ItemStack(EnigmaticItems.ASCENSION_AMULET), new ItemStack(Items.NETHERITE_INGOT),
					new ItemStack(EnigmaticItems.TWISTED_HEART), new ItemStack(Items.NETHER_STAR), new ItemStack(EnigmaticItems.TWISTED_HEART));
		}

		if (EnigmaticConfigHandler.isItemEnabled(EnigmaticItems.COSMIC_SCROLL)) {
			HiddenRecipe.addRecipe(new ItemStack(EnigmaticItems.COSMIC_SCROLL),
					new ItemStack(EnigmaticItems.ASTRAL_DUST), new ItemStack(Items.ENCHANTED_GOLDEN_APPLE), new ItemStack(EnigmaticItems.ASTRAL_DUST),
					new ItemStack(EnigmaticItems.ETHERIUM_INGOT), new ItemStack(EnigmaticItems.DARKEST_SCROLL), new ItemStack(EnigmaticItems.ETHERIUM_INGOT),
					new ItemStack(EnigmaticItems.ASTRAL_DUST), new ItemStack(EnigmaticItems.COSMIC_HEART), new ItemStack(EnigmaticItems.ASTRAL_DUST));
		}

		PROXY.loadComplete();

		LOGGER.info("Load completion phase finished successfully");
	}

	private void onServerStart(MinecraftServer server) {
		EnigmaticServer.set(server);
		this.performCleanup();
		SoulArchive.initialize(server);
	}

	private void onServerStarted(MinecraftServer server) {
		// NO-OP
	}

	/**
	 * Alright boys, it's cleanup time!
	 */

	public void performCleanup() {
		PROXY.clearTransientData();
		EnigmaticEventHandler.AGERED_GUARDIANS.clear();
		EnigmaticEventHandler.POSTMORTAL_POSESSIONS.clear();
		EnigmaticEventHandler.KNOCKBACK_THAT_BASTARD.clear();
		EnigmaticEventHandler.DEFERRED_TOASTS.clear();
		EnigmaticEventHandler.DESOLATION_BOXES.clear();
		EnigmaticEventHandler.LAST_SOUL_COMPASS_UPDATE.clear();
		EnigmaticEventHandler.LAST_HEALTH.clear();
		EnigmaticEventHandler.SCHEDULED_DATA_SYNC.clear();
		EnigmaticItems.SOUL_CRYSTAL.attributeDispatcher.clear();
		EnigmaticItems.ENIGMATIC_ITEM.flightMap.clear();
		EnigmaticItems.HEAVEN_SCROLL.flyMap.clear();
		EnigmaticItems.THE_CUBE.clearLocationCache();
		RegisteredMeleeAttack.clearRegistry();
	}

	public boolean isCSGPresent() {
		return GeminiIntegrations.hasActiveIntegration("customstartinggear");
	}

	public boolean isLockboxPresent() {
		return GeminiIntegrations.hasActiveIntegration("enigmaticlockbox");
	}

	public static final Rarity LEGENDARY = Rarity.EPIC;

}
