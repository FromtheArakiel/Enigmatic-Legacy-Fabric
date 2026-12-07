package dev.arakiel.enigmaticlegacy.handlers;

import dev.arakiel.enigmaticlegacy.api.events.LootTableView;
import net.minecraft.resources.ResourceKey;
import dev.arakiel.enigmaticlegacy.api.network.EnigmaticServer;
import dev.arakiel.enigmaticlegacy.helpers.EntityNBTHelper;
import static dev.arakiel.enigmaticlegacy.EnigmaticLegacy.*;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.UUID;
import java.util.WeakHashMap;

import dev.arakiel.enigmaticlegacy.effects.GrowingBloodlustEffect;
import dev.arakiel.enigmaticlegacy.effects.GrowingHungerEffect;
import dev.arakiel.enigmaticlegacy.items.*;
import com.google.common.collect.ImmutableList;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.minecraft.world.level.block.ChiseledBookShelfBlock;
import org.apache.commons.lang3.tuple.Triple;

import dev.arakiel.enigmaticlegacy.EnigmaticLegacy;
import dev.arakiel.enigmaticlegacy.api.capabilities.IPlaytimeCounter;
import dev.arakiel.enigmaticlegacy.api.capabilities.PlayerPlaytimeCounter;
import dev.arakiel.enigmaticlegacy.api.events.EndPortalActivatedEvent;
import dev.arakiel.enigmaticlegacy.api.events.EnterBlockEvent;
import dev.arakiel.enigmaticlegacy.api.events.SummonedEntityEvent;
import dev.arakiel.enigmaticlegacy.api.items.ICursed;
import dev.arakiel.enigmaticlegacy.api.quack.IAbyssalHeartBearer;
import dev.arakiel.enigmaticlegacy.api.quack.IProperShieldUser;
import dev.arakiel.enigmaticlegacy.quotes.Quote;
import dev.arakiel.enigmaticlegacy.proxy.ClientRuntime;
import dev.arakiel.enigmaticlegacy.config.EnigmaticConfigHandler;
import dev.arakiel.enigmaticlegacy.effects.MoltenHeartEffect;
import dev.arakiel.enigmaticlegacy.entities.PermanentItemEntity;
import dev.arakiel.enigmaticlegacy.helpers.BlueSkiesHelper;
import dev.arakiel.enigmaticlegacy.helpers.EnigmaticEnchantmentHelper;
import dev.arakiel.enigmaticlegacy.helpers.ItemLoreHelper;
import dev.arakiel.enigmaticlegacy.helpers.ItemNBTHelper;
import dev.arakiel.enigmaticlegacy.helpers.PotionHelper;
import dev.arakiel.enigmaticlegacy.items.EnigmaticAmulet.AmuletColor;
import dev.arakiel.enigmaticlegacy.items.generic.ItemSpellstoneCurio;
import dev.arakiel.enigmaticlegacy.mixin.AccessorAbstractArrowEntity;
import dev.arakiel.enigmaticlegacy.objects.CooldownMap;
import dev.arakiel.enigmaticlegacy.objects.DimensionalPosition;
import dev.arakiel.enigmaticlegacy.objects.Perhaps;
import dev.arakiel.enigmaticlegacy.objects.QuarkHelper;
import dev.arakiel.enigmaticlegacy.objects.RegisteredMeleeAttack;
import dev.arakiel.enigmaticlegacy.objects.TransientPlayerData;
import dev.arakiel.enigmaticlegacy.objects.Vector3;
import dev.arakiel.enigmaticlegacy.packets.clients.PacketCosmicRevive;
import dev.arakiel.enigmaticlegacy.packets.clients.PacketForceArrowRotations;
import dev.arakiel.enigmaticlegacy.packets.clients.PacketPatchouliForce;
import dev.arakiel.enigmaticlegacy.packets.clients.PacketPermadeath;
import dev.arakiel.enigmaticlegacy.packets.clients.PacketPortalParticles;
import dev.arakiel.enigmaticlegacy.packets.clients.PacketRecallParticles;
import dev.arakiel.enigmaticlegacy.packets.clients.PacketSetEntryState;
import dev.arakiel.enigmaticlegacy.packets.clients.PacketSlotUnlocked;
import dev.arakiel.enigmaticlegacy.packets.clients.PacketSyncPlayTime;
import dev.arakiel.enigmaticlegacy.packets.clients.PacketWitherParticles;
import dev.arakiel.enigmaticlegacy.packets.server.PacketAnvilField;
import dev.arakiel.enigmaticlegacy.packets.server.PacketEnchantingGUI;
import dev.arakiel.enigmaticlegacy.packets.server.PacketEnderRingKey;
import dev.arakiel.enigmaticlegacy.packets.server.PacketToggleMagnetEffects;
import dev.arakiel.enigmaticlegacy.registries.EnigmaticBlocks;
import dev.arakiel.enigmaticlegacy.registries.EnigmaticDamageTypes;
import dev.arakiel.enigmaticlegacy.registries.EnigmaticEffects;
import dev.arakiel.enigmaticlegacy.registries.EnigmaticEnchantments;
import dev.arakiel.enigmaticlegacy.registries.EnigmaticItems;
import dev.arakiel.enigmaticlegacy.registries.EnigmaticPotions;
import dev.arakiel.enigmaticlegacy.registries.EnigmaticSounds;
import dev.arakiel.enigmaticlegacy.triggers.BeheadingTrigger;
import dev.arakiel.enigmaticlegacy.triggers.ForbiddenFruitTrigger;
import dev.arakiel.enigmaticlegacy.triggers.RevelationTomeBurntTrigger;
import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Multimap;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

import net.minecraft.ChatFormatting;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.GameProfileArgument;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.ServerRecipeBook;
import net.minecraft.stats.Stats;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.Tuple;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.WrappedGoal;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Blaze;
import net.minecraft.world.entity.monster.CaveSpider;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Drowned;
import net.minecraft.world.entity.monster.ElderGuardian;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.monster.Evoker;
import net.minecraft.world.entity.monster.Ghast;
import net.minecraft.world.entity.monster.Guardian;
import net.minecraft.world.entity.monster.Husk;
import net.minecraft.world.entity.monster.MagmaCube;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.Phantom;
import net.minecraft.world.entity.monster.Pillager;
import net.minecraft.world.entity.monster.Ravager;
import net.minecraft.world.entity.monster.Shulker;
import net.minecraft.world.entity.monster.Silverfish;
import net.minecraft.world.entity.monster.Skeleton;
import net.minecraft.world.entity.monster.Spider;
import net.minecraft.world.entity.monster.Stray;
import net.minecraft.world.entity.monster.Vex;
import net.minecraft.world.entity.monster.Vindicator;
import net.minecraft.world.entity.monster.Witch;
import net.minecraft.world.entity.monster.WitherSkeleton;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.monster.ZombifiedPiglin;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.entity.monster.piglin.PiglinBrute;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.AbstractArrow.Pickup;
import net.minecraft.world.entity.projectile.AbstractHurtingProjectile;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ThrownTrident;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.EnchantWithLevelsFunction;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.functions.SetItemDamageFunction;
import net.minecraft.world.level.storage.loot.functions.SetComponentsFunction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import dev.arakiel.enigmaticlegacy.api.events.AnvilUpdateEvent;
import dev.arakiel.enigmaticlegacy.api.events.LootTableLoadEvent;
import dev.arakiel.gemini.event.enchant.EnchantmentLevelSetEvent;
import dev.arakiel.gemini.event.level.EntityJoinLevelEvent;
import dev.arakiel.enigmaticlegacy.api.events.EntityTeleportEvent;
import dev.arakiel.gemini.event.entity.ProjectileImpactEvent;
import dev.arakiel.gemini.event.entity.living.LivingAttackEvent;
import dev.arakiel.gemini.event.entity.living.LivingChangeTargetEvent;
import dev.arakiel.gemini.event.entity.living.LivingDamageEvent;
import dev.arakiel.gemini.event.entity.living.LivingDeathEvent;
import dev.arakiel.enigmaticlegacy.api.events.LivingDropsEvent;
import dev.arakiel.enigmaticlegacy.api.events.LivingTickEvent;
import dev.arakiel.gemini.event.entity.living.LivingExperienceDropEvent;
import dev.arakiel.gemini.event.entity.living.LivingGetProjectileEvent;
import dev.arakiel.gemini.event.entity.living.LivingHealEvent;
import dev.arakiel.gemini.event.entity.living.LivingHurtEvent;
import dev.arakiel.enigmaticlegacy.api.events.LivingKnockBackEvent;
import dev.arakiel.enigmaticlegacy.api.events.LootingLevelEvent;
import dev.arakiel.gemini.event.effect.MobEffectApplicableEvent;
import dev.arakiel.gemini.event.spawn.FinalizeSpawnEvent;
import dev.arakiel.gemini.event.entity.player.AdvancementEarnEvent;
import dev.arakiel.gemini.event.entity.player.PlayerAttackEntityEvent;
import dev.arakiel.enigmaticlegacy.api.events.PlayerEvent;
import dev.arakiel.gemini.event.entity.player.PlayerChangedDimensionEvent;
import dev.arakiel.enigmaticlegacy.api.events.PlayerEvent.PlayerRespawnEvent;
import dev.arakiel.gemini.event.entity.player.PlayerCloneEvent;
import dev.arakiel.enigmaticlegacy.api.events.PlayerEvent.ItemCraftedEvent;
import dev.arakiel.gemini.event.block.FurnaceFuelBurnTimeEvent;
import dev.arakiel.gemini.event.EventResult;
import dev.arakiel.gemini.event.EventPriority;
import dev.arakiel.gemini.event.SubscribeEvent;
import dev.arakiel.gemini.event.command.RegisterCommandsEvent;
import dev.arakiel.gemini.event.server.PlayerLoggedInEvent;
import dev.arakiel.gemini.util.GeminiItems;
import dev.arakiel.enigmaticlegacy.api.network.EnigmaticNetwork;
import net.minecraft.core.registries.BuiltInRegistries;
import dev.arakiel.curiosfabric.api.event.DropRulesEvent;
import dev.arakiel.curiosfabric.api.type.capability.ICurio.DropRule;
import dev.arakiel.curiosfabric.client.gui.CuriosScreen;

import javax.tools.Tool;

/**
 * Generic event handler of the whole mod.
 * @author Integral
 */

public class EnigmaticEventHandler {
	private static final String NBT_KEY_PATCHOULIFORCE = "enigmaticlegacy.patchouliforce";
	private static final String NBT_KEY_ENIGMATICGIFT = "enigmaticlegacy.firstjoin";
	private static final String NBT_KEY_CURSEDGIFT = "enigmaticlegacy.cursedgift";
	private static final String NBT_KEY_ENABLESPELLSTONE = "enigmaticlegacy.spellstones_enabled";
	private static final String NBT_KEY_ENABLERING = "enigmaticlegacy.rings_enabled";
	private static final String NBT_KEY_ENABLESCROLL = "enigmaticlegacy.scrolls_enabled";

	public static final ResourceLocation FIREBAR_LOCATION = ResourceLocation.fromNamespaceAndPath(EnigmaticLegacy.MODID, "textures/gui/firebar.png");
	public static final ResourceLocation ICONS_LOCATION = ResourceLocation.fromNamespaceAndPath(EnigmaticLegacy.MODID, "textures/gui/generic_icons.png");

	public static final CooldownMap DEFERRED_TOASTS = new CooldownMap();
	public static final Map<LivingEntity, Float> KNOCKBACK_THAT_BASTARD = new WeakHashMap<>();
	public static final Random THEY_SEE_ME_ROLLIN = new Random();
	public static final Multimap<Player, Item> POSTMORTAL_POSESSIONS = ArrayListMultimap.create();
	public static final Multimap<Player, Guardian> AGERED_GUARDIANS = ArrayListMultimap.create();
	public static final Map<Player, AABB> DESOLATION_BOXES = new WeakHashMap<>();
	public static final Map<Player, Float> LAST_HEALTH = new WeakHashMap<>();
	public static final Map<Player, Integer> LAST_SOUL_COMPASS_UPDATE = new WeakHashMap<>();
	private static final Map<ServerPlayer, Integer> RECIPE_RETRIGGER_DELAYS = new WeakHashMap<>();
	private static final int RECIPE_RETRIGGER_DELAY = 40;
	public static final List<ServerPlayer> SCHEDULED_DATA_SYNC = new ArrayList<>();

	public static int scheduledCubeRevive = -1;
	public static boolean isPoisonHurt = false;
	public static boolean isApplyingNightVision = false;

	@SubscribeEvent
	public void onGetProjectile(LivingGetProjectileEvent event) {
                ItemStack weapon = event.getWeapon();

		if (weapon.getItem() instanceof CrossbowItem && EnigmaticEnchantmentHelper.getLevel(weapon, EnigmaticEnchantments.CEASELESS) > 0) {
                        ItemStack arrows = event.getProjectile();

			if (arrows.isEmpty() && EnigmaticEnchantmentHelper.allowNoArrow) {
                                event.setProjectile(new ItemStack(Items.ARROW, 64));
			} else if (arrows.getItem() instanceof ArrowItem) {
				ItemStack arrowsCopy = arrows.copy();
				arrowsCopy.setCount(64);
                                event.setProjectile(arrowsCopy);
			}
		}
	}

        @SubscribeEvent
        public void onCommandRegistry(RegisterCommandsEvent event) {
                registerCommands(event.getDispatcher());
        }

        private static void registerCommands(CommandDispatcher<CommandSourceStack> dispatcher) {
		LiteralArgumentBuilder<CommandSourceStack> root = Commands.literal("enigmaticlegacy");

		root.then(Commands.literal("haveadv").requires(source -> source.hasPermission(2))
				.then(Commands.argument("advancement", ResourceLocationArgument.id())
				.executes(source -> {
					ServerPlayer player = source.getSource().getPlayerOrException();
					net.minecraft.advancements.AdvancementHolder adv = ResourceLocationArgument.getAdvancement(source, "advancement");

					if (adv != null) {
						boolean have = SuperpositionHandler.hasAdvancement(player, adv.id());
						MutableComponent reply = Component.literal("Advancement exists, and you "
								+ (have ? "do" : "don't") + " have it.");
						source.getSource().sendSuccess(() -> reply.withStyle(have ? ChatFormatting.GREEN
								: ChatFormatting.RED), true);
						return 1;
					} else {
						MutableComponent reply = Component.literal("Advancement does not exist.");
						source.getSource().sendFailure(reply);
						return 0;
					}
				})));

		root.then(Commands.literal("cursetime").requires(source -> source.hasPermission(4))
				.then(Commands.literal("get")
						.then(Commands.argument("player", EntityArgument.player())
								.executes(EnigmaticEventHandler::handleGetRingTime)))
				.then(curseTimeOperation("add", CurseTimeOperation.ADD))
				.then(curseTimeOperation("sub", CurseTimeOperation.SUBTRACT))
				.then(curseTimeOperation("set", CurseTimeOperation.SET)));

                dispatcher.register(root);
	}

	private static LiteralArgumentBuilder<CommandSourceStack> curseTimeOperation(
			String name,
			CurseTimeOperation operation
	) {
		return Commands.literal(name)
				.then(Commands.argument("percent", DoubleArgumentType.doubleArg(0.0D))
						.executes(context -> handleCurseTime(context, operation)));
	}

	private static int handleGetRingTime(CommandContext<CommandSourceStack> source) throws CommandSyntaxException {
		ServerPlayer player = EntityArgument.getPlayer(source, "player");
		IPlaytimeCounter counter =  IPlaytimeCounter.get(player);
		String name = player.getDisplayName().getString();
		long time = counter.getTimeWithCurses();
		String percent = SuperpositionHandler.getSufferingTime(player);

		Component reply = Component.literal(name + " is bearing the Seven Curses for " + time
				+ " ticks, or " + percent + " of their time in this world.")
				.withStyle(ChatFormatting.GREEN);
		source.getSource().sendSuccess(() -> reply, true);
		return Command.SINGLE_SUCCESS;
	}

	private static int handleCurseTime(
			CommandContext<CommandSourceStack> source,
			CurseTimeOperation operation
	) throws CommandSyntaxException {
		ServerPlayer player = source.getSource().getPlayerOrException();
		IPlaytimeCounter counter = IPlaytimeCounter.get(player);
		double currentPercent = SuperpositionHandler.getSufferingFraction(player) * 100.0D;
		double amount = DoubleArgumentType.getDouble(source, "percent");
		double targetPercent = switch (operation) {
			case ADD -> currentPercent + amount;
			case SUBTRACT -> currentPercent - amount;
			case SET -> amount;
		};
		targetPercent = Mth.clamp(targetPercent, 0.0D, 100.0D);

		long totalTime = counter.getTimeWithCurses() + counter.getTimeWithoutCurses();
		if (totalTime <= 0L) {
			totalTime = 10000L;
		}

		long timeWithCurses = Math.round(totalTime * targetPercent / 100.0D);
		counter.setTimeWithCurses(timeWithCurses);
		counter.setTimeWithoutCurses(totalTime - timeWithCurses);
		syncPlayTime(player);

		Component reply = Component.literal(player.getDisplayName().getString()
				+ "'s Seven Curses usage time is now "
				+ SuperpositionHandler.getSufferingTime(player) + ".")
				.withStyle(ChatFormatting.GREEN);
		source.getSource().sendSuccess(() -> reply, true);
		return Command.SINGLE_SUCCESS;
	}

	private enum CurseTimeOperation {
		ADD,
		SUBTRACT,
		SET
	}

	@SubscribeEvent
	public void onEnderPearlTeleport(EntityTeleportEvent.EnderPearl event) {
		if (SuperpositionHandler.hasCurio(event.getPlayer(), EnigmaticItems.EYE_OF_NEBULA)
				|| SuperpositionHandler.hasCurio(event.getPlayer(), EnigmaticItems.THE_CUBE)) {
			event.setAttackDamage(0);
		}
	}

