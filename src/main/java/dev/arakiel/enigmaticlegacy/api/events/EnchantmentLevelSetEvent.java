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

public class EnchantmentLevelSetEvent extends GeminiEvent {
	public Level level;
	public BlockPos pos;
	public int enchantRow;
	public int powerLevel;
	public int enchantLevel;
	public int originalLevel;

	public EnchantmentLevelSetEvent(Level level, BlockPos pos, int enchantRow, int powerLevel, int enchantLevel, int originalLevel) {
		this.level = level;
		this.pos = pos;
		this.enchantRow = enchantRow;
		this.powerLevel = powerLevel;
		this.enchantLevel = enchantLevel;
		this.originalLevel = originalLevel;
	}

	public Level getLevel() {
		return this.level;
	}

	public BlockPos getPos() {
		return this.pos;
	}

	public int getEnchantRow() {
		return this.enchantRow;
	}

	public int getPowerLevel() {
		return this.powerLevel;
	}

	public int getEnchantLevel() {
		return this.enchantLevel;
	}

	public void setEnchantLevel(int enchantLevel) {
		this.enchantLevel = enchantLevel;
	}

	public int getOriginalLevel() {
		return this.originalLevel;
	}

	@Override
	public boolean isCancelable() {
		return true;
	}

}
