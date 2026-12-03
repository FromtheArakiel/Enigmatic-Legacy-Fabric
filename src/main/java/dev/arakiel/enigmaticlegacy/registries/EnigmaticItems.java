package dev.arakiel.enigmaticlegacy.registries;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

import dev.arakiel.enigmaticlegacy.api.generic.ConfigurableItem;
import dev.arakiel.enigmaticlegacy.api.items.IAdvancedPotionItem.PotionType;
import dev.arakiel.enigmaticlegacy.items.*;
import dev.arakiel.enigmaticlegacy.items.generic.GenericBlockItem;
import dev.arakiel.enigmaticlegacy.etherium.items.*;
import dev.arakiel.gemini.registration.container.ItemRegistryContainer;

import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;

public class EnigmaticItems implements ItemRegistryContainer {
	public static final List<Item> SPELLSTONES = new ArrayList<>();

	private static <T extends Item> T register(String name, Supplier<T> supplier) {
		return supplier.get();
	}

	@ConfigurableItem
	public static final EnigmaticItem ENIGMATIC_ITEM = register("enigmatic_item", EnigmaticItem::new);

	@ConfigurableItem("Scroll of Ageless Wisdom")
	public static final XPScroll XP_SCROLL = register("xp_scroll", XPScroll::new);

	@ConfigurableItem("Enigmatic Amulet")
	public static final EnigmaticAmulet ENIGMATIC_AMULET = register("enigmatic_amulet", EnigmaticAmulet::new);

	@ConfigurableItem("Magnet Ring")
	public static final MagnetRing MAGNET_RING = register("magnet_ring", MagnetRing::new);

	@ConfigurableItem("Extradimensional Eye")
	public static final ExtradimensionalEye EXTRADIMENSIONAL_EYE = register("extradimensional_eye", ExtradimensionalEye::new);

	@ConfigurableItem
	public static final RelicOfTesting RELIC_OF_TESTING = register("relic_of_testing", RelicOfTesting::new);

	@ConfigurableItem("Potion of Recall")
	public static final RecallPotion RECALL_POTION = register("recall_potion", RecallPotion::new);

	@ConfigurableItem("Axe of Executioner")
	public static final ForbiddenAxe FORBIDDEN_AXE = register("forbidden_axe", ForbiddenAxe::new);

	@ConfigurableItem("Scroll of Postmortal Recall")
	public static final EscapeScroll ESCAPE_SCROLL = register("escape_scroll", EscapeScroll::new);

	@ConfigurableItem("Gift of the Heaven")
	public static final HeavenScroll HEAVEN_SCROLL = register("heaven_scroll", HeavenScroll::new);

	@ConfigurableItem("Ring of Dislocation")
	public static final SuperMagnetRing SUPER_MAGNET_RING = register("super_magnet_ring", SuperMagnetRing::new);

	@ConfigurableItem("Heart of the Golem")
	public static final GolemHeart GOLEM_HEART = register("golem_heart", GolemHeart::new);

	@ConfigurableItem("Megasponge")
	public static final MegaSponge MEGA_SPONGE = register("mega_sponge", MegaSponge::new);

	@ConfigurableItem("Unholy Grail")
	public static final UnholyGrail UNHOLY_GRAIL = register("unholy_grail", UnholyGrail::new);

	@ConfigurableItem("Eye of Nebula")
	public static final EyeOfNebula EYE_OF_NEBULA = register("eye_of_nebula", EyeOfNebula::new);

	@ConfigurableItem("Blazing Core")
	public static final BlazingCore BLAZING_CORE = register("blazing_core", BlazingCore::new);

	@ConfigurableItem("Pearl of the Void")
	public static final VoidPearl VOID_PEARL = register("void_pearl", VoidPearl::new);

	@ConfigurableItem("Will of the Ocean")
	public static final OceanStone OCEAN_STONE = register("ocean_stone", OceanStone::new);

	@ConfigurableItem("Angel's Blessing")
	public static final AngelBlessing ANGEL_BLESSING = register("angel_blessing", AngelBlessing::new);

	@ConfigurableItem("Emblem of Monster Slayer")
	public static final MonsterCharm MONSTER_CHARM = register("monster_charm", MonsterCharm::new);

	@ConfigurableItem("Charm of Treasure Hunter")
	public static final MiningCharm MINING_CHARM = register("mining_charm", MiningCharm::new);

	@ConfigurableItem("Ring of Ender")
	public static final EnderRing ENDER_RING = register("ender_ring", EnderRing::new);

	@ConfigurableItem("Mending Mixture")
	public static final MendingMixture MENDING_MIXTURE = register("mending_mixture", MendingMixture::new);