	@SubscribeEvent
	public void onEnderTeleport(EntityTeleportEvent.EnderEntity event) {
		if (EntityNBTHelper.get(event.getEntity()).contains("ELTeleportBlock")) {
			event.setCanceled(true);
		}
	}

	@SubscribeEvent
        public void onApplyPotion(MobEffectApplicableEvent event) {
		if (event.getEntity() instanceof Player) {
			Player player = (Player) event.getEntity();
                        MobEffectInstance effect = event.getEffect();

			if (isApplyingNightVision)
				return;

			if (effect.getEffect().unwrapKey()
					.map(key -> key.location().equals(ResourceLocation.fromNamespaceAndPath("mana-and-artifice", "chrono-exhaustion")))
					.orElse(false))
				return;

			if (SuperpositionHandler.hasCurio(player, EnigmaticItems.VOID_PEARL)) {
				event.setResult(EventResult.DENY);
			} else if ((SuperpositionHandler.hasCurio(player, EnigmaticItems.ENIGMATIC_ITEM)
					|| SuperpositionHandler.hasCurio(player, EnigmaticItems.THE_CUBE)) && !effect.getEffect().value().isBeneficial()) {
				event.setResult(EventResult.DENY);
			}
		}
	}

	@SubscribeEvent(receiveCanceled = true)
	public void onEnchantmentLevelSet(EnchantmentLevelSetEvent event) {
		BlockPos where = event.getPos();
		boolean shouldBoost = false;

		int radius = 16;
		List<Player> players = event.getLevel().getEntitiesOfClass(Player.class,
				AABB.encapsulatingFullBlocks(where.offset(-radius, -radius, -radius),
						where.offset(radius, radius, radius)));

		for (Player player : players)
			if (SuperpositionHandler.isTheCursedOne(player)) {
				shouldBoost = true;
			}

		if (shouldBoost) {
			event.setEnchantLevel(event.getEnchantLevel() + CursedRing.enchantingBonus);
		}
	}

	@SubscribeEvent(receiveCanceled = true)
	public void onItemBurnt(FurnaceFuelBurnTimeEvent event) {
                if (event.getFuel() != null && event.getFuel().getItem() instanceof RevelationTome) {
                        if (EnigmaticServer.get() != null && ItemNBTHelper.verifyExistance(event.getFuel(), RevelationTome.lastHolderTag)) {
                                ServerPlayer player = EnigmaticServer.get().getPlayerList().getPlayer(ItemNBTHelper.getUUID(event.getFuel(), RevelationTome.lastHolderTag, Mth.createInsecureUUID()));

				if (player != null) {
					RevelationTomeBurntTrigger.INSTANCE.trigger(player);
				}
			}
		}
	}


	@SubscribeEvent
	public void onLooting(LootingLevelEvent event) {
		if (event.getDamageSource() != null)
			if (event.getDamageSource().getEntity() instanceof Player) {
				Player player = (Player) event.getDamageSource().getEntity();

				// NO-OP
			}
	}

	@SubscribeEvent(priority = EventPriority.LOWEST)
	public void miningStuff(PlayerEvent.BreakSpeed event) {

		/*
		 * Handler for calculating mining speed boost from wearing Charm of Treasure Hunter.
		 */

		float originalSpeed = event.getOriginalSpeed();
		float correctedSpeed = originalSpeed;

		float miningBoost = 1.0F;
		if (SuperpositionHandler.hasCurio(event.getEntity(), EnigmaticItems.MINING_CHARM)) {
			miningBoost += MiningCharm.breakSpeedBonus.asModifier();
		}

		if (SuperpositionHandler.hasCurio(event.getEntity(), EnigmaticItems.CURSED_SCROLL)) {
			miningBoost += CursedScroll.miningBoost.asModifier()*SuperpositionHandler.getCurseAmount(event.getEntity());
		}

		if (EnigmaticItems.ENIGMATIC_AMULET.hasColor(event.getEntity(), AmuletColor.GREEN)) {
			miningBoost += 0.25F;
		}

		if (SuperpositionHandler.hasCurio(event.getEntity(), EnigmaticItems.THE_CUBE)) {
			miningBoost += 0.6F;
		}

		if (!event.getEntity().onGround())
			if (SuperpositionHandler.hasCurio(event.getEntity(), EnigmaticItems.HEAVEN_SCROLL) || SuperpositionHandler.hasCurio(event.getEntity(), EnigmaticItems.FABULOUS_SCROLL) || SuperpositionHandler.hasCurio(event.getEntity(), EnigmaticItems.ENIGMATIC_ITEM)) {
				correctedSpeed *= 5F;
			}

		if (event.getEntity().isEyeInFluid(FluidTags.WATER) && !EnigmaticEnchantmentHelper.hasAquaAffinity(event.getEntity())) {
			if (SuperpositionHandler.hasCurio(event.getEntity(), EnigmaticItems.OCEAN_STONE)) {
				correctedSpeed *= 5F;
			}
		}

		/*
		if (SuperpositionHandler.hasCurio(event.getEntity(), EnigmaticLegacy.cursedRing) && event.getEntity().inventory.getDestroySpeed(event.getState()) == 1.0F) {
			correctedSpeed += 3.0F;
		}
		 */

		correctedSpeed = correctedSpeed * miningBoost;
		correctedSpeed -= event.getOriginalSpeed();

		event.setNewSpeed(event.getNewSpeed() + correctedSpeed);
	}

	@SubscribeEvent
	public void onHarvestCheck(PlayerEvent.HarvestCheck event) {
		if (event.getEntity() instanceof Player)
			if (!event.canHarvest() && SuperpositionHandler.hasCurio(event.getEntity(), EnigmaticItems.CURSED_RING)) {
				//event.setCanHarvest(event.getTargetBlock().getHarvestLevel() <= 2);
			}
	}

	@SubscribeEvent
        public void onLivingKnockback(LivingKnockBackEvent event) {
		if (KNOCKBACK_THAT_BASTARD.containsKey(event.getEntity())) {
			float knockbackPower = KNOCKBACK_THAT_BASTARD.get(event.getEntity());
			event.setStrength(event.getStrength() * knockbackPower);
			KNOCKBACK_THAT_BASTARD.remove(event.getEntity());
		}

		if (event.getEntity() instanceof Player && SuperpositionHandler.hasCurio(event.getEntity(), EnigmaticItems.CURSED_RING)) {
			event.setStrength(event.getStrength()*CursedRing.knockbackDebuff.asModifier());
		}
	}

	@SubscribeEvent
        public void onEntitySpawn(FinalizeSpawnEvent event) {
		if (event.getSpawnType() == MobSpawnType.NATURAL) {
                        LivingEntity entity = event.getMob();

			if (entity instanceof Piglin || entity instanceof ZombifiedPiglin || entity instanceof IronGolem
					|| entity instanceof EnderMan) {
				if (DESOLATION_BOXES.values().stream().anyMatch(entity.getBoundingBox()::intersects)) {
                                event.setCanceled(true);
				}
			}
		}
	}

	private static void syncPlayTime(Player player) {
		if (!player.level().isClientSide) {
			var counter = IPlaytimeCounter.get(player);
			counter.matchStats();
			EnigmaticNetwork.sendNear(player.getX(), player.getY(), player.getZ(), 64, player.level().dimension(), new PacketSyncPlayTime(player.getUUID(),
							counter.getTimeWithCurses(), counter.getTimeWithoutCurses()));
		}
	}

	@SubscribeEvent
	public void onPlayerTravel(PlayerChangedDimensionEvent event) {
                if (event.getPlayer() instanceof ServerPlayer player) {
			LAST_SOUL_COMPASS_UPDATE.remove(player);

                        if (player.level().dimension() == Level.NETHER) {
				Quote.SULFUR_AIR.playOnceIfUnlocked(player, 240);
                        } else if (player.level().dimension() == Level.END) {
				Quote.TORTURED_ROCKS.playOnceIfUnlocked(player, 240);
			}
		}
	}

	@SubscribeEvent
	public void onPlayerTick(LivingTickEvent event) {
		if (!event.getEntity().isAlive())
			return;

		if (!event.getEntity().level().isClientSide) {
			if (event.getEntity() instanceof ServerPlayer player) {
				Integer delay = RECIPE_RETRIGGER_DELAYS.get(player);
				if (delay != null) {
					if (delay > 0) {
						RECIPE_RETRIGGER_DELAYS.put(player, delay - 1);
					} else {
						RECIPE_RETRIGGER_DELAYS.remove(player);
						this.retriggerRecipeUnlocks(player);
					}
				}
			}

			if (event.getEntity() instanceof EnderMan || event.getEntity() instanceof Shulker) {
				int cooldown =EntityNBTHelper.get(event.getEntity()).getInt("ELTeleportBlock");

				if (cooldown > 0) {
					if (--cooldown > 0) {EntityNBTHelper.get(event.getEntity()).putInt("ELTeleportBlock", cooldown);
					} else {EntityNBTHelper.get(event.getEntity()).remove("ELTeleportBlock");
					}
				}
			}
		}

		if (event.getEntity() instanceof Player player) {
			if (!player.level().isClientSide) {
				SCHEDULED_DATA_SYNC.removeIf(p -> {
					TransientPlayerData.get(p).syncToPlayer();
					return true;
				});

				var counter = IPlaytimeCounter.get(player);

				if (SuperpositionHandler.isTheCursedOne(player)) {
					counter.incrementTimeWithCurses();
				} else {
					counter.incrementTimeWithoutCurses();
				}

				if (SuperpositionHandler.hasCurio(player, EnigmaticItems.DESOLATION_RING) && SuperpositionHandler.isTheWorthyOne(player)) {
					DESOLATION_BOXES.put(player, SuperpositionHandler.getBoundingBoxAroundEntity(player, 128));
				} else {
					DESOLATION_BOXES.remove(player);
				}

				if (SuperpositionHandler.hasItem(player, EnigmaticItems.SOUL_COMPASS)) {
					Integer lastUpdate = LAST_SOUL_COMPASS_UPDATE.get(player);

					if (lastUpdate == null || player.tickCount - lastUpdate > 10) {
						var optional = SuperpositionHandler.updateSoulCompass((ServerPlayer) player);


						optional.ifPresent(tuple -> {
							BlockPos pos = tuple.getB();

							if (player.distanceToSqr(pos.getX(), pos.getY(), pos.getZ()) < 256) {
								player.level().getChunkAt(pos);
								UUID id = tuple.getA();
								int radius = 3;

								AABB box = new AABB(pos.getX() - radius, pos.getY() - radius, pos.getZ() - radius,
										pos.getX() + radius, pos.getY() + radius, pos.getZ() + radius);

								List<PermanentItemEntity> list = player.level().getEntitiesOfClass(PermanentItemEntity.class, box, entity -> entity.getUUID().equals(id));

								if (list.size() <= 0) {
									SoulArchive.getInstance().removeItem(id);
								}
							}
						});
					}
				}

				if (player.tickCount % 100 == 0) {
					syncPlayTime(player);
				}
			} else {
				if (scheduledCubeRevive > 0 && ClientRuntime.INSTANCE.isClientLevelReady()) {
					scheduledCubeRevive--;

					if (scheduledCubeRevive == 0) {
						ClientRuntime.INSTANCE.displayReviveAnimation(player.getId(), 1);
						scheduledCubeRevive = -1;
					}
				}
			}

			/*
			 * Temporary handler for fixing player state corruption.
			 * I still do not know why it happens.
			 */

			if (Float.isNaN(player.getHealth())) {
				player.setHealth(0F);
			}

			if (Float.isNaN(player.getAbsorptionAmount())) {
				player.setAbsorptionAmount(0F);
			}

			BlueSkiesHelper.maybeFixCapability(player);

			if (EnigmaticItems.FORBIDDEN_FRUIT.haveConsumedFruit(player)) {
				FoodData foodStats = player.getFoodData();
				foodStats.setFoodLevel(20);
				foodStats.saturationLevel = 0F;

				if (player.hasEffect(MobEffects.HUNGER)) {
					player.removeEffect(MobEffects.HUNGER);
				}
			}

			if (!CursedRing.disableInsomnia)
				if (player.isSleeping() && SuperpositionHandler.hasCurio(player, EnigmaticItems.CURSED_RING)) {
					if (player.getSleepTimer() == 5) {
						if (player instanceof ServerPlayer) {
							player.sendSystemMessage(Component.translatable("message.enigmaticlegacy.cursed_sleep")
									.withStyle(ChatFormatting.RED));
						}
					} else if (player.getSleepTimer() > 90) {
						player.sleepCounter = 90;
					}
				}

			if (player.isOnFire() && SuperpositionHandler.hasCurio(player, EnigmaticItems.CURSED_RING)) {
				player.setRemainingFireTicks(player.getRemainingFireTicks()+2);
			}

			/*
			 * Handler for faster effect ticking, if player is bearing Blazing Core.
			 */

			if (SuperpositionHandler.hasCurio(player, EnigmaticItems.BLAZING_CORE))
				if (!player.getActiveEffects().isEmpty()) {
					Collection<MobEffectInstance> effects = new ArrayList<>();
					effects.addAll(player.getActiveEffects());

					for (MobEffectInstance effect : effects) {
						if (effect.getEffect().equals(EnigmaticEffects.MOLTEN_HEART)) {
							if (player.tickCount % 2 == 0 && effect.duration > 0) {
								effect.duration += 1;
							}
						} else {
							effect.tick(player, () -> {});
						}
					}

				}

			/*
			 * Handler for removing debuffs from players protected by Etherium Armor Shield.
			 * Removed as of Release 2.5.0.
			 */

			/*
			if (EnigmaticLegacy.etheriumChestplate.hasShield(player))
				if (!player.getActivePotionEffects().isEmpty()) {
					List<MobEffectInstance> effects = new ArrayList<MobEffectInstance>(player.getActivePotionEffects());

					for (MobEffectInstance effect : effects) {
						if (!effect.getPotion().isBeneficial()) {
							player.removePotionEffect(effect.getPotion());
						}
					}
				}
			 */

			if (player instanceof ServerPlayer  serverPlayer) {

				/*
				 * Handler for players' spellstone cooldowns.
				 */

				if (SuperpositionHandler.hasSpellstoneCooldown(player)) {
					SuperpositionHandler.tickSpellstoneCooldown(player, 1);
				}

				TransientPlayerData data = TransientPlayerData.get(player);
				data.setFireImmunityTimer(data.getFireImmunityTimer() - (player.isOnFire() ? 100 : 200));

				if (data.needsSync) {
					data.syncToPlayer();
					data.needsSync = false;
				}

				EnigmaticItems.ENIGMATIC_ITEM.handleEnigmaticFlight(player);

				/*
				 * Detect Unwitnessed Amulet and turn in into random color;
				 */

				for (NonNullList<ItemStack> list : player.getInventory().compartments) {
					for (int i = 0; i < list.size(); ++i) {
						ItemStack stack = list.get(i);

						// Null check 'cause I don't trust you
						if (stack != null) {
							if (stack.is(EnigmaticItems.UNWITNESSED_AMULET)) {
								stack = new ItemStack(EnigmaticItems.ENIGMATIC_AMULET);
								EnigmaticItems.ENIGMATIC_AMULET.setInscription(stack, player.getGameProfile().getName());

								if (EnigmaticAmulet.seededColorGen) {
									EnigmaticItems.ENIGMATIC_AMULET.setSeededColor(stack);
								} else {
									EnigmaticItems.ENIGMATIC_AMULET.setRandomColor(stack);
								}

								list.set(i, stack);
							} else if (CursedRing.autoEquip && !player.isCreative() && !player.isSpectator()
									&& stack.is(EnigmaticItems.CURSED_RING)) {
								if (!SuperpositionHandler.hasCurio(player, EnigmaticItems.CURSED_RING)) {
									if (SuperpositionHandler.tryForceEquip(player, stack)) {
										list.set(i, ItemStack.EMPTY);
									}
								}
							}
						}
					}
				}

				/*
				 * Handle Growing Hunger application.
				 */

				List<ItemStack> handItems = ImmutableList.of(player.getMainHandItem()/*, player.getOffhandItem()*/);

				if (handItems.stream().anyMatch(s -> s.is(EnigmaticItems.ELDRITCH_PAN))) {
					int currentTicks = EldritchPan.HOLDING_DURATIONS.getOrDefault(player, 0);

					if (SuperpositionHandler.cannotHunger(player)) {
						int bloodlustAmplifier = currentTicks / GrowingBloodlustEffect.ticksPerLevel;

						bloodlustAmplifier = Math.min(bloodlustAmplifier, 9);

						player.addEffect(new MobEffectInstance(EnigmaticEffects.GROWING_BLOODLUST,
								MobEffectInstance.INFINITE_DURATION, bloodlustAmplifier, true, true));
					} else {
						int hungerAmplifier = currentTicks / GrowingHungerEffect.ticksPerLevel;

						hungerAmplifier = Math.min(hungerAmplifier, 9);

						player.addEffect(new MobEffectInstance(EnigmaticEffects.GROWING_HUNGER,
								MobEffectInstance.INFINITE_DURATION, hungerAmplifier, true, true));
					}

					EldritchPan.HOLDING_DURATIONS.put(player, currentTicks + 1);
				} else {
					EldritchPan.HOLDING_DURATIONS.put(player, 0);
					player.removeEffect(EnigmaticEffects.GROWING_HUNGER);
					player.removeEffect(EnigmaticEffects.GROWING_BLOODLUST);
				}
			}

		}

	}

	/**
	 * This was done solely to fix interaction with Corpse Complex.
	 * Still needs a more elegant workaround, but should do the trick for now.
	 * @param event
	 */

	@SubscribeEvent(priority = EventPriority.HIGHEST)
	public void onProbableDeath(LivingDeathEvent event) {
		if (event.getLivingEntity() instanceof ServerPlayer) {
			ServerPlayer player = (ServerPlayer) event.getLivingEntity();

			if (SuperpositionHandler.hasCurio(player, EnigmaticItems.CURSED_RING)) {
				POSTMORTAL_POSESSIONS.put(player, EnigmaticItems.CURSED_RING);
			}
		}
	}

