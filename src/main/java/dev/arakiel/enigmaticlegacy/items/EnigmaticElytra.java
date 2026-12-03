package dev.arakiel.enigmaticlegacy.items;

import dev.arakiel.gemini.event.GeminiEvents;
import dev.arakiel.enigmaticlegacy.api.client.ClientBridge;
import net.minecraft.core.Holder;
import dev.arakiel.enigmaticlegacy.api.items.TooltipItem;
import dev.arakiel.enigmaticlegacy.api.items.TooltipData;
import java.util.List;
import java.util.UUID;

import dev.arakiel.enigmaticlegacy.EnigmaticLegacy;
import dev.arakiel.enigmaticlegacy.api.items.IBindable;
import dev.arakiel.enigmaticlegacy.handlers.SuperpositionHandler;
import dev.arakiel.enigmaticlegacy.helpers.ItemLoreHelper;
import dev.arakiel.enigmaticlegacy.items.generic.ItemBaseCurio;
import dev.arakiel.enigmaticlegacy.objects.TransientPlayerData;
import dev.arakiel.enigmaticlegacy.objects.Vector3;
import dev.arakiel.enigmaticlegacy.packets.server.PacketUpdateElytraBoosting;
import dev.arakiel.enigmaticlegacy.registries.EnigmaticItems;
import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ElytraItem;
import net.minecraft.world.item.Equipable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;
import dev.arakiel.enigmaticlegacy.api.events.TickEvent;
import dev.arakiel.enigmaticlegacy.api.events.TickEvent.Phase;
import dev.arakiel.gemini.event.SubscribeEvent;
import dev.arakiel.enigmaticlegacy.api.network.EnigmaticNetwork;
import dev.arakiel.curiosfabric.api.SlotContext;
import dev.arakiel.curiosfabric.api.type.capability.ICurio.SoundInfo;

public class EnigmaticElytra extends ItemBaseCurio implements IBindable, Equipable, TooltipItem {
	private static boolean isBoosting;

	public EnigmaticElytra() {
		super(ItemBaseCurio.getDefaultProperties().durability(5000).fireResistant().rarity(Rarity.EPIC));
		DispenserBlock.registerBehavior(this, ArmorItem.DISPENSE_ITEM_BEHAVIOR);
		GeminiEvents.register(this);
	}

	@Override
	public void addTooltip(ItemStack stack, Level world, TooltipData data, List<Component> list) {
		ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.void");

		if (data.shiftDown()) {
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.enigmaticElytra1");
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.enigmaticElytra2");
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.enigmaticElytra3");
		} else {
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.holdShift");
		}
	}

	@Override
	public void curioTick(SlotContext context, ItemStack stack) {
		if (context.entity() instanceof Player player && player.level().isClientSide) {
			this.handleBoosting(player);
		}
	}


	private void handleBoosting(Player player) {
		if (dev.arakiel.enigmaticlegacy.api.client.ClientBridge.getClientPlayer() != player)
			return;

		if (dev.arakiel.enigmaticlegacy.api.client.ClientBridge.isJumpDown() && this.boostPlayer(player)) {
			if (!isBoosting) {
				EnigmaticNetwork.sendToServer(new PacketUpdateElytraBoosting(isBoosting = true));
			}
		} else {
			if (isBoosting) {
				EnigmaticNetwork.sendToServer(new PacketUpdateElytraBoosting(isBoosting = false));
			}
		}
	}

	private boolean boostPlayer(Player player) {
		if (player.isFallFlying()) {
			Vec3 vec31 = player.getLookAngle();
			Vec3 vec32 = player.getDeltaMovement();
			player.setDeltaMovement(vec32.add(vec31.x * 0.1D + (vec31.x * 1.5D - vec32.x) * 0.5D, vec31.y * 0.1D + (vec31.y * 1.5D - vec32.y) * 0.5D, vec31.z * 0.1D + (vec31.z * 1.5D - vec32.z) * 0.5D));
			return true;
		} else
			return false;
	}

	@Override
	public Multimap<Holder<Attribute>, AttributeModifier> getAttributeModifiers(SlotContext slotContext, ResourceLocation id, ItemStack stack) {
		Multimap<Holder<Attribute>, AttributeModifier> attributes = HashMultimap.create();
		return attributes;
	}

