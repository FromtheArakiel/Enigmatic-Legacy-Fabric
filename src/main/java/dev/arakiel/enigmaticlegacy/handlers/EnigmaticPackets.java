package dev.arakiel.enigmaticlegacy.handlers;

import dev.arakiel.enigmaticlegacy.api.network.EnigmaticNetwork;
import dev.arakiel.enigmaticlegacy.packets.clients.*;
import dev.arakiel.enigmaticlegacy.packets.server.*;

/**
 * Wires every packet of the mod into the carrier payload.
 */

public final class EnigmaticPackets {

	private EnigmaticPackets() {

	}

	public static void register() {
		EnigmaticNetwork.register("PacketCosmicRevive", PacketCosmicRevive.class, PacketCosmicRevive::encode, PacketCosmicRevive::decode, PacketCosmicRevive::handle);
		EnigmaticNetwork.register("PacketFlameParticles", PacketFlameParticles.class, PacketFlameParticles::encode, PacketFlameParticles::decode, PacketFlameParticles::handle);
		EnigmaticNetwork.register("PacketForceArrowRotations", PacketForceArrowRotations.class, PacketForceArrowRotations::encode, PacketForceArrowRotations::decode, PacketForceArrowRotations::handle);
		EnigmaticNetwork.register("PacketGenericParticleEffect", PacketGenericParticleEffect.class, PacketGenericParticleEffect::encode, PacketGenericParticleEffect::decode, PacketGenericParticleEffect::handle);
		EnigmaticNetwork.register("PacketHandleItemPickup", PacketHandleItemPickup.class, PacketHandleItemPickup::encode, PacketHandleItemPickup::decode, PacketHandleItemPickup::handle);
		EnigmaticNetwork.register("PacketPatchouliForce", PacketPatchouliForce.class, PacketPatchouliForce::encode, PacketPatchouliForce::decode, PacketPatchouliForce::handle);
		EnigmaticNetwork.register("PacketPermadeath", PacketPermadeath.class, PacketPermadeath::encode, PacketPermadeath::decode, PacketPermadeath::handle);
		EnigmaticNetwork.register("PacketPlayerMotion", PacketPlayerMotion.class, PacketPlayerMotion::encode, PacketPlayerMotion::decode, PacketPlayerMotion::handle);
		EnigmaticNetwork.register("PacketPlayerRotations", PacketPlayerRotations.class, PacketPlayerRotations::encode, PacketPlayerRotations::decode, PacketPlayerRotations::handle);
		EnigmaticNetwork.register("PacketPlayerSetlook", PacketPlayerSetlook.class, PacketPlayerSetlook::encode, PacketPlayerSetlook::decode, PacketPlayerSetlook::handle);
		EnigmaticNetwork.register("PacketPlayQuote", PacketPlayQuote.class, PacketPlayQuote::encode, PacketPlayQuote::decode, PacketPlayQuote::handle);
		EnigmaticNetwork.register("PacketPortalParticles", PacketPortalParticles.class, PacketPortalParticles::encode, PacketPortalParticles::decode, PacketPortalParticles::handle);
		EnigmaticNetwork.register("PacketRecallParticles", PacketRecallParticles.class, PacketRecallParticles::encode, PacketRecallParticles::decode, PacketRecallParticles::handle);
		EnigmaticNetwork.register("PacketSetEntryState", PacketSetEntryState.class, PacketSetEntryState::encode, PacketSetEntryState::decode, PacketSetEntryState::handle);
		EnigmaticNetwork.register("PacketSlotUnlocked", PacketSlotUnlocked.class, PacketSlotUnlocked::encode, PacketSlotUnlocked::decode, PacketSlotUnlocked::handle);
		EnigmaticNetwork.register("PacketSyncPlayTime", PacketSyncPlayTime.class, PacketSyncPlayTime::encode, PacketSyncPlayTime::decode, PacketSyncPlayTime::handle);
		EnigmaticNetwork.register("PacketUpdateCompass", PacketUpdateCompass.class, PacketUpdateCompass::encode, PacketUpdateCompass::decode, PacketUpdateCompass::handle);
		EnigmaticNetwork.register("PacketUpdateExperience", PacketUpdateExperience.class, PacketUpdateExperience::encode, PacketUpdateExperience::decode, PacketUpdateExperience::handle);
		EnigmaticNetwork.register("PacketWitherParticles", PacketWitherParticles.class, PacketWitherParticles::encode, PacketWitherParticles::decode, PacketWitherParticles::handle);
		EnigmaticNetwork.register("PacketAnvilField", PacketAnvilField.class, PacketAnvilField::encode, PacketAnvilField::decode, PacketAnvilField::handle);
		EnigmaticNetwork.register("PacketConfirmTeleportation", PacketConfirmTeleportation.class, PacketConfirmTeleportation::encode, PacketConfirmTeleportation::decode, PacketConfirmTeleportation::handle);
		EnigmaticNetwork.register("PacketEnchantingGUI", PacketEnchantingGUI.class, PacketEnchantingGUI::encode, PacketEnchantingGUI::decode, PacketEnchantingGUI::handle);
		EnigmaticNetwork.register("PacketEnderRingKey", PacketEnderRingKey.class, PacketEnderRingKey::encode, PacketEnderRingKey::decode, PacketEnderRingKey::handle);
		EnigmaticNetwork.register("PacketInkwellField", PacketInkwellField.class, PacketInkwellField::encode, PacketInkwellField::decode, PacketInkwellField::handle);
		EnigmaticNetwork.register("PacketSpellstoneKey", PacketSpellstoneKey.class, PacketSpellstoneKey::encode, PacketSpellstoneKey::decode, PacketSpellstoneKey::handle);
		EnigmaticNetwork.register("PacketToggleMagnetEffects", PacketToggleMagnetEffects.class, PacketToggleMagnetEffects::encode, PacketToggleMagnetEffects::decode, PacketToggleMagnetEffects::handle);
		EnigmaticNetwork.register("PacketUpdateElytraBoosting", PacketUpdateElytraBoosting.class, PacketUpdateElytraBoosting::encode, PacketUpdateElytraBoosting::decode, PacketUpdateElytraBoosting::handle);
		EnigmaticNetwork.register("PacketXPScrollKey", PacketXPScrollKey.class, PacketXPScrollKey::encode, PacketXPScrollKey::decode, PacketXPScrollKey::handle);
	}

}