	@ConfigurableItem
	public static final LootGenerator LOOT_GENERATOR = register("loot_generator", LootGenerator::new);

	@ConfigurableItem("Blank Scroll")
	public static final ThiccScroll THICC_SCROLL = register("thicc_scroll", ThiccScroll::new);

	@ConfigurableItem("Iron Ring")
	public static final IronRing IRON_RING = register("iron_ring", IronRing::new);

	@ConfigurableItem("Etherium Ore")
	public static final EtheriumOre ETHERIUM_ORE = register("etherium_ore", EtheriumOre::new);

	@ConfigurableItem("Etherium Ingot")
	public static final EtheriumIngot ETHERIUM_INGOT = register("etherium_ingot", EtheriumIngot::new);

	@ConfigurableItem("Etherium Nugget")
	public static final EtheriumNugget ETHERIUM_NUGGET = register("etherium_nugget", EtheriumNugget::new);

	@ConfigurableItem("Etherium Scraps")
	public static final EtheriumScraps ETHERIUM_SCRAPS = register("etherium_scraps", EtheriumScraps::new);

	@ConfigurableItem("Ultimate Potions")
	public static final UltimatePotionBase ULTIMATE_POTION = register("ultimate_potion", () ->  new UltimatePotionBase(Rarity.RARE, PotionType.ULTIMATE));

	@ConfigurableItem("Ultimate Potions")
	public static final UltimatePotionSplash ULTIMATE_POTION_SPLASH = register("ultimate_potion_splash", () ->  new UltimatePotionSplash(Rarity.RARE, PotionType.ULTIMATE));

	@ConfigurableItem("Ultimate Potions")
	public static final UltimatePotionLingering ULTIMATE_POTION_LINGERING = register("ultimate_potion_lingering", () ->  new UltimatePotionLingering(Rarity.RARE, PotionType.ULTIMATE));

	@ConfigurableItem("Common Potions")
	public static final UltimatePotionBase COMMON_POTION = register("common_potion", () ->  new UltimatePotionBase(Rarity.COMMON, PotionType.COMMON));

	@ConfigurableItem("Common Potions")
	public static final UltimatePotionSplash COMMON_POTION_SPLASH = register("common_potion_splash", () ->  new UltimatePotionSplash(Rarity.COMMON, PotionType.COMMON));

	@ConfigurableItem("Common Potions")
	public static final UltimatePotionLingering COMMON_POTION_LINGERING = register("common_potion_lingering", () ->  new UltimatePotionLingering(Rarity.COMMON, PotionType.COMMON));

	@ConfigurableItem("Etherium Armor")
	public static final EtheriumArmor ETHERIUM_HELMET = register("etherium_helmet", () -> new EtheriumArmor(ArmorItem.Type.HELMET));

	@ConfigurableItem("Etherium Armor")
	public static final EtheriumArmor ETHERIUM_CHESTPLATE = register("etherium_chestplate", () -> new EtheriumArmor(ArmorItem.Type.CHESTPLATE));

	@ConfigurableItem("Etherium Armor")
	public static final EtheriumArmor ETHERIUM_LEGGINGS = register("etherium_leggings", () -> new EtheriumArmor(ArmorItem.Type.LEGGINGS));

	@ConfigurableItem("Etherium Armor")
	public static final EtheriumArmor ETHERIUM_BOOTS = register("etherium_boots", () -> new EtheriumArmor(ArmorItem.Type.BOOTS));

	@ConfigurableItem("Etherium Pickaxe")
	public static final EtheriumPickaxe ETHERIUM_PICKAXE = register("etherium_pickaxe", EtheriumPickaxe::new);

	@ConfigurableItem("Etherium Waraxe")
	public static final EtheriumAxe ETHERIUM_AXE = register("etherium_axe", EtheriumAxe::new);

	@ConfigurableItem("Etherium Shovel")
	public static final EtheriumShovel ETHERIUM_SHOVEL = register("etherium_shovel", EtheriumShovel::new);

	@ConfigurableItem("Etherium Broadsword")
	public static final EtheriumSword ETHERIUM_SWORD = register("etherium_sword", EtheriumSword::new);

	@ConfigurableItem("Etherium Scythe")
	public static final EtheriumScythe ETHERIUM_SCYTHE = register("etherium_scythe", EtheriumScythe::new);

	@ConfigurableItem("Astral Dust")
	public static final AstralDust ASTRAL_DUST = register("astral_dust", AstralDust::new);

	@ConfigurableItem("The Architect's Inkwell")
	public static final LoreInscriber LORE_INSCRIBER = register("lore_inscriber", LoreInscriber::new);

