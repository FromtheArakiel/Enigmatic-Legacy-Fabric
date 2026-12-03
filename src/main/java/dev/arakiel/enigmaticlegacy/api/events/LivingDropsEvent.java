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

public class LivingDropsEvent extends GeminiEvent {
	public LivingEntity entity;
	public DamageSource source;
	public List<ItemEntity> drops;
	public int lootingLevel;
	public boolean recentlyHit;

	public LivingDropsEvent(LivingEntity entity, DamageSource source, List<ItemEntity> drops, int lootingLevel, boolean recentlyHit) {
		this.entity = entity;
		this.source = source;
		this.drops = drops;
		this.lootingLevel = lootingLevel;
		this.recentlyHit = recentlyHit;
	}

	public LivingEntity getEntity() {
		return this.entity;
	}

	public DamageSource getSource() {
		return this.source;
	}

	public List<ItemEntity> getDrops() {
		return this.drops;
	}

	public void setDrops(List<ItemEntity> drops) {
		this.drops = drops;
	}

	public int getLootingLevel() {
		return this.lootingLevel;
	}

	public boolean isRecentlyHit() {
		return this.recentlyHit;
	}

	@Override
	public boolean isCancelable() {
		return true;
	}

}
