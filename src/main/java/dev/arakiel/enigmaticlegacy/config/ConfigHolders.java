package dev.arakiel.enigmaticlegacy.config;

import java.util.List;

/**
 * Classes that contribute to the config. The original mod discovered them by scanning the
 * annotations of the mod jar; the list is explicit here.
 */

public final class ConfigHolders {
	public static final List<Class<?>> SUBSCRIBE_CONFIG = List.of(
			dev.arakiel.enigmaticlegacy.config.EtheriumConfigHandler.class,
			dev.arakiel.enigmaticlegacy.effects.GrowingBloodlustEffect.class,
			dev.arakiel.enigmaticlegacy.effects.GrowingHungerEffect.class,
			dev.arakiel.enigmaticlegacy.effects.MoltenHeartEffect.class,
			dev.arakiel.enigmaticlegacy.items.AngelBlessing.class,
			dev.arakiel.enigmaticlegacy.items.AstralBreaker.class,
			dev.arakiel.enigmaticlegacy.items.AvariceScroll.class,
			dev.arakiel.enigmaticlegacy.items.BerserkEmblem.class,
			dev.arakiel.enigmaticlegacy.items.BlazingCore.class,
			dev.arakiel.enigmaticlegacy.items.CosmicScroll.class,
			dev.arakiel.enigmaticlegacy.items.CursedRing.class,
			dev.arakiel.enigmaticlegacy.items.CursedScroll.class,
			dev.arakiel.enigmaticlegacy.items.EldritchPan.class,
			dev.arakiel.enigmaticlegacy.items.EndAnchor.class,
			dev.arakiel.enigmaticlegacy.items.EnderRing.class,
			dev.arakiel.enigmaticlegacy.items.EnderSlayer.class,
			dev.arakiel.enigmaticlegacy.items.EnigmaticAmulet.class,
			dev.arakiel.enigmaticlegacy.items.EnigmaticItem.class,
			dev.arakiel.enigmaticlegacy.items.EyeOfNebula.class,
			dev.arakiel.enigmaticlegacy.items.ForbiddenAxe.class,
			dev.arakiel.enigmaticlegacy.items.ForbiddenFruit.class,
			dev.arakiel.enigmaticlegacy.items.GolemHeart.class,
			dev.arakiel.enigmaticlegacy.items.GuardianHeart.class,
			dev.arakiel.enigmaticlegacy.items.HeavenScroll.class,
			dev.arakiel.enigmaticlegacy.items.HunterGuidebook.class,
			dev.arakiel.enigmaticlegacy.items.MagnetRing.class,
			dev.arakiel.enigmaticlegacy.items.MegaSponge.class,
			dev.arakiel.enigmaticlegacy.items.MiningCharm.class,
			dev.arakiel.enigmaticlegacy.items.MonsterCharm.class,
			dev.arakiel.enigmaticlegacy.items.OblivionStone.class,
			dev.arakiel.enigmaticlegacy.items.OceanStone.class,
			dev.arakiel.enigmaticlegacy.items.PetGuidebook.class,
			dev.arakiel.enigmaticlegacy.items.SuperMagnetRing.class,
			dev.arakiel.enigmaticlegacy.items.TheInfinitum.class,
			dev.arakiel.enigmaticlegacy.items.TheTwist.class,
			dev.arakiel.enigmaticlegacy.items.VoidPearl.class,
			dev.arakiel.enigmaticlegacy.items.XPScroll.class,
			dev.arakiel.enigmaticlegacy.items.generic.ItemSpellstoneCurio.class
	);

	public static final List<Class<?>> CONFIGURABLE_ITEMS = List.of(
			dev.arakiel.enigmaticlegacy.registries.EnigmaticItems.class
	);

	private ConfigHolders() {

	}

}
