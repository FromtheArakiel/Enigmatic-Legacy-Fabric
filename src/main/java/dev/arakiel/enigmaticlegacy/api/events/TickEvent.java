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

public class TickEvent extends GeminiEvent {
	public enum Phase {
		START, END, NONE;
	}

	public Phase phase;

	public TickEvent(Phase phase) {
		this.phase = phase;
	}

	public Phase getPhase() {
		return this.phase;
	}

	public static class PlayerTickEvent extends TickEvent {

		public Player player;

		public PlayerTickEvent(Phase phase, Player player) {
			super(phase);
			this.player = player;
		}

		public Player getPlayer() {
			return this.player;
		}

	}

	public static class ClientTickEvent extends TickEvent {


		public ClientTickEvent(Phase phase) {
			super(phase);
		}

	}

	public static class ServerTickEvent extends TickEvent {


		public ServerTickEvent(Phase phase) {
			super(phase);
		}

	}

	public static class LevelTickEvent extends TickEvent {

		public Level level;

		public LevelTickEvent(Phase phase, Level level) {
			super(phase);
			this.level = level;
		}

		public Level getLevel() {
			return this.level;
		}

	}

	public static class RenderTickEvent extends TickEvent {

		public float partialTick;

		public RenderTickEvent(Phase phase, float partialTick) {
			super(phase);
			this.partialTick = partialTick;
		}

		public float getPartialTick() {
			return this.partialTick;
		}

	}

}
