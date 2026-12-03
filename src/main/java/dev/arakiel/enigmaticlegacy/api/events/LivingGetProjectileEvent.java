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

public class LivingGetProjectileEvent extends GeminiEvent {
	public LivingEntity entity;
	public ItemStack projectileWeaponItemStack;
	public ItemStack projectileItemStack;

	public LivingGetProjectileEvent(LivingEntity entity, ItemStack projectileWeaponItemStack, ItemStack projectileItemStack) {
		this.entity = entity;
		this.projectileWeaponItemStack = projectileWeaponItemStack;
		this.projectileItemStack = projectileItemStack;
	}

	public LivingEntity getEntity() {
		return this.entity;
	}

	public ItemStack getProjectileWeaponItemStack() {
		return this.projectileWeaponItemStack;
	}

	public ItemStack getProjectileItemStack() {
		return this.projectileItemStack;
	}

	public void setProjectileItemStack(ItemStack projectileItemStack) {
		this.projectileItemStack = projectileItemStack;
	}

}
