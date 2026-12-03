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

public class EntityTeleportEvent extends GeminiEvent {
	public Entity entity;
	public double targetX;
	public double targetY;
	public double targetZ;

	public EntityTeleportEvent(Entity entity, double targetX, double targetY, double targetZ) {
		this.entity = entity;
		this.targetX = targetX;
		this.targetY = targetY;
		this.targetZ = targetZ;
	}

	public Entity getEntity() {
		return this.entity;
	}

	public double getTargetX() {
		return this.targetX;
	}

	public void setTargetX(double targetX) {
		this.targetX = targetX;
	}

	public double getTargetY() {
		return this.targetY;
	}

	public void setTargetY(double targetY) {
		this.targetY = targetY;
	}

	public double getTargetZ() {
		return this.targetZ;
	}

	public void setTargetZ(double targetZ) {
		this.targetZ = targetZ;
	}

	@Override
	public boolean isCancelable() {
		return true;
	}

	public static class EnderPearl extends EntityTeleportEvent {

		public HitResult hitResult;
		private float attackDamage = 5.0F;

		public EnderPearl(Entity entity, double targetX, double targetY, double targetZ, HitResult hitResult) {
			super(entity, targetX, targetY, targetZ);
			this.hitResult = hitResult;
		}

		public HitResult getHitResult() {
			return this.hitResult;
		}

		/** The player that threw the pearl, if the teleporting entity is one. */
		public net.minecraft.world.entity.player.Player getPlayer() {
			return this.getEntity() instanceof net.minecraft.world.entity.player.Player player ? player : null;
		}

		public float getAttackDamage() {
			return this.attackDamage;
		}

		public void setAttackDamage(float attackDamage) {
			this.attackDamage = attackDamage;
		}

		@Override
		public boolean isCancelable() {
			return true;
		}

	}

	public static class EnderEntity extends EntityTeleportEvent {


		public EnderEntity(Entity entity, double targetX, double targetY, double targetZ) {
			super(entity, targetX, targetY, targetZ);
		}

		@Override
		public boolean isCancelable() {
			return true;
		}

	}

}
