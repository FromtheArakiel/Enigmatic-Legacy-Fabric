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

public class PlayerEvent extends GeminiEvent {
	public Player entity;

	public PlayerEvent(Player entity) {
		this.entity = entity;
	}

	public Player getEntity() {
		return this.entity;
	}

	public static class Clone extends PlayerEvent {

		public Player original;
		public boolean wasDeath;

		public Clone(Player entity, Player original, boolean wasDeath) {
			super(entity);
			this.original = original;
			this.wasDeath = wasDeath;
		}

		public Player getOriginal() {
			return this.original;
		}

		public boolean isWasDeath() {
			return this.wasDeath;
		}

		@Override
		public boolean isCancelable() {
			return true;
		}

	}

	public static class PlayerLoggedInEvent extends PlayerEvent {


		public PlayerLoggedInEvent(Player entity) {
			super(entity);
		}

	}

	public static class PlayerLoggedOutEvent extends PlayerEvent {


		public PlayerLoggedOutEvent(Player entity) {
			super(entity);
		}

	}

	public static class PlayerRespawnEvent extends PlayerEvent {

		public boolean endConquered;

		public PlayerRespawnEvent(Player entity, boolean endConquered) {
			super(entity);
			this.endConquered = endConquered;
		}

		public boolean isEndConquered() {
			return this.endConquered;
		}

	}

	public static class PlayerChangedDimensionEvent extends PlayerEvent {

		public ResourceKey<Level> from;
		public ResourceKey<Level> to;

		public PlayerChangedDimensionEvent(Player entity, ResourceKey<Level> from, ResourceKey<Level> to) {
			super(entity);
			this.from = from;
			this.to = to;
		}

		public ResourceKey<Level> getFrom() {
			return this.from;
		}

		public ResourceKey<Level> getTo() {
			return this.to;
		}

	}

	public static class BreakSpeed extends PlayerEvent {

		public BlockState state;
		public float originalSpeed;
		public float newSpeed;
		public BlockPos pos;

		public BreakSpeed(Player entity, BlockState state, float originalSpeed, float newSpeed, BlockPos pos) {
			super(entity);
			this.state = state;
			this.originalSpeed = originalSpeed;
			this.newSpeed = newSpeed;
			this.pos = pos;
		}

		public BlockState getState() {
			return this.state;
		}

		public float getOriginalSpeed() {
			return this.originalSpeed;
		}

		public float getNewSpeed() {
			return this.newSpeed;
		}

		public void setNewSpeed(float newSpeed) {
			this.newSpeed = newSpeed;
		}

		public BlockPos getPos() {
			return this.pos;
		}

		@Override
		public boolean isCancelable() {
			return true;
		}

	}

	public static class HarvestCheck extends PlayerEvent {

		public BlockState targetBlock;
		public boolean canHarvest;

		public HarvestCheck(Player entity, BlockState targetBlock, boolean canHarvest) {
			super(entity);
			this.targetBlock = targetBlock;
			this.canHarvest = canHarvest;
		}

		public BlockState getTargetBlock() {
			return this.targetBlock;
		}

		public boolean canHarvest() {
			return this.canHarvest;
		}

		public void setCanHarvest(boolean canHarvest) {
			this.canHarvest = canHarvest;
		}

		@Override
		public boolean isCancelable() {
			return true;
		}

	}

	public static class ItemCraftedEvent extends PlayerEvent {

		public ItemStack crafting;
		public Inventory inventory;

		public ItemCraftedEvent(Player entity, ItemStack crafting, Inventory inventory) {
			super(entity);
			this.crafting = crafting;
			this.inventory = inventory;
		}

		public ItemStack getCrafting() {
			return this.crafting;
		}

		public Inventory getInventory() {
			return this.inventory;
		}

	}

	public static class ItemSmeltedEvent extends PlayerEvent {

		public ItemStack smelting;

		public ItemSmeltedEvent(Player entity, ItemStack smelting) {
			super(entity);
			this.smelting = smelting;
		}

		public ItemStack getSmelting() {
			return this.smelting;
		}

	}

	public static class StartTracking extends PlayerEvent {

		public Entity target;

		public StartTracking(Player entity, Entity target) {
			super(entity);
			this.target = target;
		}

		public Entity getTarget() {
			return this.target;
		}

	}

}
