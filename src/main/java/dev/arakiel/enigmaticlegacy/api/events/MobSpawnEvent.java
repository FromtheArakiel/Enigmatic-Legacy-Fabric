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

public class MobSpawnEvent extends GeminiEvent {
	public LivingEntity entity;
	public ServerLevel level;
	public double x;
	public double y;
	public double z;
	public MobSpawnType spawnType;
	public SpawnGroupData spawnData;

	public MobSpawnEvent(LivingEntity entity, ServerLevel level, double x, double y, double z, MobSpawnType spawnType, SpawnGroupData spawnData) {
		this.entity = entity;
		this.level = level;
		this.x = x;
		this.y = y;
		this.z = z;
		this.spawnType = spawnType;
		this.spawnData = spawnData;
	}

	public LivingEntity getEntity() {
		return this.entity;
	}

	public ServerLevel getLevel() {
		return this.level;
	}

	public double getX() {
		return this.x;
	}

	public double getY() {
		return this.y;
	}

	public double getZ() {
		return this.z;
	}

	public MobSpawnType getSpawnType() {
		return this.spawnType;
	}

	public SpawnGroupData getSpawnData() {
		return this.spawnData;
	}

	public void setSpawnData(SpawnGroupData spawnData) {
		this.spawnData = spawnData;
	}

	public static class FinalizeSpawn extends MobSpawnEvent {

		private boolean spawnCancelled = false;

		public FinalizeSpawn(LivingEntity entity, ServerLevel level, double x, double y, double z, MobSpawnType spawnType, SpawnGroupData spawnData) {
			super(entity, level, x, y, z, spawnType, spawnData);
		}

		public boolean isSpawnCancelled() {
			return this.spawnCancelled;
		}

		public void setSpawnCancelled(boolean spawnCancelled) {
			this.spawnCancelled = spawnCancelled;
		}

	}

}
