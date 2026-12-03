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

public class LivingChangeTargetEvent extends GeminiEvent {
	public enum TargetType {
		ATTACK_TARGET, SET_TARGET, FORCED, UNKNOWN;
	}

	public LivingEntity entity;
	public LivingEntity newTarget;
	public LivingEntity originalTarget;
	public TargetType targetType;

	public LivingChangeTargetEvent(LivingEntity entity, LivingEntity newTarget, LivingEntity originalTarget, TargetType targetType) {
		this.entity = entity;
		this.newTarget = newTarget;
		this.originalTarget = originalTarget;
		this.targetType = targetType;
	}

	public LivingEntity getEntity() {
		return this.entity;
	}

	public LivingEntity getNewTarget() {
		return this.newTarget;
	}

	public void setNewTarget(LivingEntity newTarget) {
		this.newTarget = newTarget;
	}

	public LivingEntity getOriginalTarget() {
		return this.originalTarget;
	}

	public TargetType getTargetType() {
		return this.targetType;
	}

	@Override
	public boolean isCancelable() {
		return true;
	}

}
