package dev.arakiel.enigmaticlegacy.items;

import net.minecraft.core.Holder;
import dev.arakiel.enigmaticlegacy.api.items.TooltipItem;
import dev.arakiel.enigmaticlegacy.api.items.TooltipData;
import java.util.List;
import java.util.UUID;

import org.jetbrains.annotations.Nullable;

import dev.arakiel.enigmaticlegacy.EnigmaticLegacy;
import dev.arakiel.enigmaticlegacy.quotes.Quote;
import dev.arakiel.enigmaticlegacy.handlers.SuperpositionHandler;
import dev.arakiel.enigmaticlegacy.helpers.ItemLoreHelper;
import dev.arakiel.enigmaticlegacy.helpers.ItemNBTHelper;
import dev.arakiel.enigmaticlegacy.items.generic.ItemBaseCurio;
import dev.arakiel.enigmaticlegacy.objects.TransientPlayerData;
import dev.arakiel.enigmaticlegacy.registries.EnigmaticSounds;
import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.Level;
import dev.arakiel.curiosfabric.api.CuriosApi;
import dev.arakiel.curiosfabric.api.SlotContext;

public class EnigmaticEye extends ItemBaseCurio implements TooltipItem {
	private static final ResourceLocation EYE_ADVANCEMENT = ResourceLocation.fromNamespaceAndPath(EnigmaticLegacy.MODID, "book/relics/enigmatic_eye");

	public EnigmaticEye() {
		super(getDefaultProperties().rarity(Rarity.EPIC).fireResistant());
	}

	@Override
	public void addTooltip(ItemStack stack, Level worldIn, TooltipData data, List<Component> list) {
		ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.void");

		if (data.shiftDown()) {
			if (this.isDormant(stack)) {
				ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.enigmaticEye1");
				ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.enigmaticEye2");
				ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.enigmaticEye3");
			} else {
				ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.enigmaticEyeAwakened1");
				ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.enigmaticEyeAwakened2");
				ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.enigmaticEyeAwakened3");
				ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.enigmaticEyeAwakened4");
				ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.enigmaticEyeAwakened5");
				ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.void");
				ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.enigmaticEyeAwakened6");
			}
		} else {
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.holdShift");
		}
	}

	public boolean isDormant(ItemStack eye) {
		return ItemNBTHelper.getBoolean(eye, "IsDormant", true);
	}

	public void setDormant(ItemStack eye, boolean dormant) {
		ItemNBTHelper.setBoolean(eye, "IsDormant", dormant);
	}

	public void activateWithAnimation(ItemStack eye) {
		if (this.isDormant(eye)) {
			ItemNBTHelper.setInt(eye, "ActivationAnimation", 4);
		}
	}

	@Override
	public boolean canEquip(SlotContext context, ItemStack stack) {
		return super.canEquip(context, stack) && !this.isDormant(stack);
	}

	@Override
	public Component getName(ItemStack stack) {
		if (this.isDormant(stack))
			return Component.translatable("item.enigmaticlegacy.enigmatic_eye_dormant");
		else
			return Component.translatable("item.enigmaticlegacy.enigmatic_eye_active");
	}

	@Override
	public void inventoryTick(ItemStack pStack, Level pLevel, Entity pEntity, int pSlotId, boolean pIsSelected) {
		int animTicks = ItemNBTHelper.getInt(pStack, "ActivationAnimation", -1);

		if (animTicks > 0) {
			ItemNBTHelper.setInt(pStack, "ActivationAnimation", animTicks - 1);
		} else if (animTicks == 0) {
			ItemNBTHelper.setInt(pStack, "ActivationAnimation", -1);
			this.setDormant(pStack, false);
		}

		if (pEntity instanceof ServerPlayer player && !this.isDormant(pStack)) {
			if (!TransientPlayerData.get(player).getUnlockedNarrator()) {
				TransientPlayerData.get(player).setUnlockedNarrator(true);
				Quote.getRandom(Quote.NARRATOR_INTROS).play(player, 60);
			}

			if (player.tickCount % 100 == 0)
				if (!SuperpositionHandler.hasAdvancement(player, EYE_ADVANCEMENT)) {
					SuperpositionHandler.grantAdvancement(player, EYE_ADVANCEMENT);
				}
		}

		super.inventoryTick(pStack, pLevel, pEntity, pSlotId, pIsSelected);
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player pPlayer, InteractionHand pUsedHand) {
		ItemStack stack = pPlayer.getItemInHand(pUsedHand);

		if (this.isDormant(stack) && !ItemNBTHelper.verifyExistance(stack, "ActivationAnimation")) {
			if (pPlayer instanceof ServerPlayer player) {
				this.activateWithAnimation(stack);
				TransientPlayerData data = TransientPlayerData.get(player);
				boolean wasNarratorUnlocked = data.getUnlockedNarrator();

				level.playSound(null, player.blockPosition(), EnigmaticSounds.CHARGED_ON, SoundSource.PLAYERS, 1.0F, 1F);

				if (!wasNarratorUnlocked) {
					data.setUnlockedNarrator(true);
					data.needsSync = true;
					Quote.getRandom(Quote.NARRATOR_INTROS).play(player, 80);
				}

				if (!SuperpositionHandler.hasAdvancement(player, EYE_ADVANCEMENT)) {
					SuperpositionHandler.grantAdvancement(player, EYE_ADVANCEMENT);
				}
			}

			return InteractionResultHolder.success(stack);
		}

		return super.use(level, pPlayer, pUsedHand);
	}

	@Override
	public Multimap<Holder<Attribute>, AttributeModifier> getAttributeModifiers(SlotContext slotContext, ResourceLocation id, ItemStack stack) {
		Multimap<Holder<Attribute>, AttributeModifier> attributes = HashMultimap.create();

		if (!this.isDormant(stack)) {
			if (slotContext.entity() instanceof Player player) {
				CuriosApi.addSlotModifier(attributes, "charm", ResourceLocation.fromNamespaceAndPath(EnigmaticLegacy.MODID, "charm_slot_bonus"), 1, Operation.ADD_VALUE);
			}

			attributes.put(Attributes.BLOCK_INTERACTION_RANGE,
					new AttributeModifier(
							ResourceLocation.fromNamespaceAndPath(EnigmaticLegacy.MODID, "enigmatic_eye_reach_bonus"),
							3.0F,
							Operation.ADD_VALUE
					));
		}

		return attributes;
	}

}
