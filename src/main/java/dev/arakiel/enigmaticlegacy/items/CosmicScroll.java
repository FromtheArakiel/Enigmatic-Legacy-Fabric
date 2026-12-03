package dev.arakiel.enigmaticlegacy.items;

import dev.arakiel.enigmaticlegacy.objects.Perhaps;

import dev.arakiel.gemini.event.GeminiEvents;
import net.minecraft.world.item.Item;
import net.minecraft.core.Holder;
import dev.arakiel.enigmaticlegacy.api.items.TooltipItem;
import dev.arakiel.enigmaticlegacy.api.items.TooltipData;
import java.awt.TextComponent;
import java.util.List;
import java.util.UUID;

import org.jetbrains.annotations.Nullable;

import dev.arakiel.enigmaticlegacy.EnigmaticLegacy;
import dev.arakiel.enigmaticlegacy.api.generic.SubscribeConfig;
import dev.arakiel.enigmaticlegacy.api.items.IHidden;
import dev.arakiel.enigmaticlegacy.handlers.SuperpositionHandler;
import dev.arakiel.enigmaticlegacy.helpers.ItemLoreHelper;
import dev.arakiel.enigmaticlegacy.helpers.ItemNBTHelper;
import dev.arakiel.enigmaticlegacy.items.generic.ItemBaseCurio;
import dev.arakiel.enigmaticlegacy.packets.clients.PacketCosmicRevive;
import dev.arakiel.enigmaticlegacy.config.EnigmaticConfig;
import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.Level;
import dev.arakiel.enigmaticlegacy.api.events.LivingDeathEvent;
import dev.arakiel.enigmaticlegacy.api.events.LivingHurtEvent;
import dev.arakiel.enigmaticlegacy.api.events.PlayerEvent;
import dev.arakiel.gemini.event.SubscribeEvent;
import dev.arakiel.enigmaticlegacy.api.network.EnigmaticNetwork;
import dev.arakiel.curiosfabric.api.CuriosApi;
import dev.arakiel.curiosfabric.api.SlotContext;

public class CosmicScroll extends ItemBaseCurio implements IHidden , TooltipItem {
	private static final ResourceLocation ADVANCEMENT = ResourceLocation.fromNamespaceAndPath(EnigmaticLegacy.MODID, "main/cosmic_scroll");
	public static Perhaps unchosenDamageBonus;
	public static Perhaps unchosenKnockbackBonus;
	public static Perhaps etheriumShieldThreshold;
	public static int deathProtectionCooldown;

	@SubscribeConfig
	public static void handleConfig(EnigmaticConfig.Builder builder) {
		builder.pushPrefix("CosmicScroll");

		etheriumShieldThreshold = builder
				.comment("Alternative Etherium Shield health requirement for those who bear The Architect's Favor. Defined as percentage.")
				.max(100)
				.getPerhaps("EtheriumShieldThreshold", 80);

		unchosenDamageBonus = builder
				.comment("Attack damage bonus of The Architect's Favor against non-chosen players.")
				.getPerhaps("UnchosenDamageBonus", 100);

		unchosenKnockbackBonus = builder
				.comment("Knockback bonus of The Architect's Favor against non-chosen players.")
				.getPerhaps("UnchosenKnockbackBonus", 100);

		deathProtectionCooldown = builder
				.comment("Cooldown of death protection ability of The Architect's Favor. Measured in seconds.")
				.getInt("DeathProtectionCooldown", 600);

		builder.popPrefix();
	}

	public CosmicScroll() {
		super(getDefaultProperties().rarity(Rarity.EPIC));
		GeminiEvents.register(this);
	}

	@Override
	public CreativeModeTab getCreativeTab() {
		return null;
	}

	@Override
	public void addTooltip(ItemStack stack, Level worldIn, TooltipData data, List<Component> list) {
		ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.void");

		if (data.shiftDown()) {
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.cosmicScroll1");
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.cosmicScroll2");
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.void");
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.cosmicScroll3");
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.cosmicScroll4", ChatFormatting.GOLD, etheriumShieldThreshold + "%");
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.cosmicScroll5");
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.void");
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.cosmicScroll6");
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.cosmicScroll7");
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.void");
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.cosmicScroll8");
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.void");
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.cosmicScroll9");
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.cosmicScroll10");
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.cosmicScroll11", ChatFormatting.GOLD, deathProtectionCooldown);
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.void");
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.cosmicScroll12", ChatFormatting.GOLD, unchosenDamageBonus + "%", unchosenKnockbackBonus + "%");
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.cosmicScroll13");
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.cosmicScroll14");
		} else {
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.cosmicScrollLore1");
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.cosmicScrollLore2");
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.void");
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.holdShift");
		}

		if (this.hasCooldown(stack)) {
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.void");
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.cosmicScrollCooldown", ChatFormatting.GOLD, (this.getCooldown(stack)/20));
		}

		ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.void");
	}

