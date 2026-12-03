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

public class PlayerXpEvent extends GeminiEvent {
	public Player entity;

	public PlayerXpEvent(Player entity) {
		this.entity = entity;
	}

	public Player getEntity() {
		return this.entity;
	}

	@Override
	public boolean isCancelable() {
		return true;
	}

	public static class PickupXp extends PlayerXpEvent {

		public ExperienceOrb orb;

		public PickupXp(Player entity, ExperienceOrb orb) {
			super(entity);
			this.orb = orb;
		}

		public ExperienceOrb getOrb() {
			return this.orb;
		}

		@Override
		public boolean isCancelable() {
			return true;
		}

	}

	public static class XpChange extends PlayerXpEvent {

		public int amount;

		public XpChange(Player entity, int amount) {
			super(entity);
			this.amount = amount;
		}

		public int getAmount() {
			return this.amount;
		}

		public void setAmount(int amount) {
			this.amount = amount;
		}

		@Override
		public boolean isCancelable() {
			return true;
		}

	}

	public static class LevelChange extends PlayerXpEvent {

		public int levels;

		public LevelChange(Player entity, int levels) {
			super(entity);
			this.levels = levels;
		}

		public int getLevels() {
			return this.levels;
		}

		public void setLevels(int levels) {
			this.levels = levels;
		}

		@Override
		public boolean isCancelable() {
			return true;
		}

	}

}
