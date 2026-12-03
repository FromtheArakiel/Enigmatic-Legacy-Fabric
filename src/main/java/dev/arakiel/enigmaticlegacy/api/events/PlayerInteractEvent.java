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

public class PlayerInteractEvent extends GeminiEvent {
	public Player entity;
	public InteractionHand hand;
	public BlockPos pos;

	public PlayerInteractEvent(Player entity, InteractionHand hand, BlockPos pos) {
		this.entity = entity;
		this.hand = hand;
		this.pos = pos;
	}

	public Player getEntity() {
		return this.entity;
	}

	public InteractionHand getHand() {
		return this.hand;
	}

	public BlockPos getPos() {
		return this.pos;
	}

	@Override
	public boolean isCancelable() {
		return true;
	}

	public static class RightClickItem extends PlayerInteractEvent {

		public ItemStack itemStack;

		public RightClickItem(Player entity, InteractionHand hand, BlockPos pos, ItemStack itemStack) {
			super(entity, hand, pos);
			this.itemStack = itemStack;
		}

		public ItemStack getItemStack() {
			return this.itemStack;
		}

		@Override
		public boolean isCancelable() {
			return true;
		}

	}

	public static class LeftClickBlock extends PlayerInteractEvent {

		public Direction face;

		public LeftClickBlock(Player entity, InteractionHand hand, BlockPos pos, Direction face) {
			super(entity, hand, pos);
			this.face = face;
		}

		public Direction getFace() {
			return this.face;
		}

		@Override
		public boolean isCancelable() {
			return true;
		}

	}

	public static class RightClickBlock extends PlayerInteractEvent {

		public Direction face;

		public RightClickBlock(Player entity, InteractionHand hand, BlockPos pos, Direction face) {
			super(entity, hand, pos);
			this.face = face;
		}

		public Direction getFace() {
			return this.face;
		}

		@Override
		public boolean isCancelable() {
			return true;
		}

	}

	public static class EntityInteract extends PlayerInteractEvent {

		public Entity target;

		public EntityInteract(Player entity, InteractionHand hand, BlockPos pos, Entity target) {
			super(entity, hand, pos);
			this.target = target;
		}

		public Entity getTarget() {
			return this.target;
		}

		@Override
		public boolean isCancelable() {
			return true;
		}

	}

	public static class EntityInteractSpecific extends PlayerInteractEvent {

		public Entity target;

		public EntityInteractSpecific(Player entity, InteractionHand hand, BlockPos pos, Entity target) {
			super(entity, hand, pos);
			this.target = target;
		}

		public Entity getTarget() {
			return this.target;
		}

		@Override
		public boolean isCancelable() {
			return true;
		}

	}

	public static class LeftClickEmpty extends PlayerInteractEvent {


		public LeftClickEmpty(Player entity, InteractionHand hand, BlockPos pos) {
			super(entity, hand, pos);
		}

		@Override
		public boolean isCancelable() {
			return true;
		}

	}

}