	@ConfigurableItem("Lore Fragment")
	public static final LoreFragment LORE_FRAGMENT = register("lore_fragment", LoreFragment::new);

	@ConfigurableItem("Ender Rod")
	public static final EnderRod ENDER_ROD = register("ender_rod", EnderRod::new);

	@ConfigurableItem("Astral Breaker")
	public static final AstralBreaker ASTRAL_BREAKER = register("astral_breaker", AstralBreaker::new);

	@ConfigurableItem("Keystone of The Oblivion")
	public static final OblivionStone VOID_STONE = register("void_stone", OblivionStone::new);

	@ConfigurableItem("Tome of Hungering Knowledge")
	public static final EnchantmentTransposer ENCHANTMENT_TRANSPOSER = register("enchantment_transposer", EnchantmentTransposer::new);

	@ConfigurableItem("Tome of Devoured Malignancy")
	public static final CurseTransposer CURSE_TRANSPOSER = register("curse_transposer", CurseTransposer::new);

	@ConfigurableItem("Grace of the Creator")
	public static final FabulousScroll FABULOUS_SCROLL = register("fabulous_scroll", FabulousScroll::new);

	@ConfigurableItem
	public static final StorageCrystal STORAGE_CRYSTAL = register("storage_crystal", StorageCrystal::new);

	@ConfigurableItem
	public static final SoulCrystal SOUL_CRYSTAL = register("soul_crystal", SoulCrystal::new);

	@ConfigurableItem("The Acknowledgment")
	public static final TheAcknowledgment THE_ACKNOWLEDGMENT = register("the_acknowledgment", TheAcknowledgment::new);

	@ConfigurableItem("Tattered Tome")
	public static final RevelationTome TATTERED_TOME = register("tattered_tome", () -> new RevelationTome(Rarity.UNCOMMON, RevelationTome.TomeType.OVERWORLD));

	@ConfigurableItem("Withered Tome")
	public static final RevelationTome WITHERED_TOME = register("withered_tome", () -> new RevelationTome(Rarity.UNCOMMON, RevelationTome.TomeType.NETHER));

	@ConfigurableItem("Corrupted Tome")
	public static final RevelationTome CORRUPTED_TOME = register("corrupted_tome", () -> new RevelationTome(Rarity.RARE, RevelationTome.TomeType.END));

	@ConfigurableItem("Ring of the Seven Curses")
	public static final CursedRing CURSED_RING = register("cursed_ring", CursedRing::new);

	@ConfigurableItem("Twisted Mirror")
	public static final TwistedMirror TWISTED_MIRROR = register("twisted_mirror", TwistedMirror::new);

	@ConfigurableItem("Scroll of a Thousand Curses")
	public static final CursedScroll CURSED_SCROLL = register("cursed_scroll", CursedScroll::new);

	@ConfigurableItem("Emblem of Bloodstained Valor")
	public static final BerserkEmblem BERSERK_CHARM = register("berserk_charm", BerserkEmblem::new);

	@ConfigurableItem("Heart of the Earth")
	public static final EarthHeart EARTH_HEART = register("earth_heart", EarthHeart::new);

	@ConfigurableItem("Twisted Heart")
	public static final TwistedHeart TWISTED_HEART = register("twisted_heart", TwistedHeart::new);

	@ConfigurableItem("Heart of the Guardian")
	public static final GuardianHeart GUARDIAN_HEART = register("guardian_heart", GuardianHeart::new);

	@ConfigurableItem("The Twist")
	public static final TheTwist THE_TWIST = register("the_twist", TheTwist::new);

	@ConfigurableItem("Nefarious Essence")
	public static final EvilEssence EVIL_ESSENCE = register("evil_essence", EvilEssence::new);

	@ConfigurableItem("Nefarious Ingot")
	public static final EvilIngot EVIL_INGOT = register("evil_ingot", EvilIngot::new);

	@ConfigurableItem("Guite to Animal Companionship")
	public static final PetGuidebook ANIMAL_GUIDEBOOK = register("animal_guidebook", PetGuidebook::new);

	@ConfigurableItem("Guide to Feral Hunt")
	public static final HunterGuidebook HUNTER_GUIDEBOOK = register("hunter_guidebook", HunterGuidebook::new);

	@ConfigurableItem("Forbidden Fruit")
	public static final ForbiddenFruit FORBIDDEN_FRUIT = register("forbidden_fruit", ForbiddenFruit::new);

	@ConfigurableItem
	public static final RedemptionPotion REDEMPTION_POTION = register("redemption_potion", RedemptionPotion::new);

	@ConfigurableItem("Exquisite Ring")
	public static final GoldenRing GOLDEN_RING = register("golden_ring", GoldenRing::new);

