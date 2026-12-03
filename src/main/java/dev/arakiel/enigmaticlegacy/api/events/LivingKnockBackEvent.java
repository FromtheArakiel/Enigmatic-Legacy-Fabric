package dev.arakiel.enigmaticlegacy.api.events;


import com.mojang.brigadier.CommandDispatcher;
import dev.arakiel.gemini.event.EventResult;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.phys.HitResult;
import java.util.List;

import dev.arakiel.gemini.event.GeminiEvent;

public class LivingKnockBackEvent extends GeminiEvent {
	public LivingEntity entity;
	public float strength;
	public double ratioX;
	public double ratioZ;

	public LivingKnockBackEvent(LivingEntity entity, float strength, double ratioX, double ratioZ) {
		this.entity = entity;
		this.strength = strength;
		this.ratioX = ratioX;
		this.ratioZ = ratioZ;
	}

	public LivingEntity getEntity() {
		return this.entity;
	}

	public float getStrength() {
		return this.strength;
	}

	public void setStrength(float strength) {
		this.strength = strength;
	}

	public double getRatioX() {
		return this.ratioX;
	}

	public void setRatioX(double ratioX) {
		this.ratioX = ratioX;
	}

	public double getRatioZ() {
		return this.ratioZ;
	}

	public void setRatioZ(double ratioZ) {
		this.ratioZ = ratioZ;
	}

	@Override
	public boolean isCancelable() {
		return true;
	}

}