	@SubscribeEvent(priority = EventPriority.LOWEST, receiveCanceled = true)
	public void onConfirmedDeath(LivingDeathEvent event) {
		if (event.getLivingEntity() instanceof ServerPlayer) {
			ServerPlayer player = (ServerPlayer) event.getLivingEntity();

			/*
			 * Updates Enigmatic Amulet/Scroll of Postmortal Recall possession status for LivingDropsEvent.
			 */

			if (event.isCanceled()) {
				POSTMORTAL_POSESSIONS.removeAll(player);
				return;
			}

			SuperpositionHandler.setPersistentBoolean(player, "DeathFromEntity", event.getSource().getEntity() instanceof LivingEntity);

			if (SuperpositionHandler.hasCurio(player, EnigmaticItems.ENIGMATIC_AMULET) || SuperpositionHandler.hasItem(player, EnigmaticItems.ENIGMATIC_AMULET)) {
				POSTMORTAL_POSESSIONS.put(player, EnigmaticItems.ENIGMATIC_AMULET);
			} else if (SuperpositionHandler.hasCurio(player, EnigmaticItems.ASCENSION_AMULET) || SuperpositionHandler.hasItem(player, EnigmaticItems.ASCENSION_AMULET)) {
				POSTMORTAL_POSESSIONS.put(player, EnigmaticItems.ASCENSION_AMULET);
			}

			if (SuperpositionHandler.hasItem(player, EnigmaticItems.CURSED_STONE)) {
				POSTMORTAL_POSESSIONS.put(player, EnigmaticItems.CURSED_STONE);

				for (List<ItemStack> list : player.getInventory().compartments) {
					for (ItemStack itemstack : list) {
						if (!itemstack.isEmpty() && itemstack.getItem() == EnigmaticItems.CURSED_STONE) {
							itemstack.setCount(0);
						}
					}
				}
			}

			if (SuperpositionHandler.hasCurio(player, EnigmaticItems.ESCAPE_SCROLL)) {
				POSTMORTAL_POSESSIONS.put(player, EnigmaticItems.ESCAPE_SCROLL);

				if (!player.level().isClientSide) {
					ItemStack tomeStack = SuperpositionHandler.getCurioStack(player, EnigmaticItems.ESCAPE_SCROLL);
					PermanentItemEntity droppedTomeStack = new PermanentItemEntity(player.level(), player.getX(), player.getY() + (player.getBbHeight() / 2), player.getZ(), tomeStack.copy());
					droppedTomeStack.setPickupDelay(10);
					player.level().addFreshEntity(droppedTomeStack);

					tomeStack.shrink(1);
				}
			}

			if (SuperpositionHandler.hasCurio(player, EnigmaticItems.ELDRITCH_AMULET) && SuperpositionHandler.isTheWorthyOne(player)) {
				EnigmaticItems.ELDRITCH_AMULET.storeInventory(player);
				POSTMORTAL_POSESSIONS.put(player, EnigmaticItems.ELDRITCH_AMULET);
			} else {
				for (int i = 0; i < player.getInventory().armor.size(); i++) {
					ItemStack armor = player.getInventory().armor.get(i);

					if (EnigmaticEnchantmentHelper.getLevel(armor, EnigmaticEnchantments.ETERNAL_BINDING) > 0) {
						player.getInventory().armor.set(i, ItemStack.EMPTY);
						SuperpositionHandler.setPersistentTag(player, "EternallyBoundArmor" + i,
								armor.save(player.level().registryAccess()));
					}
				}
			}
		}

		if (event.getSource().getEntity() instanceof ServerPlayer player) {
			if (SuperpositionHandler.hasCurio(player, EnigmaticItems.THE_CUBE)) {
				EnigmaticItems.THE_CUBE.applyRandomEffect(player, true);
			}

			if (event.getLivingEntity() instanceof WitherBoss) {
				int killedWither = SuperpositionHandler.getPersistentInteger(player, "TimesKilledWither", 0);

				if (killedWither <= 0) {
					Quote.BREATHES_RELIEVED.play(player, 140);
					killedWither++;
				} else if (killedWither == 1) {
					Quote.APPALING_PRESENCE.play(player, 140);
					killedWither++;
				} else if (killedWither == 2) {
					Quote.TERRIFYING_FORM.play(player, 140);
					killedWither++;
				} else if (killedWither > 2 && killedWither < 5) {
					killedWither++;
				} else if (killedWither == 4) {
					Quote.WHETHER_IT_IS.play(player, 140);
					killedWither++;
				}

				SuperpositionHandler.setPersistentInteger(player, "TimesKilledWither", killedWither);
			}
		}

		if (event.getSource().getDirectEntity() instanceof ServerPlayer attacker) {
			ItemStack weapon = attacker.getMainHandItem();

			if (weapon.is(EnigmaticItems.ELDRITCH_PAN)) {
				ResourceLocation killedType = BuiltInRegistries.ENTITY_TYPE.getKey(event.getLivingEntity().getType());

				if (EldritchPan.addKillIfNotPresent(weapon, killedType)) {
					attacker.sendSystemMessage(Component.translatable("message.enigmaticlegacy.eldritch_pan_buff")
							.withStyle(ChatFormatting.GOLD));
				}
			}
		}
	}

							   public void onCurioDrops(DropRulesEvent event) {
		event.addOverride(stack -> EnigmaticEnchantmentHelper.getLevel(stack, EnigmaticEnchantments.ETERNAL_BINDING) > 0,
				DropRule.ALWAYS_KEEP);

		if (event.getEntity() instanceof ServerPlayer player) {
			if (POSTMORTAL_POSESSIONS.containsEntry(player, EnigmaticItems.ELDRITCH_AMULET)) {
				event.addOverride(stack -> EnigmaticEnchantmentHelper.getLevel(stack,
						Enchantments.VANISHING_CURSE) <= 0, DropRule.ALWAYS_KEEP);
			}

			if (this.hadUnholyStone(player) && player.level().dimension() == Level.NETHER) {
				BlockPos deathPos = player.blockPosition();

				if (this.isThereLava(player.level(), deathPos)) {
					BlockPos surfacePos = deathPos;

					while (true) {
						BlockPos nextAbove = surfacePos.offset(0, 1, 0);
						if (this.isThereLava(player.level(), nextAbove)) {
							surfacePos = nextAbove;
							continue;
						} else {
							break;
						}
					}

					boolean confirmLavaPool = true;

					for(int i = -3; i <= 2; ++i) {
						final int fi = i;

						boolean checkArea = BlockPos.betweenClosedStream(surfacePos.offset(-3, i, -3), surfacePos.offset(3, i, 3))
								.map(blockPos -> {
									if (fi <= 0)
										return this.isThereLava(player.level(), blockPos);
									else
										return player.level().isEmptyBlock(blockPos) || this.isThereLava(player.level(), blockPos);
								})
								.reduce((prevResult, nextElement) -> {
									return prevResult && nextElement;
								}).orElse(false);

						confirmLavaPool = confirmLavaPool && checkArea;
					}

					if (confirmLavaPool) {
						event.addOverride(stack -> stack != null && (stack.is(EnigmaticItems.CURSED_RING) || stack.is(EnigmaticItems.DESOLATION_RING)), DropRule.DESTROY);
						EnigmaticItems.SOUL_CRYSTAL.setLostCrystals(player, EnigmaticItems.SOUL_CRYSTAL.getLostCrystals(player)+1);
						SuperpositionHandler.destroyCurio(player, EnigmaticItems.CURSED_RING);
						SuperpositionHandler.destroyCurio(player, EnigmaticItems.DESOLATION_RING);

						player.level().playSound(null, player.blockPosition(), SoundEvents.WITHER_DEATH, SoundSource.PLAYERS, 1.0F, 0.5F);
						SuperpositionHandler.setPersistentBoolean(player, "DestroyedCursedRing", true);
					}
				}
			}
		}
	}

	private boolean isThereLava(Level world, BlockPos pos) {
		FluidState fluidState = world.getBlockState(pos).getFluidState();
		if (fluidState != null && fluidState.is(FluidTags.LAVA) && fluidState.isSource())
			return true;
		else
			return false;
	}

//	@OnlyIn(Dist.CLIENT)
//	@SubscribeEvent(priority = EventPriority.HIGHEST)
//	public void onEarlyTooltip(ItemTooltipEvent event) {
//		if (event.getItemStack().is(EnigmaticItems.ELDRITCH_PAN)) {
//			List<Integer> modifierIndexes = new ArrayList<>();
//
//			for (int i = 0; i < event.getToolTip().size(); i++) {
//				Component line = event.getToolTip().get(i);
//
//				if (line.getContents() instanceof TranslatableContents contents) {
//					if (contents.getKey().startsWith("item.modifiers.")
//							|| contents.getKey().startsWith("attribute.modifier.")) {
//						modifierIndexes.add(i);
//					}
//				}
//			}
//
//			List<Integer> modifierIndexesCopy = new ArrayList<>(modifierIndexes);
//
//			for (int i = 0; i < modifierIndexesCopy.size(); i++) {
//				int prevIndex = i - 1;
//				int currentValue = modifierIndexesCopy.get(i);
//
//				if (prevIndex < 0) {
//					modifierIndexes.add(currentValue - 1);
//					continue;
//				}
//
//				int prevValue = modifierIndexesCopy.get(prevIndex);
//
//				if (currentValue - prevValue > 1) {
//					modifierIndexes.add(currentValue - 1);
//				}
//			}
//
//			//modifierIndexes.stream().map(event.getToolTip()::get).forEach(event.getToolTip()::remove);
//
//			List<Component> removedLines = new ArrayList<>();
//
//			try {
//				for (int index : modifierIndexes) {
//					Component line = event.getToolTip().get(index);
//					removedLines.add(line);
//				}
//
//				for (Component line : removedLines) {
//					event.getToolTip().remove(line);
//				}
//			} catch (Throwable ex) {
//				ex.printStackTrace();
//			}
//		}
//	}

	@SubscribeEvent(priority = EventPriority.HIGHEST)
	public void onLivingDeath(LivingDeathEvent event) {

		if (event.getLivingEntity() instanceof Player && !event.getLivingEntity().level().isClientSide) {
			Player player = (Player) event.getLivingEntity();

			/*
			 * Immortality handler for Heart of Creation and Pearl of the Void.
			 */

			if (isPoisonHurt && event.getSource().is(DamageTypes.MAGIC)) {
				event.setCanceled(true);
				player.setHealth(1);
			} else if (LAST_HEALTH.containsKey(player) && LAST_HEALTH.get(player) >= 1.5F && SuperpositionHandler.hasCurio(player, EnigmaticItems.THE_CUBE)) {
				event.setCanceled(true);
				player.setHealth(1);
			} else if (SuperpositionHandler.hasCurio(player, EnigmaticItems.ENIGMATIC_ITEM) || player.getInventory().contains(new ItemStack(EnigmaticItems.ENIGMATIC_ITEM)) || event.getSource().is(EnigmaticDamageTypes.NEMESIS_CURSE)) {
				event.setCanceled(true);
				player.setHealth(1);
			} else if (SuperpositionHandler.hasCurio(player, EnigmaticItems.VOID_PEARL) && Math.random() <= VoidPearl.undeadProbability.asMultiplier(false)) {
				event.setCanceled(true);
				player.setHealth(1);
			} else {
				if (SuperpositionHandler.isTheWorthyOne(player)) {
					boolean infinitum = false;

					if (player.getMainHandItem() != null && player.getMainHandItem().getItem() == EnigmaticItems.THE_INFINITUM) {
						infinitum = true;
					} else if (player.getMainHandItem() != null && player.getMainHandItem().getItem() == EnigmaticItems.THE_INFINITUM) {
						infinitum = true;
					}

					if (infinitum) {
						if (Math.random() <= TheInfinitum.undeadProbability.asMultiplier(false)) {
							event.setCanceled(true);
							player.setHealth(1);
						}
					}
				}
			}
		}
	}