	@ConfigurableItem("Unholy Stone")
	public static final CursedStone CURSED_STONE = register("cursed_stone", CursedStone::new);

	@ConfigurableItem("Enchanter's Pearl")
	public static final EnchanterPearl ENCHANTER_PEARL = register("enchanter_pearl", EnchanterPearl::new);

	@ConfigurableItem("Pact of Infinite Avarice")
	public static final AvariceScroll AVARICE_SCROLL = register("avarice_scroll", AvariceScroll::new);

	@ConfigurableItem("Essence of Raging Life")
	public static final Infinimeal INFINIMEAL = register("infinimeal", Infinimeal::new);

	@ConfigurableItem("Darkest Scroll")
	public static final DarkestScroll DARKEST_SCROLL = register("darkest_scroll", DarkestScroll::new);

	@ConfigurableItem
	public static final UnwitnessedAmulet UNWITNESSED_AMULET = register("unwitnessed_amulet", UnwitnessedAmulet::new);

	@ConfigurableItem("Potion of Twisted Mercy")
	public static final TwistedPotion TWISTED_POTION = register("twisted_potion", TwistedPotion::new);

	@ConfigurableItem("Bulwark of Blazing Pride")
	public static final InfernalShield INFERNAL_SHIELD = register("infernal_shield", InfernalShield::new);

	@ConfigurableItem("Heart of the Cosmos")
	public static final CosmicHeart COSMIC_HEART = register("cosmic_heart", CosmicHeart::new);

	@ConfigurableItem("Heart of the Abyss")
	public static final AbyssalHeart ABYSSAL_HEART = register("abyssal_heart", AbyssalHeart::new);

	@ConfigurableItem("The Infinitum")
	public static final TheInfinitum THE_INFINITUM = register("the_infinitum", TheInfinitum::new);

	@ConfigurableItem("Celestial Fruit")
	public static final AstralFruit ASTRAL_FRUIT = register("astral_fruit", AstralFruit::new);

	@ConfigurableItem("The Ender Slayer")
	public static final EnderSlayer ENDER_SLAYER = register("ender_slayer", EnderSlayer::new);

	@ConfigurableItem("Non-Euclidean Cube")
	public static final TheCube THE_CUBE = register("the_cube", TheCube::new);

	@ConfigurableItem("The Burden of Desolation")
	public static final DesolationRing DESOLATION_RING = register("desolation_ring", DesolationRing::new);

	@ConfigurableItem("Astral Potato")
	public static final AstralPotato ASTRAL_POTATO = register("astral_potato", AstralPotato::new);

	@ConfigurableItem("Wayfinder of the Damned")
	public static final SoulCompass SOUL_COMPASS = register("soul_compass", SoulCompass::new);

	@ConfigurableItem("Amulet of Ascension")
	public static final AscensionAmulet ASCENSION_AMULET = register("ascension_amulet", AscensionAmulet::new);

	@ConfigurableItem("The Testament of Contempt")
	public static final EldritchAmulet ELDRITCH_AMULET = register("eldritch_amulet", EldritchAmulet::new);

	@ConfigurableItem("Majestic Elytra")
	public static final EnigmaticElytra ENIGMATIC_ELYTRA = register("enigmatic_elytra", EnigmaticElytra::new);

	@ConfigurableItem("Inscrutable Eye")
	public static final EnigmaticEye ENIGMATIC_EYE = register("enigmatic_eye", EnigmaticEye::new);

	@ConfigurableItem("Bottle of Ichor")
	public static final IchorBottle ICHOR_BOTTLE = register("ichor_bottle", IchorBottle::new);

	@ConfigurableItem
	public static final QuotePlayer QUOTE_PLAYER = register("quote_player", QuotePlayer::new);

	@ConfigurableItem("Charming Insignia")
	public static final Insignia INSIGNIA = register("insignia", Insignia::new);

	@ConfigurableItem("Cosmic Scroll")
	public static final Item COSMIC_SCROLL = register("cosmic_scroll", CosmicScroll::new);

	@ConfigurableItem("Deception Amulet")
	public static final Item DECEPTION_AMULET = register("deception_amulet", DeceptionAmulet::new);

	@ConfigurableItem("The Judgement")
	public static final Item THE_JUDGEMENT = register("the_judgement", TheJudgement::new);

	@ConfigurableItem("Soul Dust")
	public static final Item SOUL_DUST = register("soul_dust", SoulDust::new);

	@ConfigurableItem("Eldritch Frying Pan")
	public static final Item ELDRITCH_PAN = register("eldritch_pan", EldritchPan::new);



}
