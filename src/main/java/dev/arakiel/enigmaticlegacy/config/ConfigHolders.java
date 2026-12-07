package dev.arakiel.enigmaticlegacy.config;

import java.util.List;
import java.util.function.Consumer;

import dev.arakiel.enigmaticlegacy.config.EnigmaticConfigDefinitions.Client;
import dev.arakiel.enigmaticlegacy.config.EnigmaticConfigDefinitions.Common;

/**
 * Explicit registration of gameplay config consumers.
 */
public final class ConfigHolders {
	public static final List<Consumer<Common>> COMMON = List.of(
			dev.arakiel.enigmaticlegacy.config.EtheriumConfigHandler::onConfig,
			dev.arakiel.enigmaticlegacy.effects.GrowingBloodlustEffect::onConfig,
			dev.arakiel.enigmaticlegacy.effects.GrowingHungerEffect::onConfig,
			dev.arakiel.enigmaticlegacy.helpers.EnigmaticEnchantmentHelper::onConfig,
			dev.arakiel.enigmaticlegacy.items.AngelBlessing::onConfig,
			dev.arakiel.enigmaticlegacy.items.AstralBreaker::onConfig,
			dev.arakiel.enigmaticlegacy.items.AvariceScroll::onConfig,
			dev.arakiel.enigmaticlegacy.items.BerserkEmblem::onConfig,
			dev.arakiel.enigmaticlegacy.items.BlazingCore::onConfig,
			dev.arakiel.enigmaticlegacy.items.CosmicScroll::handleConfig,
			dev.arakiel.enigmaticlegacy.items.CursedRing::onConfig,
			dev.arakiel.enigmaticlegacy.items.CursedScroll::onConfig,
			dev.arakiel.enigmaticlegacy.items.EldritchPan::onConfig,
			dev.arakiel.enigmaticlegacy.items.EndAnchor::onConfig,
			dev.arakiel.enigmaticlegacy.items.EnderSlayer::onConfig,
			dev.arakiel.enigmaticlegacy.items.EnigmaticAmulet::onConfig,
			dev.arakiel.enigmaticlegacy.items.EnigmaticItem::onConfig,
			dev.arakiel.enigmaticlegacy.items.EyeOfNebula::onConfig,
			dev.arakiel.enigmaticlegacy.items.ForbiddenAxe::onConfig,
			dev.arakiel.enigmaticlegacy.items.ForbiddenFruit::onConfig,
			dev.arakiel.enigmaticlegacy.items.GolemHeart::onConfig,
			dev.arakiel.enigmaticlegacy.items.GuardianHeart::onConfig,
			dev.arakiel.enigmaticlegacy.items.HeavenScroll::onConfig,
			dev.arakiel.enigmaticlegacy.items.HunterGuidebook::onConfig,
			dev.arakiel.enigmaticlegacy.items.MagnetRing::onConfig,
			dev.arakiel.enigmaticlegacy.items.MegaSponge::onConfig,
			dev.arakiel.enigmaticlegacy.items.MiningCharm::onConfig,
			dev.arakiel.enigmaticlegacy.items.MonsterCharm::onConfig,
			dev.arakiel.enigmaticlegacy.items.OblivionStone::onConfig,
			dev.arakiel.enigmaticlegacy.items.OceanStone::onConfig,
			dev.arakiel.enigmaticlegacy.items.PetGuidebook::onConfig,
			dev.arakiel.enigmaticlegacy.items.SuperMagnetRing::onConfig,
			dev.arakiel.enigmaticlegacy.items.TheInfinitum::onConfig,
			dev.arakiel.enigmaticlegacy.items.TheTwist::onConfig,
			dev.arakiel.enigmaticlegacy.items.VoidPearl::onConfig,
			dev.arakiel.enigmaticlegacy.items.XPScroll::onConfig,
			dev.arakiel.enigmaticlegacy.items.generic.ItemSpellstoneCurio::onConfig
	);

	public static final List<Consumer<Client>> CLIENT = List.of(
			dev.arakiel.enigmaticlegacy.effects.MoltenHeartEffect::onClientConfig,
			dev.arakiel.enigmaticlegacy.items.AstralBreaker::onClientConfig,
			dev.arakiel.enigmaticlegacy.items.BlazingCore::onClientConfig,
			dev.arakiel.enigmaticlegacy.items.CursedRing::onClientConfig,
			dev.arakiel.enigmaticlegacy.items.EnderRing::onConfig,
			dev.arakiel.enigmaticlegacy.items.ForbiddenFruit::onClientConfig,
			dev.arakiel.enigmaticlegacy.items.MagnetRing::onClientConfig,
			dev.arakiel.enigmaticlegacy.items.OceanStone::onClientConfig
	);

	private ConfigHolders() {

	}
}