	@SubscribeEvent(priority = EventPriority.LOW)
	public void onDeathLow(LivingDeathEvent event) {
		if (event.getLivingEntity() instanceof ServerPlayer player) {
			if (SuperpositionHandler.hasCurio(player, EnigmaticItems.THE_CUBE)) {
				if (!SuperpositionHandler.hasSpellstoneCooldown(player)) {
					event.setCanceled(true);
					player.setHealth(player.getMaxHealth()*0.3F);

					EnigmaticItems.THE_CUBE.triggerActiveAbility(player.level(), player, SuperpositionHandler.getCurioStack(player, EnigmaticItems.THE_CUBE));

					player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 1200, 2));
					player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 1200, 1));
					player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 1200, 0));
					player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 1200, 1));

					EnigmaticNetwork.sendNear(player.getX(), player.getY(), player.getZ(), 128, player.level().dimension(), new PacketCosmicRevive(player.getId(), 1));
				}
			}
		}
	}

	@SubscribeEvent
	public void onLivingHeal(LivingHealEvent event) {

		if (event.getLivingEntity() instanceof Player) {
			Player player = (Player) event.getLivingEntity();

			/*
			 * Regeneration slowdown handler for Pearl of the Void.
			 * Removed as of Release 2.5.0.

			if (SuperpositionHandler.hasCurio(player, EnigmaticLegacy.voidPearl)) {
				if (event.getAmount() <= 1.0F) {
					event.setAmount((float) (event.getAmount() / (1.5F * ConfigHandler.VOID_PEARL_REGENERATION_MODIFIER)));
				}
			}
			 */

			if (event.getAmount() <= 1.0F)
				if (EnigmaticItems.FORBIDDEN_FRUIT.haveConsumedFruit(player)) {
					event.setAmount(event.getAmount()*ForbiddenFruit.regenerationSubtraction.asModifierInverted());
				}

			if (SuperpositionHandler.hasCurio(player, EnigmaticItems.CURSED_SCROLL)) {
				event.setAmount(event.getAmount() + (event.getAmount()*(CursedScroll.regenBoost.asModifier()*SuperpositionHandler.getCurseAmount(player))));
			}
		}

	}

	@SubscribeEvent
	public void onProjectileImpact(ProjectileImpactEvent event) {
                if (event.getHitResult() instanceof EntityHitResult result) {

			if (result.getEntity() instanceof Player) {
				Player player = (Player) result.getEntity();
				Entity arrow = event.getProjectile();

				if (!player.level().isClientSide) {
					if (arrow instanceof Projectile) {
						Projectile projectile = (Projectile) arrow;

						if (projectile.getOwner() == player) {
							for (String tag : arrow.getTags()) {
								if (tag.startsWith("AB_DEFLECTED")) {
									try {
										int time = Integer.parseInt(tag.split(":")[1]);
										if (arrow.tickCount - time < 10)
											// If we cancel the event here it gets stuck in the infinite loop
											return;
									} catch (Exception ex) {
										ex.printStackTrace();
									}
								}
							}
						}
					}

					boolean trigger = false;
					double chance = 0.0D;

					if (SuperpositionHandler.hasCurio(player, EnigmaticItems.ANGEL_BLESSING)) {
						trigger = true;
						chance += AngelBlessing.deflectChance.asModifier(false);
					}

					if (SuperpositionHandler.hasCurio(player, EnigmaticItems.THE_CUBE)) {
						trigger = true;
						chance += 0.35;
					}

					if (EnigmaticItems.ENIGMATIC_AMULET.hasColor(player, AmuletColor.VIOLET)) {
						trigger = true;
						chance += 0.15;
					}

					if (trigger && Math.random() <= chance) {
						event.setCanceled(true);

						arrow.setDeltaMovement(arrow.getDeltaMovement().scale(-1.0D));
						arrow.yRotO = arrow.getYRot() + 180.0F;
						arrow.setYRot(arrow.getYRot() + 180.0F);;

						if (arrow instanceof AbstractArrow absar) {
							if (!(absar instanceof ThrownTrident)) {
								absar.setOwner(player);
							}

							((AccessorAbstractArrowEntity)absar).clearHitEntities();
							absar.pickup = Pickup.CREATIVE_ONLY;
							absar.setPierceLevel((byte) 0);
						} else if (arrow instanceof AbstractHurtingProjectile) {
							((AbstractHurtingProjectile) arrow).setOwner(player);

							arrow.setDeltaMovement(arrow.getDeltaMovement().scale(-1.0D));
						}

						arrow.getTags().removeIf(tag -> tag.startsWith("AB_DEFLECTED"));
						arrow.addTag("AB_DEFLECTED:" + arrow.tickCount);

						EnigmaticNetwork.sendNear(player.getX(), player.getY(), player.getZ(), 64.0D, player.level().dimension(), new PacketForceArrowRotations(arrow.getId(), arrow.getYRot(), arrow.getXRot(), arrow.getDeltaMovement().x, arrow.getDeltaMovement().y, arrow.getDeltaMovement().z, arrow.getX(), arrow.getY(), arrow.getZ()));
						player.level().playSound(null, player.blockPosition(), EnigmaticSounds.DEFLECT, SoundSource.PLAYERS, 1.0F, 0.95F + (float) (Math.random() * 0.1D));
					}
				} /*else {
					if (event.getEntity().getTags().contains("enigmaticlegacy.redirected")) {
						event.setCanceled(true);
						event.getEntity().removeTag("enigmaticlegacy.redirected");
					}
				}*/
			}
		}
	}

	@SubscribeEvent
	public void onEntityAttacked(LivingAttackEvent event) {
		if (event.getLivingEntity().level().isClientSide)
			return;

		/*
		 * Handler for immunities and projectile deflection.
		 */

		if (event.getLivingEntity() instanceof Player player) {
			if (player.hasEffect(EnigmaticEffects.MOLTEN_HEART)
					&& ((dev.arakiel.enigmaticlegacy.effects.MoltenHeartEffect) EnigmaticEffects.MOLTEN_HEART
							.value()).providesImmunity(event.getSource())) {
				event.setCanceled(true);
				return;
			}

			if (event.getSource().getDirectEntity() instanceof AbstractHurtingProjectile || event.getSource().getDirectEntity() instanceof AbstractArrow) {
				/*if (SuperpositionHandler.hasCurio(player, EnigmaticLegacy.angelBlessing) && Math.random() <= ConfigHandler.ANGEL_BLESSING_DEFLECT_CHANCE.asModifier(false)) {
					event.setCanceled(true);
					Entity arrow = event.getSource().getImmediateSource();

					if (!arrow.world.isRemote) {
						CompoundTag data = arrow.serializeNBT();
						Entity entity = arrow.getType().create(arrow.world);
						entity.deserializeNBT(data);
						entity.setUniqueId(Mth.getRandomUUID());
						entity.setPositionAndUpdate(arrow.getPosX(), arrow.getPosY(), arrow.getPosZ());
						entity.setMotion(arrow.getMotion().scale(-1.0D));

						entity.rotationYaw = arrow.rotationYaw + 180.0F;
						entity.prevRotationYaw = arrow.rotationYaw + 180.0F;

						if (entity instanceof AbstractArrow && !(entity instanceof ThrownTrident)) {
							((AbstractArrow) entity).setShooter(player);
						} else if (entity instanceof AbstractHurtingProjectile) {
							((AbstractHurtingProjectile) entity).setShooter(player);

							((AbstractHurtingProjectile) entity).accelerationX = -((AbstractHurtingProjectile) arrow).accelerationX;
							((AbstractHurtingProjectile) entity).accelerationY = -((AbstractHurtingProjectile) arrow).accelerationY;
							((AbstractHurtingProjectile) entity).accelerationZ = -((AbstractHurtingProjectile) arrow).accelerationZ;
						}

						arrow.remove();
						arrow.forceSetPosition(0, 0, 0);

						EnigmaticNetwork.sendNear(player.getPosX(), player.getPosY(), player.getPosZ(), 64.0D, player.world.getDimensionKey(), new PacketForceArrowRotations(arrow.getEntityId(), arrow.rotationYaw, arrow.rotationPitch, arrow.getMotion().x, arrow.getMotion().y, arrow.getMotion().z));

						//player.world.playSound(null, player.getPosition(), SoundEvents.ENTITY_ENDER_PEARL_THROW, SoundSource.PLAYERS, 1.0F, 0.95F + (float) (Math.random() * 0.1D));
						player.world.playSound(null, player.getPosition(), EnigmaticLegacy.DEFLECT, SoundSource.PLAYERS, 1.0F, 0.95F + (float) (Math.random() * 0.1D));

						player.world.addEntity(entity);
					}

				}*/
			}

			if (event.getSource().is(DamageTypes.FALL)) {
				if (EnigmaticItems.ENIGMATIC_AMULET.hasColor(player, AmuletColor.MAGENTA) && event.getAmount() <= 2.0f) {
					event.setCanceled(true);
				}
			}

			List<ItemStack> advancedCurios = SuperpositionHandler.getAdvancedCurios(player);
			if (advancedCurios.size() > 0) {
				for (ItemStack advancedCurioStack : advancedCurios) {
					ItemSpellstoneCurio advancedCurio = (ItemSpellstoneCurio) advancedCurioStack.getItem();

					if (advancedCurio.immunityList.stream().anyMatch(event.getSource()::is)) {
						event.setCanceled(true);
					}

					/*
					 * This used to heal player from debuff damage if they have Pearl of the Void.
					 * Removed in 2.5.0 Release.
					 */

					/*
					if (advancedCurio == EnigmaticLegacy.voidPearl && EnigmaticLegacy.voidPearl.healList.contains(event.getSource().damageType)) {
						player.heal(event.getAmount());
						event.setCanceled(true);
					}
					 */
				}
			}

			/*
			 * Handler for Eye of the Nebula dodge effect.
			 */

			if (SuperpositionHandler.hasCurio(player, EnigmaticItems.EYE_OF_NEBULA) && !event.isCanceled()) {
				if (EyeOfNebula.dodgeProbability.roll() && player.invulnerableTime <= 10 && event.getSource().getEntity() instanceof LivingEntity) {

					for (int counter = 0; counter <= 32; counter++) {
						if (SuperpositionHandler.validTeleportRandomly(player, player.level(), (int) EyeOfNebula.dodgeRange)) {
							break;
						}
					}

					player.invulnerableTime = 20;
					event.setCanceled(true);
				}
			}

			if (!player.getAbilities().invulnerable && player.getEffect(MobEffects.FIRE_RESISTANCE) == null)
				if (SuperpositionHandler.hasCurio(player, EnigmaticItems.BLAZING_CORE) && !event.isCanceled() && event.getSource().is(DamageTypes.LAVA)) {
					TransientPlayerData data = TransientPlayerData.get(player);

					if (data.getFireImmunityTimer() < data.getFireImmunityTimerCap()) {
						if (data.getFireImmunityTimer() < (data.getFireImmunityTimerCap() - (data.getFireDiff()))) {
							event.setCanceled(true);
						}

						if (data.getFireImmunityTimer() == 0 && !player.level().isClientSide) {
							player.level().playSound(null, player.blockPosition(), SoundEvents.LAVA_EXTINGUISH, SoundSource.PLAYERS, 1.0F, 0.5F + (THEY_SEE_ME_ROLLIN.nextFloat() * 0.5F));
							EnigmaticNetwork.sendNear(player.getX(), player.getY(), player.getZ(), 32, player.level().dimension(), new PacketWitherParticles(player.getX(), player.getY(0.25D), player.getZ(), 8, false, 1));
						}

						data.setFireImmunityTimer(data.getFireImmunityTimer()+200);
					}
				}

		} else if (event.getSource().getDirectEntity() instanceof Player && event.getSource().is(DamageTypes.PLAYER_ATTACK)) {
			Player player = (Player) event.getSource().getDirectEntity();

			/*
			 * Handler for triggering Extradimensional Eye's effects when player left-clicks
			 * (or, more technically correct, directly attacks) the entity with the Eye in
			 * main hand.
			 */

			if (player.getMainHandItem() != null && player.getMainHandItem().getItem() == EnigmaticItems.EXTRADIMENSIONAL_EYE)
				if (ItemNBTHelper.verifyExistance(player.getMainHandItem(), "BoundDimension"))
					if (ItemNBTHelper.getString(player.getMainHandItem(), "BoundDimension", "minecraft:overworld").equals(event.getLivingEntity().level().dimension().location().toString())) {
						event.setCanceled(true);
						ItemStack stack = player.getMainHandItem();

						EnigmaticNetwork.sendNear(event.getLivingEntity().getX(), event.getLivingEntity().getY(), event.getLivingEntity().getZ(), 128, event.getLivingEntity().level().dimension(), new PacketPortalParticles(event.getLivingEntity().getX(), event.getLivingEntity().getY() + (event.getLivingEntity().getBbHeight() / 2), event.getLivingEntity().getZ(), 96, 1.5D, false));

						event.getLivingEntity().level().playSound(null, event.getLivingEntity().blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.0F, (float) (0.8F + (Math.random() * 0.2)));
						event.getLivingEntity().teleportTo(ItemNBTHelper.getDouble(stack, "BoundX", 0D), ItemNBTHelper.getDouble(stack, "BoundY", 0D), ItemNBTHelper.getDouble(stack, "BoundZ", 0D));
						event.getLivingEntity().level().playSound(null, event.getLivingEntity().blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.0F, (float) (0.8F + (Math.random() * 0.2)));

						EnigmaticNetwork.sendNear(event.getLivingEntity().getX(), event.getLivingEntity().getY(), event.getLivingEntity().getZ(), 128, event.getLivingEntity().level().dimension(), new PacketRecallParticles(event.getLivingEntity().getX(), event.getLivingEntity().getY() + (event.getLivingEntity().getBbHeight() / 2), event.getLivingEntity().getZ(), 48, false));

						if (!player.getAbilities().instabuild) {
							stack.shrink(1);
						}
					}

			float knockbackPower = 1F;

			if (player.getMainHandItem() != null && player.getMainHandItem().getItem() == EnigmaticItems.THE_TWIST && SuperpositionHandler.isTheCursedOne(player)) {
				knockbackPower += TheTwist.knockbackBonus.asModifier(false);
			} else if (player.getMainHandItem() != null && player.getMainHandItem().getItem() == EnigmaticItems.THE_INFINITUM && SuperpositionHandler.isTheWorthyOne(player)) {
				knockbackPower += TheInfinitum.knockbackBonus.asModifier(false);
			} else if (player.getMainHandItem() != null && player.getMainHandItem().is(EnigmaticItems.ENDER_SLAYER) && SuperpositionHandler.isTheCursedOne(player)) {
				if (EnigmaticItems.ENDER_SLAYER.isEndDweller(event.getLivingEntity())) {
					knockbackPower += EnderSlayer.endKnockbackBonus.asModifier(false);
				}
			}

			if (event.getLivingEntity() instanceof Player victim) {
				if (SuperpositionHandler.hasArchitectsFavor(player)
						&& !SuperpositionHandler.hasCurio(victim, EnigmaticItems.COSMIC_SCROLL)) {
					knockbackPower += CosmicScroll.unchosenKnockbackBonus.asModifier(false);
				}
			}

			if (knockbackPower > 1) {
				KNOCKBACK_THAT_BASTARD.put(event.getLivingEntity(), (event.getLivingEntity() instanceof Phantom ? (knockbackPower*1.5F) : knockbackPower));
			}
		}

		if (event.getLivingEntity() instanceof Animal animal && event.getSource().getEntity() instanceof Player player) {
			if (SuperpositionHandler.hasItem(player, EnigmaticItems.ANIMAL_GUIDEBOOK)) {
				if (EnigmaticItems.ANIMAL_GUIDEBOOK.isProtectedAnimal(animal)) {
					event.setCanceled(true);

					if (animal.getTarget() == player) {
						event.setCanceled(false);
					} else {
						for (WrappedGoal goal : animal.targetSelector.getAvailableGoals())
							if (goal.getGoal() instanceof TargetGoal targetGoal) {
								if (targetGoal.targetMob == player) {
									event.setCanceled(false);
								}
							}
					}

					Brain<?> brain = animal.getBrain();

					if (brain != null) {
						try {
							var memory = brain.hasMemoryValue(MemoryModuleType.ATTACK_TARGET)
									? brain.getMemory(MemoryModuleType.ATTACK_TARGET) : Optional.empty();
							if (memory.isPresent() && memory.get() == player) {
								event.setCanceled(false);
							}
						} catch (NullPointerException ex) {
							// I don't get why it happens here but it does lol
						}
					}
				}
			}
		}
	}

	@SubscribeEvent(priority = EventPriority.LOW)
	public void onEntityDamaged(LivingDamageEvent event) {
		if (event.getLivingEntity() instanceof ServerPlayer player) {
			LAST_HEALTH.put(player, player.getHealth());
		}

		if (event.getSource().getDirectEntity() instanceof Player && !event.getSource().getDirectEntity().level().isClientSide) {
			Player player = (Player) event.getSource().getDirectEntity();

			float lifesteal = 0;

			if (EnigmaticItems.ENIGMATIC_AMULET.hasColor(player, AmuletColor.BLACK)) {
				lifesteal += event.getAmount() * 0.1F;
			}

			if (SuperpositionHandler.hasCurio(player, EnigmaticItems.ELDRITCH_AMULET)) {
				if (SuperpositionHandler.isTheWorthyOne(player)) {
					lifesteal += event.getAmount() * 0.15F;
				}
			}

			if (player.getMainHandItem() != null && player.getMainHandItem().getItem() == EnigmaticItems.THE_INFINITUM) {
				if (SuperpositionHandler.isTheWorthyOne(player)) {
					lifesteal += event.getAmount() * 0.1F;
				}
			}

			if (player.getMainHandItem() != null && player.getMainHandItem().getItem() == EnigmaticItems.ELDRITCH_PAN) {
				if (SuperpositionHandler.isTheWorthyOne(player)) {
					lifesteal += (float) (event.getAmount() * EldritchPan.lifeSteal);
				}
			}

			if (player.hasEffect(EnigmaticEffects.GROWING_BLOODLUST)) {
				int amplifier = 1 + player.getEffect(EnigmaticEffects.GROWING_BLOODLUST).getAmplifier();
				lifesteal += (float) (event.getAmount()
						* (GrowingBloodlustEffect.lifestealBoost * amplifier));
			}

			if (lifesteal > 0) {
				player.heal(lifesteal);
			}

			float hungersteal = 0F;

			if (player.getMainHandItem() != null && player.getMainHandItem().getItem() == EnigmaticItems.ELDRITCH_PAN) {
				if (SuperpositionHandler.isTheWorthyOne(player)) {
					hungersteal += (float) EldritchPan.hungerSteal;
				}
			}

			if (hungersteal > 0) {
				boolean noHunger = SuperpositionHandler.cannotHunger(player);

				if (event.getLivingEntity() instanceof ServerPlayer victim) {
					FoodData victimFood = victim.getFoodData();
					FoodData attackerFood = player.getFoodData();

					int foodSteal = Math.min((int) Math.ceil(hungersteal), victimFood.getFoodLevel());
					float saturationSteal = Math.min(hungersteal / 5F, victimFood.getSaturationLevel());

					victimFood.setSaturation(victimFood.getSaturationLevel() - saturationSteal);
					victimFood.setFoodLevel(victimFood.getFoodLevel() - foodSteal);

					if (noHunger) {
						player.heal((float) foodSteal / 2);
					} else {
						attackerFood.eat(foodSteal, saturationSteal);
					}
				} else {
					if (noHunger) {
						player.heal(hungersteal / 2);
					} else {
						player.getFoodData().eat((int) Math.ceil(hungersteal), hungersteal / 5F);
					}
				}
			}
		}
	}

	@SubscribeEvent(priority = EventPriority.LOWEST)
        public void onEntityAttacked(PlayerAttackEntityEvent event) {
                Player player = event.getPlayer();
                if (!player.level().isClientSide) {
                        RegisteredMeleeAttack.registerAttack(player);
		}
	}

	@SubscribeEvent(priority = EventPriority.HIGHEST)
	public void onPlayerHurt(LivingHurtEvent event) {
		if (event.getLivingEntity() instanceof Player player && event.getAmount() > 0) {
			/*
			 * Handler for stripping away Blazing Strength.
			 */

			if (player.hasEffect(EnigmaticEffects.BLAZING_STRENGTH)) {
				player.removeEffect(EnigmaticEffects.BLAZING_STRENGTH);
			}
		}
	}

	@SubscribeEvent(priority = EventPriority.LOW)
	public void endEntityHurt(LivingHurtEvent event) {
		if (event.getLivingEntity() instanceof ServerPlayer player && event.getSource().getEntity() != null) {
			if (event.getAmount() > EnigmaticItems.THE_CUBE.getDamageLimit(player) && SuperpositionHandler.hasCurio(player, EnigmaticItems.THE_CUBE)) {
				event.setCanceled(true);
				player.level().playSound(null, player.blockPosition(), SoundEvents.ITEM_BREAK, SoundSource.PLAYERS, 1F, 1F);

				if (event.getSource().getDirectEntity() instanceof LivingEntity living) {
					Vector3 look = new Vector3(living.position()).subtract(new Vector3(player.position())).normalize();
					Vector3 dir = look.multiply(1D);

					etheriumConfig.knockBack(living, 1.0F, dir.x, dir.z);
				}
			}
		}
	}

	@SubscribeEvent
	public void onEntityHurt(LivingHurtEvent event) {
		if (event.getAmount() >= Float.MAX_VALUE)
			return;

		// TODO The priorities are messed up as fuck. We gotta do something about it.

		/*
		 * Ideally fixed numerical increases should come first, then percentage alterations,
		 * and the last in order - handlers that use the event for notification purpose, doing
		 * something other with it than altering damage dealt.
		 */

		if (event.getSource().getEntity() instanceof LivingEntity) {
			LivingEntity attacker = (LivingEntity) event.getSource().getEntity();
			Entity immediateSource = event.getSource().getDirectEntity();

			if (immediateSource instanceof ThrownTrident || immediateSource instanceof LivingEntity) {
				ItemStack mainhandStack = ItemStack.EMPTY;
				if (immediateSource instanceof ThrownTrident) {
						if (!((ThrownTrident) immediateSource).getPickupItemStackOrigin().isEmpty()) {
							mainhandStack = ((ThrownTrident) immediateSource).getPickupItemStackOrigin();
					}
				} else {
					if (((LivingEntity)immediateSource).getMainHandItem() != null) {
						mainhandStack = ((LivingEntity)immediateSource).getMainHandItem();
					}
				}

				int torrentLevel = 0;
				int wrathLevel = 0;

				if ((torrentLevel = EnigmaticEnchantmentHelper.getLevel(mainhandStack, EnigmaticEnchantments.TORRENT)) > 0) {
					event.setAmount(event.getAmount() + EnigmaticEnchantmentHelper.torrentBonus(event.getLivingEntity(), torrentLevel));
				}

				if ((wrathLevel = EnigmaticEnchantmentHelper.getLevel(mainhandStack, EnigmaticEnchantments.WRATH)) > 0) {
					event.setAmount(event.getAmount() + EnigmaticEnchantmentHelper.wrathBonus(wrathLevel));
				}
			}
		}

		if (event.getSource().getDirectEntity() instanceof Player && event.getSource().is(DamageTypes.PLAYER_ATTACK)) {
			Player player = (Player) event.getSource().getDirectEntity();

			/*
			 * Handler for applying Withering to victims of bearer of the Void Pearl.
			 */

			if (SuperpositionHandler.hasCurio(player, EnigmaticItems.VOID_PEARL)) {
				event.getLivingEntity().addEffect(new MobEffectInstance(MobEffects.WITHER, VoidPearl.witheringTime, VoidPearl.witheringLevel, false, true));
			}

			if (player instanceof ServerPlayer && SuperpositionHandler.isTheCursedOne(player)) {
				if (player.getMainHandItem().is(EnigmaticItems.ENDER_SLAYER)) {
					if (event.getLivingEntity() instanceof ServerPlayer targetPlayer) {
						targetPlayer.getCooldowns().addCooldown(Items.ENDER_PEARL, 400);
						targetPlayer.getCooldowns().addCooldown(EnigmaticItems.RECALL_POTION, 400);
						targetPlayer.getCooldowns().addCooldown(EnigmaticItems.TWISTED_MIRROR, 400);

						if (SuperpositionHandler.hasCurio(targetPlayer, EnigmaticItems.EYE_OF_NEBULA)
								|| SuperpositionHandler.hasCurio(targetPlayer, EnigmaticItems.THE_CUBE)) {
							SuperpositionHandler.setSpellstoneCooldown(targetPlayer, 400);
						}
					}

					if (event.getLivingEntity() instanceof EnderMan || event.getLivingEntity() instanceof Shulker) {EntityNBTHelper.get(event.getLivingEntity()).putInt("ELTeleportBlock", 400);
					}
				}
			}

			float bonusDamage = 0F;

			if (player.getMainHandItem() != null) {
				ItemStack mainhandStack = player.getMainHandItem();

				if (mainhandStack.is(EnigmaticItems.THE_TWIST)) {
					if (SuperpositionHandler.isTheCursedOne(player)) {
						if (EnigmaticConfigHandler.isBossOrPlayer(event.getLivingEntity())) {
							bonusDamage += event.getAmount() * TheTwist.bossDamageBonus.asModifier(false);
						}
					} else {
						event.setCanceled(true);
					}
				} else if (mainhandStack.is(EnigmaticItems.THE_INFINITUM)) {
					if (SuperpositionHandler.isTheWorthyOne(player)) {
						if (EnigmaticConfigHandler.isBossOrPlayer(event.getLivingEntity())) {
							//event.setAmount(10000000);
							bonusDamage += event.getAmount() * TheInfinitum.bossDamageBonus.asModifier(false);
						}
					} else {
						event.setCanceled(true);

						player.addEffect(new MobEffectInstance(MobEffects.WITHER,            160, 3, false, true));
						player.addEffect(new MobEffectInstance(MobEffects.CONFUSION,         500, 3, false, true));
						player.addEffect(new MobEffectInstance(MobEffects.WEAKNESS,          300, 3, false, true));
						player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 300, 3, false, true));
						player.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN,      300, 3, false, true));
						player.addEffect(new MobEffectInstance(MobEffects.BLINDNESS,         100, 3, false, true));
					}
				} else if (mainhandStack.is(EnigmaticItems.ELDRITCH_PAN)) {
					if (!SuperpositionHandler.isTheWorthyOne(player)) {
						event.setCanceled(true);
					}
				} else if (mainhandStack.is(EnigmaticItems.ENDER_SLAYER)) {
					if (SuperpositionHandler.isTheCursedOne(player)) {
						if (EnigmaticItems.ENDER_SLAYER.isEndDweller(event.getLivingEntity())) {
							if (player.level().dimension().equals(Level.END)) {
								if (event.getLivingEntity() instanceof EnderMan
										&& RegisteredMeleeAttack.getRegisteredAttackStregth(player) >= 1F) {
									event.setAmount((event.getAmount() + 100F) * 10F);
								}EntityNBTHelper.get(event.getLivingEntity()).putBoolean("EnderSlayerVictim", true);
							}

							bonusDamage += event.getAmount() * EnderSlayer.endDamageBonus.asModifier(false);
						}
					} else {
						event.setCanceled(true);
					}
				}

				event.setAmount(event.getAmount() + bonusDamage);

				int slayerLevel = 0;
				if ((slayerLevel = EnigmaticEnchantmentHelper.getLevel(mainhandStack, EnigmaticEnchantments.SLAYER)) > 0) {
					event.setAmount(event.getAmount() + EnigmaticEnchantmentHelper.slayerBonus(player, event.getLivingEntity(), slayerLevel));

					if (event.getLivingEntity() instanceof Monster) {
						int i = 20 + player.getRandom().nextInt(10 * slayerLevel);
						event.getLivingEntity().addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, i, 3));
					}
				}

				if (EnigmaticEnchantmentHelper.hasNemesisCurseEnchantment(mainhandStack)) {
					float supposedDamage = event.getAmount()*0.35F;

					player.hurt(player.damageSources().source(EnigmaticDamageTypes.NEMESIS_CURSE, event.getLivingEntity()), supposedDamage);
				}
			} else {
				event.setAmount(event.getAmount() + bonusDamage);
			}
		}

		if (event.getLivingEntity() instanceof Player) {
			Player player = (Player) event.getLivingEntity();

			/*
			 * Handler for resistance lists.
			 */

			List<ItemStack> advancedCurios = SuperpositionHandler.getAdvancedCurios(player);
			if (advancedCurios.size() > 0) {
				for (ItemStack advancedCurioStack : advancedCurios) {
					ItemSpellstoneCurio advancedCurio = (ItemSpellstoneCurio) advancedCurioStack.getItem();
					Mob trueSource = event.getSource().getEntity() instanceof Mob ? (Mob)event.getSource().getEntity() : null;

					if ((event.getSource().is(DamageTypes.EXPLOSION) || event.getSource().is(DamageTypes.PLAYER_EXPLOSION)) && advancedCurio == EnigmaticItems.GOLEM_HEART && SuperpositionHandler.hasAnyArmor(player)) {
						continue;
						} else if (advancedCurio == EnigmaticItems.BLAZING_CORE && trueSource != null
								&& (trueSource.getType().is(net.minecraft.tags.EntityTypeTags.SENSITIVE_TO_IMPALING)
										|| trueSource instanceof Drowned)) {
						event.setAmount(event.getAmount() * 2F);
					} else if (advancedCurio == EnigmaticItems.EYE_OF_NEBULA && player.isInWater()) {
						event.setAmount(event.getAmount() * 2F);
						} else if (advancedCurio == EnigmaticItems.OCEAN_STONE && trueSource != null
								&& (trueSource.getType().is(net.minecraft.tags.EntityTypeTags.SENSITIVE_TO_IMPALING)
										|| trueSource instanceof Drowned)) {
						event.setAmount(event.getAmount() * OceanStone.underwaterCreaturesResistance.asModifierInverted());
					}

					for (var type : advancedCurio.resistanceList.keySet()) {
						if (event.getSource().is(type)) {
							event.setAmount(event.getAmount() * advancedCurio.resistanceList.get(event.getSource().typeHolder().unwrapKey().get()).get());
							break;
						}
					}
				}
			}

			if (event.getSource().is(DamageTypes.FALL)) {
				if (EnigmaticItems.ENIGMATIC_AMULET.hasColor(player, AmuletColor.MAGENTA)) {
					event.setAmount(event.getAmount() - 2.0f);
				}
			}

			/*
			 * Handler for damaging feedback of Blazing Core.
			 */

			if (SuperpositionHandler.hasCurio(player, EnigmaticItems.BLAZING_CORE)) {
				if (event.getSource().getEntity() instanceof LivingEntity && EnigmaticItems.BLAZING_CORE.nemesisList.stream().anyMatch(event.getSource()::is)) {
					LivingEntity attacker = (LivingEntity) event.getSource().getEntity();
					if (!attacker.fireImmune()) {
						attacker.hurt(attacker.damageSources().source(DamageTypes.ON_FIRE, player), (float) BlazingCore.damageFeedback);
					attacker.igniteForSeconds(BlazingCore.ignitionFeedback);
					}
				}

			}

			if (SuperpositionHandler.hasCurio(player, EnigmaticItems.BERSERK_CHARM)) {
				event.setAmount(event.getAmount() * (1.0F - (SuperpositionHandler.getMissingHealthPool(player)*(float)BerserkEmblem.damageResistance)));
			}

			/*
			 * Handler for doubling damage on bearers of Ring of the Seven Curses.
			 */

			if (SuperpositionHandler.hasCurio(player, EnigmaticItems.CURSED_RING)) {
				event.setAmount(event.getAmount()*CursedRing.painMultiplier.asModifier());
			}

			/*
			 * Handler for increasing damage on users of Bulwark of Blazing Pride.
			 */
			if (event.getSource().getEntity() != null) {
				if (player.getUseItem().getItem() instanceof InfernalShield && ((IProperShieldUser) player).isActuallyReallyBlocking()) {
					Vec3 sourcePos = event.getSource().getSourcePosition();
					if (sourcePos != null) {
						Vec3 lookVec = player.getViewVector(1.0F);
						Vec3 sourceToSelf = sourcePos.vectorTo(player.position()).normalize();
						sourceToSelf = new Vec3(sourceToSelf.x, 0.0D, sourceToSelf.z);
						if (!(sourceToSelf.dot(lookVec) < 0.0D)) {
							event.setAmount(event.getAmount() * 1.5F);
						}
					}
				}
			}
		} else if (event.getLivingEntity() instanceof Monster || event.getLivingEntity() instanceof EnderDragon) {
			Mob mob = (Mob) event.getLivingEntity();

			if (event.getSource().getEntity() instanceof Player) {
				Player player = (Player) event.getSource().getEntity();

				if (mob instanceof EnderDragon && player instanceof ServerPlayer splayer) {
					Quote.POOR_CREATURE.playOnceIfUnlocked(splayer, 60);
				}

				/*
				 * Handler for damage bonuses of Charm of Monster Slayer.
				 */

				if (SuperpositionHandler.hasCurio(player, EnigmaticItems.MONSTER_CHARM)) {
					if (mob.isInvertedHealAndHarm()) {
						event.setAmount(event.getAmount() * MonsterCharm.undeadDamageBonus.asModifier(true));
					} else if (mob.isAggressive() || mob instanceof Creeper) {

						if (mob instanceof EnderMan || mob instanceof ZombifiedPiglin || mob instanceof Blaze || mob instanceof Guardian || mob instanceof ElderGuardian || !mob.canChangeDimensions(mob.level(), mob.level().getServer().overworld())) {
							// NO-OP
						} else {
							event.setAmount(event.getAmount() * MonsterCharm.hostileDamageBonus.asModifier(true));
						}

					}
				}

				/*
				 * Handler for damage debuff of Ring of the Seven Curses.
				 */

				if (SuperpositionHandler.isTheCursedOne(player)) {
					boolean bypass = false;

					if (event.getSource().getDirectEntity() == player)
						if (player.getMainHandItem().getItem() == EnigmaticItems.THE_TWIST
								|| player.getMainHandItem().getItem() == EnigmaticItems.THE_INFINITUM
								|| player.getMainHandItem().getItem() == EnigmaticItems.ELDRITCH_PAN) {
							// Don't do worthiness check since event is gonna be canceled for non-worthy already
							bypass = true;
						}

					if (!bypass) {
						event.setAmount(event.getAmount() * CursedRing.monsterDamageDebuff.asModifierInverted());
					}
				}
			}
		}

		if (event.getSource().getEntity() instanceof Player player) {
			Entity immediateSource = event.getSource().getDirectEntity();

			float damageBoost = 0F;

			if (SuperpositionHandler.hasCurio(player, EnigmaticItems.BERSERK_CHARM)) {
				damageBoost += event.getAmount()*(SuperpositionHandler.getMissingHealthPool(player)*(float)BerserkEmblem.attackDamage);
			}

			if (SuperpositionHandler.hasCurio(player, EnigmaticItems.CURSED_SCROLL)) {
				damageBoost += event.getAmount()*(CursedScroll.damageBoost.asModifier()*SuperpositionHandler.getCurseAmount(player));
			}

			event.setAmount(event.getAmount()+damageBoost);

			if (SuperpositionHandler.hasCurio(player, EnigmaticItems.EYE_OF_NEBULA)) {
				if (SuperpositionHandler.isMagic(event.getSource())) {
					event.setAmount(event.getAmount() * EyeOfNebula.magicBoost.asModifier(true));
				}
			}

			if (TransientPlayerData.get(player).hasEyeOfNebulaPower()) {
				event.setAmount(event.getAmount() * EyeOfNebula.attackEmpower.asModifier(true));
				TransientPlayerData.get(player).setEyeOfNebulaPower(false);
			}
		}

		if (event.getLivingEntity() instanceof TamableAnimal) {
			TamableAnimal pet = (TamableAnimal) event.getLivingEntity();

			if (pet.isTame()) {
				LivingEntity owner = pet.getOwner();

				if (owner instanceof Player && SuperpositionHandler.hasItem((Player)owner, EnigmaticItems.HUNTER_GUIDEBOOK)) {
					if (owner.level() == pet.level() && owner.distanceTo(pet) <= HunterGuidebook.effectiveDistance) {
						event.setCanceled(true);
						owner.hurt(event.getSource(), SuperpositionHandler.hasItem((Player)owner, EnigmaticItems.ANIMAL_GUIDEBOOK) ? (event.getAmount()*HunterGuidebook.synergyDamageReduction.asModifierInverted()) : event.getAmount());
					}
				}
			}
		}

		if (event.getLivingEntity() instanceof ServerPlayer player && event.getSource().getDirectEntity() instanceof LivingEntity living) {
			if (SuperpositionHandler.hasCurio(player, EnigmaticItems.THE_CUBE)) {
				if (event.getAmount() <= EnigmaticItems.THE_CUBE.getDamageLimit(player) && THEY_SEE_ME_ROLLIN.nextDouble() <= 0.35) {
					event.setCanceled(true);
					living.hurt(event.getSource(), event.getAmount());
					player.level().playSound(null, player.blockPosition(), EnigmaticSounds.SWORD_HIT_REJECT, SoundSource.PLAYERS, 1F, 1F);
				} else {
					EnigmaticItems.THE_CUBE.applyRandomEffect(living, false);
				}
			}
		}
	}

	@SubscribeEvent(priority = EventPriority.LOWEST)
	public void onLivingHurtFinal(LivingHurtEvent event) {
		if (event.getLivingEntity() instanceof ServerPlayer player && event.getSource().getEntity() != null) {
			int sorrowLevel = 0;

			for (ItemStack armor : player.getInventory().armor) {
				sorrowLevel += EnigmaticEnchantmentHelper.getLevel(armor, EnigmaticEnchantments.SORROW);
			}

			for (int i = 0; i < sorrowLevel; i++) {
				EnigmaticEnchantmentHelper.sorrowDebuff(player, event.getAmount());
			}
		}
	}

	@SubscribeEvent
        public void playerClone(PlayerCloneEvent event) {
                Player newPlayer = event.getReplacement();
                Player oldPlayer = event.getOriginal();

                if (event.wasDeath() && newPlayer instanceof ServerPlayer && oldPlayer instanceof ServerPlayer) {
			var oldCounter = IPlaytimeCounter.get(oldPlayer);
			var newCounter = IPlaytimeCounter.get(newPlayer);
			newCounter.deserializeNBT(oldCounter.serializeNBT());

			if (!EnigmaticItems.ELDRITCH_AMULET.reclaimInventory((ServerPlayer) oldPlayer, (ServerPlayer) newPlayer)) {
				for (int i = 0; i < 4; i++) {
					Tag tag = SuperpositionHandler.getPersistentTag(oldPlayer, "EternallyBoundArmor" + i, null);

					if (tag instanceof CompoundTag armor) {
						ItemStack stack = ItemStack.parseOptional(newPlayer.registryAccess(), armor);
						newPlayer.getInventory().armor.set(i, stack);
					}

					SuperpositionHandler.removePersistentTag(newPlayer, "EternallyBoundArmor" + i);
				}
			}
		}

		/*
		 * Handler for destroying three random items in player's inventory on death,
		 * granted they bear Ring of the Seven Curses.
		 */

		/*
		if (SuperpositionHandler.hasCurio(player, EnigmaticLegacy.cursedRing) & !player.world.isRemote) {
			List<ItemStack> bigInventoryList = new ArrayList<>();

			for (int i = 0; i < 3; i++) {
				NonNullList<ItemStack> inventoryList = null;

				if (i == 0) {
					inventoryList = player.getInventory().mainInventory;
				}
				if (i == 1) {
					//inventoryList = player.getInventory().armorInventory;
				}
				if (i == 2) {
					//inventoryList = player.getInventory().offHandInventory;
				}

				if (inventoryList != null) {
					inventoryList.forEach(stack -> {
						if (!stack.isEmpty() && !EnigmaticLegacy.cursedRing.isItemDeathPersistent(stack) && stack != player.getHeldItemMainhand()) {
							bigInventoryList.add(stack);
						}
					});
				}
			}

		 *
		CuriosApi.getCuriosInventory(player).map(handler -> handler.getEquippedCurios()).ifPresent(handler -> {
				for (int index = 0; index < handler.getSlots(); index++) {
					if (handler.getStackInSlot(index) != null && !handler.getStackInSlot(index).isEmpty() && !EnigmaticLegacy.cursedRing.isItemDeathPersistent(handler.getStackInSlot(index))) {
						bigInventoryList.add(handler.getStackInSlot(index));
					}
				}
			});
		 *

			bigInventoryList.forEach(stack -> {
				System.out.println(stack);
			});

			final int itemsToDestroy = bigInventoryList.size() >= 3 ? 3 : bigInventoryList.size();
			List<Integer> rolledIndexes = new ArrayList<>();

			for (int i = 0; i < itemsToDestroy; i++) {
				int randomIndex = EnigmaticEventHandler.theySeeMeRollin.nextInt(itemsToDestroy);

				while (rolledIndexes.contains(randomIndex)) {
					EnigmaticEventHandler.theySeeMeRollin.nextInt(itemsToDestroy);
				}

				rolledIndexes.add(randomIndex);
				bigInventoryList.get(randomIndex).setCount(0);
			}
		}

		 */

		EnigmaticItems.SOUL_CRYSTAL.updatePlayerSoulMap(newPlayer);
	}

	@SubscribeEvent
	public void entityJoinWorld(EntityJoinLevelEvent event) {
		Entity entity = event.getEntity();

		if (entity instanceof ServerPlayer joinedPlayer) {
			EnigmaticItems.SOUL_CRYSTAL.updatePlayerSoulMap(joinedPlayer);
			TransientPlayerData joinedData = TransientPlayerData.get(joinedPlayer);

			EnigmaticServer.get().getPlayerList().getPlayers().forEach(serverPlayer -> {
				if (serverPlayer != joinedPlayer) {
					joinedData.syncToPlayer(serverPlayer);
					TransientPlayerData.get(serverPlayer).syncToPlayer(joinedPlayer);
				}
			});

			SCHEDULED_DATA_SYNC.add(joinedPlayer);
		}

		if (entity instanceof PathfinderMob mob
				&& entity.getType().is(net.minecraft.tags.EntityTypeTags.SENSITIVE_TO_BANE_OF_ARTHROPODS)) {
			mob.goalSelector.addGoal(3, new AvoidEntityGoal<>((PathfinderMob)entity, Player.class,
					(targetEntity) -> targetEntity instanceof Player &&
					SuperpositionHandler.hasAntiInsectAcknowledgement((Player)targetEntity),
					6, 1, 1.3, EntitySelector.NO_CREATIVE_OR_SPECTATOR::test));
		}

		if (entity instanceof Piglin) {
			// NO-OP
		}

	}

	@SubscribeEvent(priority = EventPriority.LOWEST)
	public void onExperienceDrop(LivingExperienceDropEvent event) {
		Player player = event.getAttackingPlayer();

		int bonusExp = 0;

		if (event.getLivingEntity() instanceof ServerPlayer) {
			if (this.hadEnigmaticAmulet((Player) event.getLivingEntity()) && !event.getLivingEntity().level().getGameRules().getBoolean(GameRules.RULE_KEEPINVENTORY)) {
				event.setCanceled(true);
			}
		} else if (event.getLivingEntity() instanceof Monster) {
			if (player != null && SuperpositionHandler.hasCurio(player, EnigmaticItems.MONSTER_CHARM)) {
				bonusExp += (int) (event.getOriginalExperience()
						* (EnigmaticItems.MONSTER_CHARM.bonusXPModifier-1.0F));
			}
		}

		if (player != null && SuperpositionHandler.hasCurio(player, EnigmaticItems.CURSED_RING)) {
			bonusExp += (int) (event.getOriginalExperience()
					* CursedRing.experienceBonus.asMultiplier());
		}

		event.setDroppedExperience(event.getDroppedExperience() + bonusExp);

		if (event.getLivingEntity() instanceof EnderDragon) {

		}
	}

	@SubscribeEvent(priority = EventPriority.NORMAL)
	public void onLivingDrops(LivingDropsEvent event) {
		/*
		 * Beheading handler for Axe of Executioner.
		 */

		if (event.getEntity().getClass() == Skeleton.class && event.isRecentlyHit() && event.getSource().getEntity() != null && event.getSource().getEntity() instanceof Player) {
			ItemStack weap = ((Player) event.getSource().getEntity()).getMainHandItem();
			if (weap != null && weap.getItem() == EnigmaticItems.FORBIDDEN_AXE && !SuperpositionHandler.ifDroplistContainsItem(event.getDrops(), Items.SKELETON_SKULL) && this.theySeeMeRollin(event.getLootingLevel())) {
				this.addDrop(event, new ItemStack(Items.SKELETON_SKULL, 1));

				if (event.getSource().getEntity() instanceof ServerPlayer) {
					BeheadingTrigger.INSTANCE.trigger((ServerPlayer) event.getSource().getEntity());
				}
			}
		} else if (event.getEntity().getClass() == WitherSkeleton.class && event.isRecentlyHit() && event.getSource().getEntity() != null && event.getSource().getEntity() instanceof Player) {
			ItemStack weap = ((Player) event.getSource().getEntity()).getMainHandItem();
			if (weap != null && weap.getItem() == EnigmaticItems.FORBIDDEN_AXE) {

				if (!SuperpositionHandler.ifDroplistContainsItem(event.getDrops(), Items.WITHER_SKELETON_SKULL) && this.theySeeMeRollin(event.getLootingLevel())) {
					this.addDrop(event, new ItemStack(Items.WITHER_SKELETON_SKULL, 1));
				}

				if (event.getSource().getEntity() instanceof ServerPlayer && SuperpositionHandler.ifDroplistContainsItem(event.getDrops(), Items.WITHER_SKELETON_SKULL)) {
					BeheadingTrigger.INSTANCE.trigger((ServerPlayer) event.getSource().getEntity());
				}
			}
		} else if (event.getEntity().getClass() == Zombie.class && event.isRecentlyHit() && event.getSource().getEntity() != null && event.getSource().getEntity() instanceof Player) {
			ItemStack weap = ((Player) event.getSource().getEntity()).getMainHandItem();
			if (weap != null && weap.getItem() == EnigmaticItems.FORBIDDEN_AXE && !SuperpositionHandler.ifDroplistContainsItem(event.getDrops(), Items.ZOMBIE_HEAD) && this.theySeeMeRollin(event.getLootingLevel())) {
				this.addDrop(event, new ItemStack(Items.ZOMBIE_HEAD, 1));

				if (event.getSource().getEntity() instanceof ServerPlayer) {
					BeheadingTrigger.INSTANCE.trigger((ServerPlayer) event.getSource().getEntity());
				}
			}
		} else if (event.getEntity().getClass() == Creeper.class && event.isRecentlyHit() && event.getSource().getEntity() != null && event.getSource().getEntity() instanceof Player) {
			ItemStack weap = ((Player) event.getSource().getEntity()).getMainHandItem();
			if (weap != null && weap.getItem() == EnigmaticItems.FORBIDDEN_AXE && !SuperpositionHandler.ifDroplistContainsItem(event.getDrops(), Items.CREEPER_HEAD) && this.theySeeMeRollin(event.getLootingLevel())) {
				this.addDrop(event, new ItemStack(Items.CREEPER_HEAD, 1));

				if (event.getSource().getEntity() instanceof ServerPlayer) {
					BeheadingTrigger.INSTANCE.trigger((ServerPlayer) event.getSource().getEntity());
				}
			}
		} else if (event.getEntity().getClass() == EnderDragon.class && event.isRecentlyHit() && event.getSource().getEntity() != null && event.getSource().getEntity() instanceof Player) {
			ItemStack weap = ((Player) event.getSource().getEntity()).getMainHandItem();
			if (weap != null && weap.getItem() == EnigmaticItems.FORBIDDEN_AXE && !SuperpositionHandler.ifDroplistContainsItem(event.getDrops(), Items.DRAGON_HEAD) && this.theySeeMeRollin(event.getLootingLevel())) {
				this.addDrop(event, new ItemStack(Items.DRAGON_HEAD, 1));

				if (event.getSource().getEntity() instanceof ServerPlayer) {
					BeheadingTrigger.INSTANCE.trigger((ServerPlayer) event.getSource().getEntity());
				}
			}
		}

		if (event.isRecentlyHit() && event.getSource() != null && event.getSource().getEntity() instanceof Player && SuperpositionHandler.isTheCursedOne((Player) event.getSource().getEntity())) {
			Player player = (Player) event.getSource().getEntity();
			LivingEntity killed = event.getEntity();

			if (SuperpositionHandler.hasCurio(player, EnigmaticItems.AVARICE_SCROLL)) {
				this.addDropWithChance(event, new ItemStack(Items.EMERALD, 1), AvariceScroll.emeraldChance);
			}

			if (killed instanceof EnderDragon) {
				if (SuperpositionHandler.isTheWorthyOne(player)) {
					int heartsGained = SuperpositionHandler.getPersistentInteger(player, "AbyssalHeartsGained", 0);

					if (heartsGained < 5) { // Only as many as there are unique items from them, +1
						((IAbyssalHeartBearer) killed).dropAbyssalHeart(player);
					}
				}
			}

			if (!CursedRing.enableSpecialDrops)
				return;

			if (killed.getClass() == Shulker.class) {
				this.addDropWithChance(event, new ItemStack(EnigmaticItems.ASTRAL_DUST, 1), 20);
			} else if (killed.getClass() == Skeleton.class || killed.getClass() == Stray.class) {
				this.addDrop(event, this.getRandomSizeStack(Items.ARROW, 3, 15));
			} else if (killed.getClass() == Zombie.class || killed.getClass() == Husk.class) {
				this.addDropWithChance(event, this.getRandomSizeStack(Items.SLIME_BALL, 1, 3), 25);
			} else if (killed.getClass() == Spider.class || killed.getClass() == CaveSpider.class) {
				this.addDrop(event, this.getRandomSizeStack(Items.STRING, 2, 12));
			} else if (killed.getClass() == Guardian.class) {
				this.addDropWithChance(event, new ItemStack(Items.NAUTILUS_SHELL, 1), 15);
				this.addDrop(event, this.getRandomSizeStack(Items.PRISMARINE_CRYSTALS, 2, 5));
			} else if (killed instanceof ElderGuardian) {
				this.addDrop(event, this.getRandomSizeStack(Items.PRISMARINE_CRYSTALS, 4, 16));
				this.addDrop(event, this.getRandomSizeStack(Items.PRISMARINE_SHARD, 7, 28));
				this.addOneOf(event,
						new ItemStack(EnigmaticItems.GUARDIAN_HEART, 1),
						new ItemStack(Items.HEART_OF_THE_SEA, 1),
						new ItemStack(Items.ENCHANTED_GOLDEN_APPLE, 1),
						new ItemStack(Items.ENDER_EYE, 1),
						EnchantmentHelper.enchantItem(killed.getRandom(), new ItemStack(Items.TRIDENT, 1),
								25 + THEY_SEE_ME_ROLLIN.nextInt(15),
								killed.level().registryAccess()
										.lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT)
										.listElements()
										.map(holder -> (net.minecraft.core.Holder<net.minecraft.world.item.enchantment.Enchantment>) holder)));
			} else if (killed.getClass() == EnderMan.class) {
				this.addDropWithChance(event, this.getRandomSizeStack(Items.ENDER_EYE, 1, 2), 40);
			} else if (killed.getClass() == Blaze.class) {
				this.addDrop(event, this.getRandomSizeStack(Items.BLAZE_POWDER, 0, 5));
				//this.addDropWithChance(event, new ItemStack(EnigmaticLegacy.livingFlame, 1), 15);
			} else if (killed.getClass() == ZombifiedPiglin.class) {
				this.addDropWithChance(event, this.getRandomSizeStack(Items.GOLD_INGOT, 1, 3), 40);
				this.addDropWithChance(event, this.getRandomSizeStack(Items.GLOWSTONE_DUST, 1, 7), 30);
			} else if (killed.getClass() == Witch.class) {
				this.addDropWithChance(event, new ItemStack(Items.GHAST_TEAR, 1), 30);
				this.addDropWithChance(event, this.getRandomSizeStack(Items.PHANTOM_MEMBRANE, 1, 3), 50);
			} else if (killed.getClass() == Pillager.class || killed.getClass() == Vindicator.class) {
				this.addDrop(event, this.getRandomSizeStack(Items.EMERALD, 0, 4));
			} else if (killed.getClass() == Villager.class) {
				this.addDrop(event, this.getRandomSizeStack(Items.EMERALD, 2, 6));
			} else if (killed.getClass() == Creeper.class) {
				this.addDrop(event, this.getRandomSizeStack(Items.GUNPOWDER, 4, 12));
			} else if (killed.getClass() == PiglinBrute.class) {
				this.addDropWithChance(event, new ItemStack(Items.NETHERITE_SCRAP, 1), 20);
			} else if (killed.getClass() == Evoker.class) {
				this.addDrop(event, new ItemStack(Items.TOTEM_OF_UNDYING, 1));
				this.addDrop(event, this.getRandomSizeStack(Items.EMERALD, 5, 20));
				this.addDropWithChance(event, new ItemStack(Items.ENCHANTED_GOLDEN_APPLE, 1), 10);
				this.addDropWithChance(event, this.getRandomSizeStack(Items.ENDER_PEARL, 1, 3), 30);
				this.addDropWithChance(event, this.getRandomSizeStack(Items.BLAZE_ROD, 2, 4), 30);
				this.addDropWithChance(event, this.getRandomSizeStack(Items.EXPERIENCE_BOTTLE, 4, 10), 50);
			} else if (killed.getClass() == WitherSkeleton.class) {
				this.addDrop(event, this.getRandomSizeStack(Items.BLAZE_POWDER, 0, 3));
				this.addDropWithChance(event, new ItemStack(Items.GHAST_TEAR, 1), 20);
				this.addDropWithChance(event, new ItemStack(Items.NETHERITE_SCRAP, 1), 7);
			} else if (killed.getClass() == Ghast.class) {
				this.addDrop(event, this.getRandomSizeStack(Items.PHANTOM_MEMBRANE, 1, 4));
			} else if (killed.getClass() == Drowned.class) {
				this.addDropWithChance(event, this.getRandomSizeStack(Items.LAPIS_LAZULI, 1, 3), 30);
			} else if (killed.getClass() == Vex.class) {
				this.addDrop(event, this.getRandomSizeStack(Items.GLOWSTONE_DUST, 0, 2));
				this.addDropWithChance(event, new ItemStack(Items.PHANTOM_MEMBRANE, 1), 30);
			} else if (killed.getClass() == Phantom.class) {
				// NO-OP
			} else if (killed.getClass() == Piglin.class) {
				this.addDropWithChance(event, this.getRandomSizeStack(Items.GOLD_INGOT, 2, 4), 50);
			} else if (killed.getClass() == Ravager.class) {
				this.addDrop(event, this.getRandomSizeStack(Items.EMERALD, 3, 10));
				this.addDrop(event, this.getRandomSizeStack(Items.LEATHER, 2, 7));
				this.addDropWithChance(event, this.getRandomSizeStack(Items.DIAMOND, 0, 4), 50);
			} else if (killed.getClass() == Silverfish.class) {
				// NO-OP
			} else if (killed.getClass() == MagmaCube.class) {
				this.addDropWithChance(event, new ItemStack(Items.BLAZE_POWDER, 1), 50);
			} else if (killed.getClass() == Chicken.class) {
				this.addDropWithChance(event, new ItemStack(Items.EGG, 1), 50);
			} else if (killed instanceof WitherBoss) {
				this.addDrop(event, this.getRandomSizeStack(EnigmaticItems.EVIL_ESSENCE, 1, 4));
			}
		}
	}

	@SubscribeEvent(priority = EventPriority.LOWEST)
	public void onLivingDropsLowest(LivingDropsEvent event) {
		Level level = event.getEntity().level();

		/*
		 * Eldritch Pan cooking logic.
		 */

        if (event.getSource().getDirectEntity() instanceof ServerPlayer player)
            if (SuperpositionHandler.isTheWorthyOne(player))
                if (GeminiItems.isHolding(player, EnigmaticItems.ELDRITCH_PAN))
                    for (ItemEntity drop : new ArrayList<>(event.getDrops())) {
                        ItemStack stack = drop.getItem();
						Optional<net.minecraft.world.item.crafting.RecipeHolder<SmeltingRecipe>> optional = level.getRecipeManager().getRecipeFor(
								RecipeType.SMELTING, new net.minecraft.world.item.crafting.SingleRecipeInput(stack), level);

                        optional.ifPresent(recipe -> {
							ItemStack result = recipe.value().getResultItem(level.registryAccess());

                            if (!result.isEmpty()) {
                                ItemStack cooked = result.copyWithCount(stack.getCount() * result.getCount());

                                event.getDrops().remove(drop);
                                this.addDrop(event, cooked);
                            }
                        });
                    }

		/*
		 * Escape Scroll logic.
		 */

		if (event.getEntity() instanceof ServerPlayer player) {
			CompoundTag deathLocation = new CompoundTag();
			deathLocation.putDouble("x", player.getX());
			deathLocation.putDouble("y", player.getY());
			deathLocation.putDouble("z", player.getZ());
			deathLocation.putString("dimension", player.level().dimension().location().toString());

			SuperpositionHandler.setPersistentTag(player, "LastDeathLocation", deathLocation);

			boolean droppedCrystal = false;
			boolean hadEscapeScroll = this.hadEscapeScroll(player);

			DimensionalPosition dimPoint = hadEscapeScroll ? SuperpositionHandler.getRespawnPoint(player) : new DimensionalPosition(player.getX(), player.getY(), player.getZ(), player.level());

			if (hadEscapeScroll) {
				BlockPos respawnPos = player.getRespawnPosition();
				ServerLevel respawnLevel = EnigmaticServer.get().getLevel(player.getRespawnDimension());
				boolean isEndAnchor = false;

				if (respawnLevel.getBlockState(respawnPos).is(EnigmaticBlocks.END_ANCHOR)) {
					dimPoint = new DimensionalPosition(respawnPos.getX() + 0.5, respawnPos.getY() + 1.5,
							respawnPos.getZ() + 0.5, respawnLevel);
					isEndAnchor = true;
				}

				player.level().playSound(null, player.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.0F, (float) (0.8F + (Math.random() * 0.2)));
				EnigmaticNetwork.sendNear(player.getX(), player.getY(), player.getZ(), 128, player.level().dimension(), new PacketPortalParticles(player.getX(), player.getY() + (player.getBbHeight() / 2), player.getZ(), 100, 1.25F, false));

				for (ItemEntity dropIt : event.getDrops()) {
					ItemEntity alternativeDrop = new ItemEntity(dimPoint.world, dimPoint.posX, dimPoint.posY, dimPoint.posZ, dropIt.getItem());
					alternativeDrop.teleportTo(dimPoint.posX, dimPoint.posY, dimPoint.posZ);

					if (!isEndAnchor) {
						alternativeDrop.setDeltaMovement(THEY_SEE_ME_ROLLIN.nextDouble()-0.5, THEY_SEE_ME_ROLLIN.nextDouble()-0.5, THEY_SEE_ME_ROLLIN.nextDouble()-0.5);
					} else {
						alternativeDrop.setDeltaMovement(0, 0, 0);
					}

					dimPoint.world.addFreshEntity(alternativeDrop);
					dropIt.setItem(ItemStack.EMPTY);
				}

				event.getDrops().clear();

				final DimensionalPosition dimPointFinal = dimPoint;

				dimPoint.world.playSound(null, BlockPos.containing(dimPoint.posX, dimPoint.posY, dimPoint.posZ), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.0F, (float) (0.8F + (Math.random() * 0.2)));
				EnigmaticNetwork.sendNear(dimPointFinal.posX, dimPointFinal.posY, dimPointFinal.posZ, 128, dimPointFinal.world.dimension(), new PacketRecallParticles(dimPoint.posX, dimPoint.posY, dimPoint.posZ, 48, false));
			}

			if (this.hadEnigmaticAmulet(player) && !event.getDrops().isEmpty() && EnigmaticItems.ENIGMATIC_AMULET.isVesselEnabled()) {
				ItemStack soulCrystal = SuperpositionHandler.canDropSoulCrystal(player, this.hadCursedRing(player)) ? EnigmaticItems.SOUL_CRYSTAL.createCrystalFrom(player) : null;
				ItemStack storageCrystal = EnigmaticItems.STORAGE_CRYSTAL.storeDropsOnCrystal(event.getDrops(), player, soulCrystal);
				PermanentItemEntity droppedStorageCrystal = new PermanentItemEntity(dimPoint.world, dimPoint.getPosX(), dimPoint.getPosY() + 1.5, dimPoint.getPosZ(), storageCrystal);
				droppedStorageCrystal.setOwnerId(player.getUUID());
				dimPoint.world.addFreshEntity(droppedStorageCrystal);
				EnigmaticLegacy.LOGGER.info("Summoned Extradimensional Storage Crystal for " + player.getGameProfile().getName() + " at X: " + dimPoint.getPosX() + ", Y: " + dimPoint.getPosY() + ", Z: " + dimPoint.getPosZ());
				event.getDrops().clear();

				if (soulCrystal != null) {
					droppedCrystal = true;
				}

				SoulArchive.getInstance().addItem(droppedStorageCrystal);
			} else if (SuperpositionHandler.canDropSoulCrystal(player, this.hadCursedRing(player))) {
				ItemStack soulCrystal = EnigmaticItems.SOUL_CRYSTAL.createCrystalFrom(player);
				PermanentItemEntity droppedSoulCrystal = new PermanentItemEntity(dimPoint.world, dimPoint.getPosX(), dimPoint.getPosY() + 1.5, dimPoint.getPosZ(), soulCrystal);
				droppedSoulCrystal.setOwnerId(player.getUUID());
				dimPoint.world.addFreshEntity(droppedSoulCrystal);
				EnigmaticLegacy.LOGGER.info("Teared Soul Crystal from " + player.getGameProfile().getName() + " at X: " + dimPoint.getPosX() + ", Y: " + dimPoint.getPosY() + ", Z: " + dimPoint.getPosZ());

				droppedCrystal = true;
				SoulArchive.getInstance().addItem(droppedSoulCrystal);
			}

			if (SuperpositionHandler.isPermanentlyDead(player)) {
				EnigmaticNetwork.sendToPlayer(player, new PacketPermadeath());
				SuperpositionHandler.setCurrentWorldFractured(true);
			}

			ResourceLocation soulLossAdvancement = ResourceLocation.fromNamespaceAndPath(EnigmaticLegacy.MODID, "book/soul_loss");

			if (SuperpositionHandler.isAffectedBySoulLoss(player, this.hadCursedRing(player))) {
				SuperpositionHandler.grantAdvancement(player, soulLossAdvancement);
			} else if (SuperpositionHandler.hasAdvancement(player, soulLossAdvancement)) {
				SuperpositionHandler.revokeAdvancement(player, soulLossAdvancement);
			}

			POSTMORTAL_POSESSIONS.removeAll(player);
			return;
		} else if (event.getEntity() instanceof Player) {
			POSTMORTAL_POSESSIONS.removeAll(event.getEntity());
		}

		/*
		 * Ender Slayer XP conversion.
		 */

		if (event.isRecentlyHit() && event.getSource() != null && event.getSource().getEntity() instanceof Player && SuperpositionHandler.isTheCursedOne((Player) event.getSource().getEntity())) {
			Player player = (Player) event.getSource().getEntity();
			LivingEntity killed = event.getEntity();

			if (killed instanceof EnderMan && killed.level().dimension().equals(Level.END)
					&& EntityNBTHelper.get(killed).getBoolean("EnderSlayerVictim")) {
				int extraXP = 0;

				for (ItemEntity entity : event.getDrops()) {
					if (entity.getItem() != null) {
						if (entity.getItem().is(Items.ENDER_PEARL)) {
							this.dropXPOrb(killed.level(), killed.getX(), killed.getY(), killed.getZ(), 10);
							//extraXP += 10;
						} else if (entity.getItem().is(Items.ENDER_EYE)) {
							this.dropXPOrb(killed.level(), killed.getX(), killed.getY(), killed.getZ(), 20);
							//extraXP += 20;
						}
					}
				}

				//EntityNBTHelper.get(killed).remove("EnderSlayerVictim");
				//EntityNBTHelper.get(killed).putInt("EnderSlayerExtraXP", extraXP);
				event.getDrops().clear();
				event.setCanceled(true);
			}
		}
	}

	private void dropXPOrb(Level level, double x, double y, double z, int xp) {
		ExperienceOrb orb = new ExperienceOrb(level, x, y, z, xp);
		level.addFreshEntity(orb);
	}

	@SubscribeEvent(priority = EventPriority.LOWEST)
	public void onLootTablesLoaded(LootTableLoadEvent event) {
		if (!EnigmaticConfigHandler.customDungeonLootEnabled)
			return;

		List<ResourceKey<LootTable>> underwaterRuins = new ArrayList<>();
		underwaterRuins.add(BuiltInLootTables.UNDERWATER_RUIN_BIG);
		underwaterRuins.add(BuiltInLootTables.UNDERWATER_RUIN_SMALL);

		LootPool.Builder overworldLiterature = !EnigmaticConfigHandler.isItemEnabled(EnigmaticItems.TATTERED_TOME) ? null :
			SuperpositionHandler.constructLootPool("overworldLiterature", -7F, 2F,
					SuperpositionHandler.createOptionalLootEntry(EnigmaticItems.TATTERED_TOME, 100).apply(LootFunctionRevelation.of(UniformGenerator.between(1, 3), UniformGenerator.between(50, 500))));

		LootPool.Builder netherLiterature = !EnigmaticConfigHandler.isItemEnabled(EnigmaticItems.WITHERED_TOME) ? null :
			SuperpositionHandler.constructLootPool("netherLiterature", -7F, 2F,
					SuperpositionHandler.createOptionalLootEntry(EnigmaticItems.WITHERED_TOME, 100).apply(LootFunctionRevelation.of(UniformGenerator.between(1, 3), UniformGenerator.between(100, 700))));

		LootPool.Builder endLiterature = !EnigmaticConfigHandler.isItemEnabled(EnigmaticItems.CORRUPTED_TOME) ? null :
			SuperpositionHandler.constructLootPool("endLiterature", -7F, 2F,
					SuperpositionHandler.createOptionalLootEntry(EnigmaticItems.CORRUPTED_TOME, 100).apply(LootFunctionRevelation.of(UniformGenerator.between(1, 4), UniformGenerator.between(200, 1000))));

		/*
		 * Handlers for adding spellstones to dungeon loot.
		 */

		if (SuperpositionHandler.getMergedAir$EarthenDungeons().contains(event.getName())) {
			LootPool.Builder poolSpellstones = SuperpositionHandler.constructLootPool("spellstones", -12F, 1F,
					SuperpositionHandler.createOptionalLootEntry(EnigmaticItems.GOLEM_HEART, 35),
					SuperpositionHandler.createOptionalLootEntry(EnigmaticItems.ANGEL_BLESSING, 65),
					SuperpositionHandler.createOptionalLootEntry(EnigmaticItems.ICHOR_BOTTLE, 65));

			LootTableView modified = event.getTable();
			modified.addPool(poolSpellstones);
			event.setTable(modified);
		} else if (SuperpositionHandler.getMergedEnder$EarthenDungeons().contains(event.getName())) {
			LootPool.Builder poolSpellstones = SuperpositionHandler.constructLootPool("spellstones", -10F, 1F,
					SuperpositionHandler.createOptionalLootEntry(EnigmaticItems.EYE_OF_NEBULA, 35),
					SuperpositionHandler.createOptionalLootEntry(EnigmaticItems.GOLEM_HEART, 65));

			LootTableView modified = event.getTable();
			modified.addPool(poolSpellstones);
			event.setTable(modified);

		} else if (SuperpositionHandler.getAirDungeons().contains(event.getName())) {
			LootPool.Builder poolSpellstones = SuperpositionHandler.constructLootPool("spellstones", -10F, 1F,
					SuperpositionHandler.createOptionalLootEntry(EnigmaticItems.ANGEL_BLESSING, 100),
					SuperpositionHandler.createOptionalLootEntry(EnigmaticItems.ICHOR_BOTTLE, 100));

			LootTableView modified = event.getTable();
			modified.addPool(poolSpellstones);
			event.setTable(modified);

		} else if (SuperpositionHandler.getEarthenDungeons().contains(event.getName())) {
			LootPool.Builder poolSpellstones = SuperpositionHandler.constructLootPool("spellstones", -20F, 1F,
					SuperpositionHandler.createOptionalLootEntry(EnigmaticItems.GOLEM_HEART, 100));

			LootTableView modified = event.getTable();
			modified.addPool(poolSpellstones);
			event.setTable(modified);

		} else if (SuperpositionHandler.getNetherDungeons().contains(event.getName())) {
			LootPool.Builder poolSpellstones = SuperpositionHandler.constructLootPool("spellstones", -24F, 1F,
					SuperpositionHandler.createOptionalLootEntry(EnigmaticItems.BLAZING_CORE, 100));

			LootTableView modified = event.getTable();
			modified.addPool(poolSpellstones);
			event.setTable(modified);

		} else if (SuperpositionHandler.getWaterDungeons().contains(event.getName())) {
			LootPool.Builder poolSpellstones = SuperpositionHandler.constructLootPool("spellstones", -20F, 1F,
					SuperpositionHandler.createOptionalLootEntry(EnigmaticItems.OCEAN_STONE, 100));

			LootTableView modified = event.getTable();
			modified.addPool(poolSpellstones);
			event.setTable(modified);

		} else if (SuperpositionHandler.getEnderDungeons().contains(event.getName())) {
			LootPool.Builder poolSpellstones = SuperpositionHandler.constructLootPool("spellstones", -12F, 1F,
					SuperpositionHandler.createOptionalLootEntry(EnigmaticItems.EYE_OF_NEBULA, 90),
					SuperpositionHandler.createOptionalLootEntry(EnigmaticItems.VOID_PEARL, 10));

			LootTableView modified = event.getTable();
			modified.addPool(poolSpellstones);
			event.setTable(modified);

		}

		/*
		 * Handlers for adding epic dungeon loot to most dungeons.
		 */

		if (SuperpositionHandler.getOverworldDungeons().contains(event.getName())) {
			LootPool.Builder epic = SuperpositionHandler.constructLootPool("epic", 1F, 2F,
					SuperpositionHandler.itemEntryBuilderED(Items.IRON_PICKAXE, 10, 20F, 30F, 1.0F, 0.8F),
					SuperpositionHandler.itemEntryBuilderED(Items.IRON_AXE, 10, 20F, 30F, 1.0F, 0.8F),
					SuperpositionHandler.itemEntryBuilderED(Items.IRON_SWORD, 10, 20F, 30F, 1.0F, 0.8F),
					SuperpositionHandler.itemEntryBuilderED(Items.IRON_SHOVEL, 10, 20F, 30F, 1.0F, 0.8F),
					SuperpositionHandler.itemEntryBuilderED(Items.BOW, 10, 20F, 30F, 1.0F, 0.8F),
					SuperpositionHandler.createOptionalLootEntry(EnigmaticItems.IRON_RING, 20),
			LootItem.lootTableItem(EnigmaticItems.COMMON_POTION).setWeight(20).apply(SetComponentsFunction.setComponent(
					DataComponents.CUSTOM_DATA,
					CustomData.of(ItemNBTHelper.getNBT(PotionHelper.createAdvancedPotion(EnigmaticItems.COMMON_POTION, EnigmaticPotions.HASTE))))),
					SuperpositionHandler.createOptionalLootEntry(EnigmaticItems.MAGNET_RING, 8),
					SuperpositionHandler.createOptionalLootEntry(EnigmaticItems.UNHOLY_GRAIL, 1),
					SuperpositionHandler.createOptionalLootEntry(EnigmaticItems.LORE_INSCRIBER, 5),
					// TODO Maybe reconsider
					// SuperpositionHandler.createOptionalLootEntry(EnigmaticLegacy.voidStone, 4),
					LootItem.lootTableItem(Items.CLOCK).setWeight(10),
					LootItem.lootTableItem(Items.COMPASS).setWeight(10),
					LootItem.lootTableItem(Items.EMERALD).setWeight(20).apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 4F))),
					LootItem.lootTableItem(Items.SLIME_BALL).setWeight(20).apply(SetItemCountFunction.setCount(UniformGenerator.between(2.0F, 10F))),
					LootItem.lootTableItem(Items.LEATHER).setWeight(35).apply(SetItemCountFunction.setCount(UniformGenerator.between(3.0F, 8F))),
					LootItem.lootTableItem(Items.PUMPKIN_PIE).setWeight(25).apply(SetItemCountFunction.setCount(UniformGenerator.between(4.0F, 16F))),
					SuperpositionHandler.getWaterDungeons().contains(event.getName()) || event.getName().equals(BuiltInLootTables.PILLAGER_OUTPOST) ? null : SuperpositionHandler.createOptionalLootEntry(EnigmaticItems.EARTH_HEART, 7)
					);

			LootTableView modified = event.getTable();
			modified.addPool(epic);

			if (event.getName() != BuiltInLootTables.SHIPWRECK_SUPPLY) {
				if (overworldLiterature != null) {
					modified.addPool(overworldLiterature);
				}
			}

			event.setTable(modified);

		} else if (SuperpositionHandler.getNetherDungeons().contains(event.getName())) {
			ItemStack fireResistancePotion = new ItemStack(Items.POTION);
			fireResistancePotion = PotionHelper.setPotion(fireResistancePotion, Potions.LONG_FIRE_RESISTANCE);

			LootPool.Builder epic = SuperpositionHandler.constructLootPool("epic", 1F, 2F,
					SuperpositionHandler.itemEntryBuilderED(Items.GOLDEN_PICKAXE, 10, 25F, 30F, 1.0F, 1.0F),
					SuperpositionHandler.itemEntryBuilderED(Items.GOLDEN_AXE, 10, 25F, 30F, 1.0F, 1.0F),
					SuperpositionHandler.itemEntryBuilderED(Items.GOLDEN_SWORD, 10, 25F, 30F, 1.0F, 1.0F),
					SuperpositionHandler.itemEntryBuilderED(Items.GOLDEN_SHOVEL, 10, 25F, 30F, 1.0F, 1.0F),
					SuperpositionHandler.createOptionalLootEntry(EnigmaticItems.VOID_STONE, 8),
					LootItem.lootTableItem(Items.EMERALD).setWeight(30).apply(SetItemCountFunction.setCount(UniformGenerator.between(2.0F, 7F))),
					LootItem.lootTableItem(Items.WITHER_ROSE).setWeight(25).apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 4F))),
					LootItem.lootTableItem(Items.GHAST_TEAR).setWeight(10).apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 2F))),
					LootItem.lootTableItem(Items.LAVA_BUCKET).setWeight(30),
			LootItem.lootTableItem(Items.POTION).setWeight(15).apply(SetComponentsFunction.setComponent(
					DataComponents.CUSTOM_DATA, CustomData.of(ItemNBTHelper.getNBT(fireResistancePotion)))),
					SuperpositionHandler.getBastionChests().contains(event.getName()) ? LootItem.lootTableItem(EnigmaticItems.FORBIDDEN_FRUIT).setWeight(4) : null
					);

			LootTableView modified = event.getTable();

			if (!event.getName().equals(BuiltInLootTables.BASTION_TREASURE)) {
				modified.addPool(epic);
			} else {
				LootPool.Builder scroll = SuperpositionHandler.constructLootPool("darkest_scroll", 0F, 1F,
						LootItem.lootTableItem(EnigmaticItems.DARKEST_SCROLL).setWeight(100).apply(SetItemCountFunction.setCount(UniformGenerator.between(1F, 1F)))
						);

				modified.addPool(scroll);
			}

			if (netherLiterature != null) {
				modified.addPool(netherLiterature);
			}
			event.setTable(modified);

		} else if (event.getName().equals(BuiltInLootTables.END_CITY_TREASURE)) {
			LootPool.Builder epic = SuperpositionHandler.constructLootPool("epic", 1F, 2F,
					LootItem.lootTableItem(Items.ENDER_PEARL).setWeight(40).apply(SetItemCountFunction.setCount(UniformGenerator.between(2.0F, 5F))),
					LootItem.lootTableItem(Items.ENDER_EYE).setWeight(20).apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 2F))),
					LootItem.lootTableItem(Items.GLISTERING_MELON_SLICE).setWeight(30).apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 4F))),
					LootItem.lootTableItem(Items.GOLDEN_CARROT).setWeight(30).apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 4F))),
					LootItem.lootTableItem(Items.PHANTOM_MEMBRANE).setWeight(25).apply(SetItemCountFunction.setCount(UniformGenerator.between(3.0F, 7F))),
					LootItem.lootTableItem(Items.ENCHANTING_TABLE).setWeight(10),
					LootItem.lootTableItem(Items.CAKE).setWeight(15),
					LootItem.lootTableItem(Items.END_CRYSTAL).setWeight(7),
					SuperpositionHandler.createOptionalLootEntry(EnigmaticItems.LORE_INSCRIBER, 10),
					SuperpositionHandler.createOptionalLootEntry(EnigmaticItems.RECALL_POTION, 15),
					SuperpositionHandler.createOptionalLootEntry(EnigmaticItems.MENDING_MIXTURE, 40),
					SuperpositionHandler.createOptionalLootEntry(EnigmaticItems.ASTRAL_DUST, 85, 1F, 4F),
					SuperpositionHandler.createOptionalLootEntry(EnigmaticItems.ETHERIUM_ORE, 60, 1F, 2F),
					SuperpositionHandler.createOptionalLootEntry(EnigmaticItems.EXTRADIMENSIONAL_EYE, 20)
					);


			LootTableView modified = event.getTable();
			modified.addPool(epic);
			if (endLiterature != null) {
				modified.addPool(endLiterature);
			}
			event.setTable(modified);
		} else if (event.getName().equals(BuiltInLootTables.DESERT_PYRAMID)) {
			LootPool.Builder epic = SuperpositionHandler.constructLootPool("specialpyramidloot", -7, 1F,
					SuperpositionHandler.createOptionalLootEntry(EnigmaticItems.INSIGNIA, 100)
					);

			LootTableView modified = event.getTable();
			modified.addPool(epic);
			if (endLiterature != null) {
				modified.addPool(endLiterature);
			}
			event.setTable(modified);
		}

		/*
		 * Handlers for adding special loot to some dungeons.
		 */

		if (SuperpositionHandler.getLibraries().contains(event.getName())) {
			LootPool.Builder special = SuperpositionHandler.constructLootPool("el_special", 2F, 3F,
					LootItem.lootTableItem(EnigmaticItems.THICC_SCROLL).setWeight(20).apply(SetItemCountFunction.setCount(UniformGenerator.between(2F, 6F))),
					LootItem.lootTableItem(EnigmaticItems.LORE_FRAGMENT).setWeight(10).apply(SetItemCountFunction.setCount(UniformGenerator.between(1F, 2F))));


			LootTableView modified = event.getTable();
			modified.addPool(special);

			if (EnigmaticConfigHandler.isItemEnabled(EnigmaticItems.TATTERED_TOME)) {
				LootPool.Builder literature = SuperpositionHandler.constructLootPool("literature", -4F, 3F,
						SuperpositionHandler.createOptionalLootEntry(EnigmaticItems.TATTERED_TOME, 100).apply(LootFunctionRevelation.of(UniformGenerator.between(1, 3), UniformGenerator.between(50, 500))));

				modified.addPool(literature);
			}

			event.setTable(modified);
		}


		if (event.getName().equals(BuiltInLootTables.UNDERWATER_RUIN_BIG) || event.getName().equals(BuiltInLootTables.UNDERWATER_RUIN_SMALL)) {
			LootPool.Builder special = SuperpositionHandler.constructLootPool("el_special", -5F, 1F,
					LootItem.lootTableItem(Items.TRIDENT).apply(SetItemDamageFunction.setDamage(UniformGenerator.between(0.5F, 1.0F))).apply(EnchantWithLevelsFunction.enchantWithLevels(LootTableIntegration.registries, UniformGenerator.between(15F, 40F)))
					);

			LootTableView modified = event.getTable();
			modified.addPool(special);
			event.setTable(modified);
		}

	}

        @SubscribeEvent(priority = EventPriority.LOW)
        public void onPlayerJoin(PlayerLoggedInEvent event) {
                ServerPlayer player = (ServerPlayer) event.getPlayer();

		if (SuperpositionHandler.isPermanentlyDead(player)) {
			EnigmaticNetwork.sendToPlayer(player, new PacketPermadeath());
			SuperpositionHandler.setCurrentWorldFractured(true);
		} else {
			SuperpositionHandler.setCurrentWorldFractured(false);
		}

		try {
			syncPlayTime(player);

			if (!enigmaticLegacy.isCSGPresent()) {
				grantStarterGear(player);
			}

			if (EnigmaticItems.FORBIDDEN_FRUIT.haveConsumedFruit(player)) {
				ForbiddenFruitTrigger.INSTANCE.trigger(player);
			}

			/*
			 * Handlers for fixing missing Curios slots upong joining the world.
			 */

			if (SuperpositionHandler.hasAdvancement(player, ResourceLocation.fromNamespaceAndPath(EnigmaticLegacy.MODID, "main/discover_spellstone"))) {
                                SuperpositionHandler.unlockSpecialSlot("spellstone", player);
				SuperpositionHandler.setPersistentBoolean(player, EnigmaticEventHandler.NBT_KEY_ENABLESPELLSTONE, true);
			}

			if (SuperpositionHandler.hasAdvancement(player, ResourceLocation.fromNamespaceAndPath(EnigmaticLegacy.MODID, "main/discover_scroll"))) {
                                SuperpositionHandler.unlockSpecialSlot("scroll", player);
				SuperpositionHandler.setPersistentBoolean(player, EnigmaticEventHandler.NBT_KEY_ENABLESCROLL, true);
			}

			if (EnigmaticConfigHandler.retriggerRecipeUnlocks) {
				RECIPE_RETRIGGER_DELAYS.put(player, RECIPE_RETRIGGER_DELAY);
			}
		} catch (Exception ex) {
			EnigmaticLegacy.LOGGER.error("Failed to check player's advancements upon joining the world!");
			ex.printStackTrace();
		}
	}

	private void retriggerRecipeUnlocks(ServerPlayer player) {
		ServerRecipeBook book = player.getRecipeBook();
		for (net.minecraft.world.item.crafting.RecipeHolder<?> holder
				: player.level().getRecipeManager().getRecipes()) {
			if (book.contains(holder)) {
				CriteriaTriggers.RECIPE_UNLOCKED.trigger(player, holder);
			}
		}
	}

	@SubscribeEvent // TODO Update in 1.20
        public void onAdvancement(AdvancementEarnEvent event) {
                String id = event.getAdvancement().id().toString();
                Player player = event.getPlayer();

		if (player instanceof ServerPlayer && id.startsWith(EnigmaticLegacy.MODID+":book/")) {
			EnigmaticNetwork.sendToPlayer((ServerPlayer)player, new PacketSetEntryState(false, id.replace("book/", "")));
		}

		/*
		 * Handler for permanently unlocking Curio slots to player once they obtain
		 * respective advancement.
		 */

		if (id.equals(EnigmaticLegacy.MODID + ":main/discover_spellstone")) {
			//if (SuperpositionHandler.isSlotLocked("spellstone", player)) {
                        EnigmaticNetwork.sendToPlayer(event.getPlayer(), new PacketSlotUnlocked("spellstone"));
			//}

			SuperpositionHandler.unlockSpecialSlot("spellstone", player);
			SuperpositionHandler.setPersistentBoolean(player, EnigmaticEventHandler.NBT_KEY_ENABLESPELLSTONE, true);
		} else if (id.equals(EnigmaticLegacy.MODID + ":main/discover_scroll")) {
			//if (SuperpositionHandler.isSlotLocked("scroll", player)) {
                        EnigmaticNetwork.sendToPlayer(event.getPlayer(), new PacketSlotUnlocked("scroll"));
			//}

			SuperpositionHandler.unlockSpecialSlot("scroll", player);
			SuperpositionHandler.setPersistentBoolean(player, EnigmaticEventHandler.NBT_KEY_ENABLESCROLL, true);
		}
	}

	@SubscribeEvent
	public void onEndPortal(EndPortalActivatedEvent event) {
		if (event.getEntity() instanceof ServerPlayer player) {
			Quote.END_DOORSTEP.playOnceIfUnlocked(player, 40);
		}
	}

	@SubscribeEvent
	public void onEntitySummon(SummonedEntityEvent event) {
		if (event.getEntity() instanceof ServerPlayer player) {
			if (event.getSummonedEntity() instanceof WitherBoss) {
				Quote.COUNTLESS_DEAD.playOnceIfUnlocked(player, 20);
			} else if (event.getSummonedEntity() instanceof EnderDragon) {
				Quote.HORRIBLE_EXISTENCE.playOnceIfUnlocked(player, 100);
			}
		}
	}

	@SubscribeEvent
	public void onEnteredBlock(EnterBlockEvent event) {
		if (event.getEntity() instanceof ServerPlayer player && event.getBlockState().getBlock() == Blocks.END_GATEWAY) {
			Quote.I_WANDERED.playOnceIfUnlocked(player, 160);
		}
	}

	@SubscribeEvent
	public void onPlayerRespawn(PlayerRespawnEvent event) {
		Player player = event.getEntity();

		/*
		 * Handler for re-enabling disabled Curio slots that are supposed to be
		 * permanently unlocked, when the player respawns.
		 */

		if (!player.level().isClientSide) {
			LAST_SOUL_COMPASS_UPDATE.remove(player);

			if (!event.isEndConquered()) {
				if (SuperpositionHandler.getPersistentBoolean(player, "DestroyedCursedRing", false)) {
					SuperpositionHandler.removePersistentTag(player, "DestroyedCursedRing");
					Quote.getRandom(Quote.RING_DESTRUCTION).playIfUnlocked((ServerPlayer) player, 10);
				} else if (THEY_SEE_ME_ROLLIN.nextDouble() > 0.2)
					if (SuperpositionHandler.getPersistentBoolean(player, "DeathFromEntity", false)) {
						Quote.getRandom(Quote.DEATH_QUOTES_ENTITY).playIfUnlocked((ServerPlayer) player, 10);
					} else {
						Quote.getRandom(Quote.DEATH_QUOTES).playIfUnlocked((ServerPlayer) player, 10);
					}
				if (!player.level().getGameRules().getBoolean(GameRules.RULE_KEEPINVENTORY)) {
					if (SuperpositionHandler.hasPersistentTag(player, EnigmaticEventHandler.NBT_KEY_ENABLESCROLL)) {
						SuperpositionHandler.unlockSpecialSlot("scroll", event.getEntity());
					}
					if (SuperpositionHandler.hasPersistentTag(player, EnigmaticEventHandler.NBT_KEY_ENABLESPELLSTONE)) {
						SuperpositionHandler.unlockSpecialSlot("spellstone", event.getEntity());
					}
				}
			}

			SuperpositionHandler.setCurrentWorldCursed(SuperpositionHandler.isTheCursedOne(player));
		}

	}
	@SubscribeEvent
	public void onAnvilUpdate(AnvilUpdateEvent event) {
		if (event.getLeft().getCount() == 1)
			if (event.getRight().getItem().equals(EnigmaticItems.LORE_FRAGMENT)
					&& (event.getRight().has(DataComponents.CUSTOM_NAME) || event.getRight().has(DataComponents.LORE))) {
				event.setCost(4);
				event.setMaterialCost(1);
				event.setOutput(ItemLoreHelper.mergeDisplayData(event.getRight(), event.getLeft().copy()));
			}
	}

	@SubscribeEvent
        public void onItemCrafted(ItemCraftedEvent event) {
		if (event.getEntity() != null && !event.getEntity().level().isClientSide) {
			if ((event.getInventory().countItem(EnigmaticItems.ENCHANTMENT_TRANSPOSER) == 1 || event.getInventory().countItem(EnigmaticItems.CURSE_TRANSPOSER) == 1) && event.getCrafting().getItem() == Items.ENCHANTED_BOOK) {
				event.getEntity().level().playSound(null, event.getEntity().blockPosition(), SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.PLAYERS, 1.0F, (float) (0.9F + (Math.random() * 0.1F)));
			} else if (event.getCrafting().getItem() == EnigmaticItems.CURSED_STONE) {
				event.getEntity().level().playSound(null, event.getEntity().blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 1.0F, (float) (0.9F + (Math.random() * 0.1F)));
			}
		}
	}


	@SubscribeEvent // TODO Update in 1.20
	public void onAttackTargetSet(LivingChangeTargetEvent event) {
		if (event.getNewTarget() instanceof Player player) {
			if (event.getLivingEntity() instanceof Mob insect) {
				if (insect.getType().is(EntityTypeTags.SENSITIVE_TO_BANE_OF_ARTHROPODS))
					if (SuperpositionHandler.hasAntiInsectAcknowledgement(player)) {
						event.setCanceled(true);
					}

				if (insect instanceof Guardian && insect.getClass() != ElderGuardian.class) {
					if (SuperpositionHandler.hasItem(player, EnigmaticItems.GUARDIAN_HEART)
							&& SuperpositionHandler.isTheCursedOne(player)) {
						boolean isBlacklisted = AGERED_GUARDIANS.containsEntry(player, insect);

						if (insect.getLastHurtByMob() != player && !isBlacklisted) {
							event.setCanceled(true);
						} else {
							if (!isBlacklisted) {
								AGERED_GUARDIANS.put(player, (Guardian) insect);
							}
						}
					}
				}
			}
		}
	}


	/**
	 * Adds passed ItemStack to LivingDropsEvent.
	 *
	 * @author Integral
	 */

	public void addDrop(LivingDropsEvent event, ItemStack drop) {
		ItemEntity entityitem = new ItemEntity(event.getEntity().level(), event.getEntity().getX(), event.getEntity().getY(), event.getEntity().getZ(), drop);
		entityitem.setPickUpDelay(10);
		event.getDrops().add(entityitem);
	}

	public void addDropWithChance(LivingDropsEvent event, ItemStack drop, int chance) {
		if (THEY_SEE_ME_ROLLIN.nextInt(100) < chance) {
			this.addDrop(event, drop);
		}
	}

	public ItemStack getRandomSizeStack(Item item, int minAmount, int maxAmount) {
		return new ItemStack(item, minAmount + THEY_SEE_ME_ROLLIN.nextInt(maxAmount-minAmount+1));
	}

	public void addOneOf(LivingDropsEvent event, ItemStack... itemStacks) {
		int chosenStack = THEY_SEE_ME_ROLLIN.nextInt(itemStacks.length);
		this.addDrop(event, itemStacks[chosenStack]);
	}

	public static void grantStarterGear(ServerPlayer player) {
		EnigmaticLegacy.LOGGER.info("Granting starter gear to " + player.getGameProfile().getName());

		/*
		 * Eh, annoying defaults.
		 */

		if (!SuperpositionHandler.hasPersistentTag(player, NBT_KEY_PATCHOULIFORCE)) {
			EnigmaticNetwork.sendToPlayer(player, new PacketPatchouliForce());
			SuperpositionHandler.setPersistentBoolean(player, EnigmaticEventHandler.NBT_KEY_PATCHOULIFORCE, true);
		}

		/*
		 * Handler for bestowing Enigmatic Amulet to the player, when they first join
		 * the world.
		 */

		if (EnigmaticConfigHandler.isItemEnabled(EnigmaticItems.ENIGMATIC_AMULET))
			if (!SuperpositionHandler.hasPersistentTag(player, EnigmaticEventHandler.NBT_KEY_ENIGMATICGIFT)) {

				ItemStack amuletStack = new ItemStack(EnigmaticItems.ENIGMATIC_AMULET);
				EnigmaticItems.ENIGMATIC_AMULET.setInscription(amuletStack, player.getGameProfile().getName());
				EnigmaticItems.ENIGMATIC_AMULET.setProperlyGranted(amuletStack);

				if (!EnigmaticAmulet.seededColorGen) {
					EnigmaticItems.ENIGMATIC_AMULET.setPseudoRandomColor(amuletStack);
				} else {
					EnigmaticItems.ENIGMATIC_AMULET.setSeededColor(amuletStack);
				}

				if (player.getInventory().getItem(8).isEmpty()) {
					player.getInventory().setItem(8, amuletStack);
				} else {
					GeminiItems.give(player, amuletStack);
				}

				SuperpositionHandler.setPersistentBoolean(player, EnigmaticEventHandler.NBT_KEY_ENIGMATICGIFT, true);
			}

		/*
		 * Another one for Ring of the Seven Curses.
		 */

		if (EnigmaticConfigHandler.isItemEnabled(EnigmaticItems.CURSED_RING))
			if (!SuperpositionHandler.hasPersistentTag(player, EnigmaticEventHandler.NBT_KEY_CURSEDGIFT)) {
				ItemStack cursedRingStack = new ItemStack(EnigmaticItems.CURSED_RING);

				if (!CursedRing.ultraHardcore) {
					if (player.getInventory().getItem(7).isEmpty()) {
						player.getInventory().setItem(7, cursedRingStack);
					} else {
						GeminiItems.give(player, cursedRingStack);
					}
				} else {
					SuperpositionHandler.tryForceEquip(player, cursedRingStack);
				}

				SuperpositionHandler.setPersistentBoolean(player, EnigmaticEventHandler.NBT_KEY_CURSEDGIFT, true);
			}
	}

	/**
	 * Calculates the chance for Axe of Executioner to behead an enemy.
	 *
	 * @param lootingLevel Amount of looting levels applied to axe or effective otherwise.
	 * @return True if chance works and head should drop, false otherwise.
	 * @author Integral
	 */

	private boolean theySeeMeRollin(int lootingLevel) {
		int chance = Math.min(ForbiddenAxe.beheadingBase.asPercentage() + (ForbiddenAxe.beheadingBonus.asPercentage() * lootingLevel), 100);
		return new Perhaps(chance).roll();
	}

	private boolean hadEnigmaticAmulet(Player player) {
		return POSTMORTAL_POSESSIONS.containsEntry(player, EnigmaticItems.ENIGMATIC_AMULET) || POSTMORTAL_POSESSIONS.containsEntry(player, EnigmaticItems.ASCENSION_AMULET);
	}

	private boolean hadEscapeScroll(Player player) {
		return POSTMORTAL_POSESSIONS.containsKey(player) ? POSTMORTAL_POSESSIONS.containsEntry(player, EnigmaticItems.ESCAPE_SCROLL) : false;
	}

	private boolean hadUnholyStone(Player player) {
		return POSTMORTAL_POSESSIONS.containsKey(player) ? POSTMORTAL_POSESSIONS.containsEntry(player, EnigmaticItems.CURSED_STONE) : false;
	}

	private boolean hadCursedRing(Player player) {
		return POSTMORTAL_POSESSIONS.containsKey(player) ? POSTMORTAL_POSESSIONS.containsEntry(player, EnigmaticItems.CURSED_RING) : false;
	}


}
