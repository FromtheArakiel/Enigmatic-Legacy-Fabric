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

public class MobEffectEvent extends GeminiEvent {
	public LivingEntity entity;
	public MobEffectInstance effectInstance;

	public MobEffectEvent(LivingEntity entity, MobEffectInstance effectInstance) {
		this.entity = entity;
		this.effectInstance = effectInstance;
	}

	public LivingEntity getEntity() {
		return this.entity;
	}

	public MobEffectInstance getEffectInstance() {
		return this.effectInstance;
	}

	public static class Applicable extends MobEffectEvent {

		private net.minecraft.world.item.ItemStack itemStack = net.minecraft.world.item.ItemStack.EMPTY;
		private EventResult result = EventResult.DEFAULT;

		public Applicable(LivingEntity entity, MobEffectInstance effectInstance) {
			super(entity, effectInstance);
		}

		public EventResult getResult() {
			return this.result;
		}

		public void setResult(EventResult result) {
			this.result = result;
		}

		public boolean isCanceled() {
			return this.result == EventResult.DENY;
		}

		@Override
		public boolean isCancelable() {
			return true;
		}

	}

	public static class Added extends MobEffectEvent {

		public MobEffectInstance oldEffectInstance;

		public Added(LivingEntity entity, MobEffectInstance effectInstance, MobEffectInstance oldEffectInstance) {
			super(entity, effectInstance);
			this.oldEffectInstance = oldEffectInstance;
		}

		public MobEffectInstance getOldEffectInstance() {
			return this.oldEffectInstance;
		}

	}

	public static class Remove extends MobEffectEvent {

		public EventResult result;

		public Remove(LivingEntity entity, MobEffectInstance effectInstance, EventResult result) {
			super(entity, effectInstance);
			this.result = result;
		}

		public EventResult getResult() {
			return this.result;
		}

		public void setResult(EventResult result) {
			this.result = result;
		}

		@Override
		public boolean isCancelable() {
			return true;
		}

	}

	public static class Expired extends MobEffectEvent {


		public Expired(LivingEntity entity, MobEffectInstance effectInstance) {
			super(entity, effectInstance);
		}

	}

}
