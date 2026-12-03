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

public class AnvilUpdateEvent extends GeminiEvent {
	public ItemStack left;
	public ItemStack right;
	public String name;
	public ItemStack output;
	public int cost;
	public int materialCost;
	public Player player;

	public AnvilUpdateEvent(ItemStack left, ItemStack right, String name, ItemStack output, int cost, Player player) {
		this.left = left;
		this.right = right;
		this.name = name;
		this.output = output;
		this.cost = cost;
		this.player = player;
	}

	public ItemStack getLeft() {
		return this.left;
	}

	public ItemStack getRight() {
		return this.right;
	}

	public String getName() {
		return this.name;
	}

	public ItemStack getOutput() {
		return this.output;
	}

	public void setOutput(ItemStack output) {
		this.output = output;
	}

	public int getCost() {
		return this.cost;
	}

	public void setCost(int cost) {
		this.cost = cost;
	}

	public int getMaterialCost() {
		return this.materialCost;
	}

	public void setMaterialCost(int materialCost) {
		this.materialCost = materialCost;
	}

	public Player getPlayer() {
		return this.player;
	}

	@Override
	public boolean isCancelable() {
		return true;
	}

}
