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

public class LivingExperienceDropEvent extends GeminiEvent {
	public LivingEntity entity;
	public Player attackingPlayer;
	public int droppedExperience;
	public int originalExperience;

	public LivingExperienceDropEvent(LivingEntity entity, Player attackingPlayer, int droppedExperience, int originalExperience) {
		this.entity = entity;
		this.attackingPlayer = attackingPlayer;
		this.droppedExperience = droppedExperience;
		this.originalExperience = originalExperience;
	}

	public LivingEntity getEntity() {
		return this.entity;
	}

	public Player getAttackingPlayer() {
		return this.attackingPlayer;
	}

	public int getDroppedExperience() {
		return this.droppedExperience;
	}

	public void setDroppedExperience(int droppedExperience) {
		this.droppedExperience = droppedExperience;
	}

	public int getOriginalExperience() {
		return this.originalExperience;
	}

	@Override
	public boolean isCancelable() {
		return true;
	}

}