	public boolean hasCooldown(ItemStack scroll) {
		return this.getCooldown(scroll) > 0;
	}

	public int getCooldown(ItemStack scroll) {
		if (scroll.is(this))
			return ItemNBTHelper.getInt(scroll, "ReviveCooldown", 0);
		else
			return 0;
	}

	public void setCooldown(ItemStack scroll, int cooldown) {
		if (scroll.is(this)) {
			ItemNBTHelper.setInt(scroll, "ReviveCooldown", cooldown);
		}
	}

	@Override
	public boolean canEquip(SlotContext context, ItemStack stack) {
		return super.canEquip(context, stack);
	}

	@Override
	public List<Component> getAttributesTooltip(List<Component> tooltips, Item.TooltipContext context, ItemStack stack) {
		tooltips.clear();
		return tooltips;
	}

	@Override
	public Multimap<Holder<Attribute>, AttributeModifier> getAttributeModifiers(SlotContext slotContext, ResourceLocation id, ItemStack stack) {
		Multimap<Holder<Attribute>, AttributeModifier> attributes = HashMultimap.create();

		attributes.put(Attributes.LUCK, new AttributeModifier(ResourceLocation.fromNamespaceAndPath(EnigmaticLegacy.MODID, "enigmaticlegacy_modid_luck_bonus"), 1, AttributeModifier.Operation.ADD_VALUE));

		// ARCANE SCROLL SLOT BONUS
		CuriosApi.addSlotModifier(attributes, "scroll", ResourceLocation.fromNamespaceAndPath(EnigmaticLegacy.MODID, "scroll_slot_bonus"), 1, Operation.ADD_VALUE);

		return attributes;
	}

	@Override
	public void curioTick(SlotContext context, ItemStack stack) {
		if (!context.entity().level().isClientSide)
			if (this.hasCooldown(stack)) {
				this.setCooldown(stack, this.getCooldown(stack) - 1);
			}
	}

	@Override
	public void inventoryTick(ItemStack stack, Level level, Entity pEntity, int pSlotId, boolean pIsSelected) {
		if (!level.isClientSide && pEntity instanceof LivingEntity entity) {
			ItemStack scrollStack = SuperpositionHandler.getCurioStack(entity, this);

			if (stack != scrollStack && this.hasCooldown(stack)) {
				this.setCooldown(stack, this.getCooldown(stack) - 1);
			}
		}
	}

	@Override
	public void onEquip(SlotContext context, ItemStack prevStack, ItemStack stack) {
		if (context.entity() instanceof ServerPlayer player) {
			if (!SuperpositionHandler.hasAdvancement(player, ADVANCEMENT)) {
				SuperpositionHandler.grantAdvancement(player, ADVANCEMENT);
			}
		}
	}

	@SubscribeEvent
	public void onLivingDeath(LivingDeathEvent event) {
		if (event.getEntity() instanceof Player && !event.getEntity().level().isClientSide) {
			Player player = (Player) event.getEntity();

			ItemStack scroll = SuperpositionHandler.getCurioStack(player, this);

			if (scroll != null && !this.hasCooldown(scroll)) {
				event.setCanceled(true);
				player.setHealth(player.getMaxHealth() / 2);

				player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 1200, 2));
				player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 1200, 1));
				player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 1200, 0));
				player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 1200, 1));

				this.setCooldown(scroll, deathProtectionCooldown * 20);

				EnigmaticNetwork.sendNear(player.getX(), player.getY(), player.getZ(), 128,
						player.level().dimension(), new PacketCosmicRevive(player.getId(), 0));
			}
		}
	}

	@SubscribeEvent
	public void onEntityHurt(LivingHurtEvent event) {
		if (event.getAmount() >= Float.MAX_VALUE)
			return;

		if (event.getSource().getDirectEntity() instanceof Player && event.getSource().is(DamageTypes.PLAYER_ATTACK)) {
			Player player = (Player) event.getSource().getDirectEntity();
			float bonusDamage = 0F;

			if (event.getEntity() instanceof Player victimPlayer
					&& SuperpositionHandler.hasArchitectsFavor(player)
					&& !SuperpositionHandler.hasCurio(victimPlayer, this)) {
				bonusDamage += event.getAmount() * unchosenDamageBonus.asModifier(false);
				event.getEntity().igniteForSeconds(4);
			}

			event.setAmount(event.getAmount() + bonusDamage);
		}
	}

}
