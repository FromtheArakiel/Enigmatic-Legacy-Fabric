package dev.arakiel.enigmaticlegacy.config;

import dev.arakiel.enigmaticlegacy.config.EnigmaticConfigDefinitions.Common;

import org.jetbrains.annotations.Nullable;

import dev.arakiel.enigmaticlegacy.EnigmaticLegacy;
import dev.arakiel.enigmaticlegacy.api.materials.EnigmaticArmorMaterials;
import dev.arakiel.enigmaticlegacy.api.materials.EnigmaticMaterials;
import dev.arakiel.enigmaticlegacy.handlers.SuperpositionHandler;
import dev.arakiel.enigmaticlegacy.items.CosmicScroll;
import dev.arakiel.enigmaticlegacy.objects.Perhaps;
import dev.arakiel.enigmaticlegacy.packets.clients.PacketPlayerMotion;
import dev.arakiel.enigmaticlegacy.registries.EnigmaticItems;
import dev.arakiel.enigmaticlegacy.registries.EnigmaticSounds;
import dev.arakiel.enigmaticlegacy.registries.EnigmaticTabs;
import dev.arakiel.enigmaticlegacy.etherium.core.IEtheriumConfig;
import com.google.common.base.Preconditions;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.core.Holder;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.phys.Vec3;
import dev.arakiel.enigmaticlegacy.api.network.EnigmaticNetwork;

public class EtheriumConfigHandler implements IEtheriumConfig {
	private static EtheriumConfigHandler instance;
	private static Perhaps shieldThreshold;
	private static Perhaps shieldReduction;
	private static int axeMiningVolume;
	private static int pickaxeMiningRadius;
	private static int pickaxeMiningDepth;
	private static int scytheMiningVolume;
	private static int shovelMiningRadius;
	private static int shovelMiningDepth;
	private static int swordCooldown;

	public EtheriumConfigHandler() {
		Preconditions.checkArgument(instance == null, "Etherium config handler already created!");
		instance = this;
	}

	public static EtheriumConfigHandler instance() {
		return instance;
	}

	public static void onConfig(Common config) {

		shieldThreshold = new Perhaps(config.EtheriumArmorShieldThreshold);
		shieldReduction = new Perhaps(config.EtheriumArmorShieldReduction);
		axeMiningVolume = config.EtheriumAxeMiningVolume;
		pickaxeMiningRadius = config.EtheriumPickaxeMiningRadius;
		pickaxeMiningDepth = config.EtheriumPickaxeMiningDepth;
		scytheMiningVolume = config.EtheriumScytheMiningVolume;
		shovelMiningRadius = config.EtheriumShovelMiningRadius;
		shovelMiningDepth = config.EtheriumShovelMiningDepth;
		swordCooldown = config.EtheriumSwordCooldown;
	}

	@Override
	public Ingredient getRepairMaterial() {
		return Ingredient.of(EnigmaticItems.ETHERIUM_INGOT);
	}

	@Override
	public void knockBack(LivingEntity entityIn, float strength, double xRatio, double zRatio) {
		entityIn.hasImpulse = true;
		Vec3 vec3d = new Vec3(0D, 0D, 0D);
		Vec3 vec3d1 = (new Vec3(xRatio, 0.0D, zRatio)).normalize().scale(strength);

		if (entityIn instanceof ServerPlayer) {
			EnigmaticNetwork.sendToPlayer((ServerPlayer) entityIn, new PacketPlayerMotion(vec3d.x / 2.0D - vec3d1.x, entityIn.onGround() ? Math.min(0.4D, vec3d.y / 2.0D + strength) : vec3d.y, vec3d.z / 2.0D - vec3d1.z));
		}
		entityIn.setDeltaMovement(vec3d.x / 2.0D - vec3d1.x, entityIn.onGround() ? Math.min(0.4D, vec3d.y / 2.0D + strength) : vec3d.y, vec3d.z / 2.0D - vec3d1.z);
	}

	@Override
	public CreativeModeTab getCreativeTab() {
		return EnigmaticTabs.MAIN;
	}

	@Override
	public String getOwnerMod() {
		return EnigmaticLegacy.MODID;
	}

	@Override
	public ArmorMaterial getArmorMaterial() {
		return EnigmaticArmorMaterials.ETHERIUM;
	}

	@Override
	public Perhaps getShieldThreshold(@Nullable Player player) {
		if (player != null) {
			try {
				if (SuperpositionHandler.hasArchitectsFavor(player))
					return CosmicScroll.etheriumShieldThreshold;
			} catch (Exception ex) {
				// NO-OP
			}
		}

		return shieldThreshold;
	}

	@Override
	public Perhaps getShieldReduction() {
		return shieldReduction;
	}

	@Override
	public boolean disableAOEShiftInhibition() {
		return EnigmaticConfigHandler.disableAOEShiftSuppression;
	}

	@Override
	public SoundEvent getAOESoundOff() {
		return EnigmaticSounds.CHARGED_OFF;
	}

	@Override
	public SoundEvent getAOESoundOn() {
		return EnigmaticSounds.CHARGED_ON;
	}

	@Override
	public int getAxeMiningVolume() {
		return axeMiningVolume;
	}

	@Override
	public int getPickaxeMiningDepth() {
		return pickaxeMiningDepth;
	}

	@Override
	public int getPickaxeMiningRadius() {
		return pickaxeMiningRadius;
	}

	@Override
	public int getScytheMiningVolume() {
		return scytheMiningVolume;
	}

	@Override
	public int getShovelMiningDepth() {
		return shovelMiningDepth;
	}

	@Override
	public int getShovelMiningRadius() {
		return shovelMiningRadius;
	}

	@Override
	public int getSwordCooldown() {
		return swordCooldown;
	}

	@Override
	public Tier getToolMaterial() {
		return EnigmaticMaterials.ETHERIUM;
	}

	@Override
	public SoundEvent getShieldTriggerSound() {
		return EnigmaticSounds.SHIELD_TRIGGER;
	}

	@Override
	public boolean isStandalone() {
		return false;
	}

	@Override
	public int getAOEBoost(@Nullable Player player) {
		return player != null && SuperpositionHandler.hasArchitectsFavor(player) ? 2 : 0;
	}

}