	@Override
	public boolean isValidRepairItem(ItemStack repairedItem, ItemStack material) {
		return material.is(EnigmaticItems.ETHERIUM_INGOT);
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		ItemStack itemstack = player.getItemInHand(hand);
		EquipmentSlot equipmentslot = player.getEquipmentSlotForItem(itemstack);
		ItemStack itemstack1 = player.getItemBySlot(equipmentslot);
		if (itemstack1.isEmpty()) {
			player.setItemSlot(equipmentslot, itemstack.copy());
			if (!level.isClientSide()) {
				player.awardStat(Stats.ITEM_USED.get(this));
			}

			itemstack.setCount(0);
			return InteractionResultHolder.sidedSuccess(itemstack, level.isClientSide());
		} else
			return InteractionResultHolder.fail(itemstack);
	}

	@Override
	public SoundInfo getEquipSound(SlotContext slotContext, ItemStack stack) {
		return new SoundInfo(SoundEvents.ARMOR_EQUIP_ELYTRA.value(), 1F, 1F);
	}

	@Override
	public EquipmentSlot getEquipmentSlot() {
		return EquipmentSlot.CHEST;
	}

	@Override
	public Holder<SoundEvent> getEquipSound() {
		return SoundEvents.ARMOR_EQUIP_ELYTRA;
	}

	public boolean canElytraFly(ItemStack stack, LivingEntity entity) {
		return entity instanceof Player && ElytraItem.isFlyEnabled(stack);
	}

	public boolean elytraFlightTick(ItemStack stack, LivingEntity entity, int flightTicks) {
		if (entity instanceof Player player) {
			if (!entity.level().isClientSide) {
				int nextFlightTick = flightTicks + 1;

				if (nextFlightTick % 10 == 0) {
					if (nextFlightTick % 20 == 0) {
						stack.hurtAndBreak(1, entity, EquipmentSlot.CHEST);
					}
					entity.gameEvent(GameEvent.ELYTRA_GLIDE);
				}
			} else {
				this.handleBoosting(player);
			}

			return true;
		} else
			return false;
	}

	@SubscribeEvent
	public void onPlayerTick(TickEvent.PlayerTickEvent event) {
		if (event.phase == Phase.START && event.player instanceof ServerPlayer player) {
			if (TransientPlayerData.get(player).isElytraBoosting()) {
				this.boostPlayer(player);

				ItemStack stack = SuperpositionHandler.getEnigmaticElytra(player);

				if (stack != null && stack.is(this)) {
					int nextFlightTick = player.getFallFlyingTicks() + 1;

					if (nextFlightTick % 5 == 0) {
						stack.hurtAndBreak(1, player, EquipmentSlot.CHEST);
					}
				}
			}
		}
	}

	@SubscribeEvent
	public void onPlayerTickClient(TickEvent.PlayerTickEvent event) {
		if (event.phase == Phase.START && event.player.level().isClientSide()) {
			Player player = event.player;

			if (TransientPlayerData.get(player).isElytraBoosting()) {
				if (!player.isFallFlying()) {
					if (event.player == dev.arakiel.enigmaticlegacy.api.client.ClientBridge
							.getClientPlayer()) {
						this.handleBoosting(player);
						return;
					} else {
						TransientPlayerData.get(player).setElytraBoosting(false);
						return;
					}
				}

				int amount = 3;
				double rangeModifier = 0.1;

				for (int counter = 0; counter <= amount; counter++) {
					Vector3 vec = Vector3.fromEntityCenter(player);
					vec = vec.add(Math.random() - 0.5, -1.0 + Math.random() - 0.5, Math.random() - 0.5);
					player.level().addParticle(ParticleTypes.DRAGON_BREATH, true, vec.x, vec.y, vec.z, ((Math.random()-0.5D)*2.0D)*rangeModifier, ((Math.random()-0.5D)*2.0D)*rangeModifier, ((Math.random()-0.5D)*2.0D)*rangeModifier);
				}
			}
		}
	}

}
