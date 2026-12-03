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

public class LivingEntityUseItemEvent extends GeminiEvent {
	public LivingEntity entity;
	public ItemStack item;
	public int duration;

	public LivingEntityUseItemEvent(LivingEntity entity, ItemStack item, int duration) {
		this.entity = entity;
		this.item = item;
		this.duration = duration;
	}

	public LivingEntity getEntity() {
		return this.entity;
	}

	public ItemStack getItem() {
		return this.item;
	}

	public void setItem(ItemStack item) {
		this.item = item;
	}

	public int getDuration() {
		return this.duration;
	}

	public void setDuration(int duration) {
		this.duration = duration;
	}

	@Override
	public boolean isCancelable() {
		return true;
	}

	public static class Start extends LivingEntityUseItemEvent {


		public Start(LivingEntity entity, ItemStack item, int duration) {
			super(entity, item, duration);
		}

		@Override
		public boolean isCancelable() {
			return true;
		}

	}

	public static class Finish extends LivingEntityUseItemEvent {

		public ItemStack result;

		public Finish(LivingEntity entity, ItemStack item, int duration, ItemStack result) {
			super(entity, item, duration);
			this.result = result;
		}

		public ItemStack getResultStack() {
			return this.result;
		}

		public void setResultStack(ItemStack result) {
			this.result = result;
		}

		@Override
		public boolean isCancelable() {
			return true;
		}

	}

	public static class Tick extends LivingEntityUseItemEvent {


		public Tick(LivingEntity entity, ItemStack item, int duration) {
			super(entity, item, duration);
		}

		@Override
		public boolean isCancelable() {
			return true;
		}

	}

	public static class Stop extends LivingEntityUseItemEvent {


		public Stop(LivingEntity entity, ItemStack item, int duration) {
			super(entity, item, duration);
		}

		@Override
		public boolean isCancelable() {
			return true;
		}

	}

}
