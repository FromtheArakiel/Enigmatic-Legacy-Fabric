package dev.arakiel.enigmaticlegacy.mixin;

import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import dev.arakiel.enigmaticlegacy.helpers.ItemNBTHelper;
import dev.arakiel.enigmaticlegacy.handlers.SuperpositionHandler;
import dev.arakiel.enigmaticlegacy.registries.EnigmaticItems;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.EnchantmentMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;

/**
 * Implements the Enchanter's Pearl behaviour on the vanilla enchanting menu: the pearl lets an item
 * be enchanted twice and the table accepts any amount of lapis.
 */

@Mixin(EnchantmentMenu.class)
public abstract class MixinEnchantmentContainer extends AbstractContainerMenu {

	protected MixinEnchantmentContainer(MenuType<?> type, int id) {
		super(type, id);
	}

	@Inject(method = "clickMenuButton", at = @At("HEAD"), cancellable = true)
	private void enigmaticlegacy$onEnchantedItem(Player player, int clickedID,
			CallbackInfoReturnable<Boolean> info) {
		EnchantmentMenu container = (EnchantmentMenu) (Object) this;

		if (!EnigmaticItems.ENCHANTER_PEARL.isPresent(player))
			return;

		ItemStack inputItem = container.enchantSlots.getItem(0);
		int levelsRequired = clickedID + 1;

		if (container.costs[clickedID] <= 0 || inputItem.isEmpty()
				|| (player.experienceLevel < levelsRequired || player.experienceLevel < container.costs[clickedID])
						&& !player.getAbilities().instabuild) {
			info.setReturnValue(false);
			return;
		}

		container.access.execute((level, blockPos) -> {
			Optional<HolderSet.Named<Enchantment>> tableEnchantments = level.registryAccess()
					.registryOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT)
					.getTag(EnchantmentTags.IN_ENCHANTING_TABLE);
			List<EnchantmentInstance> rolledEnchantments = EnchantmentHelper.getAvailableEnchantmentResults(
					container.costs[clickedID], inputItem,
					tableEnchantments.map(HolderSet::stream).orElseGet(Stream::empty));

			if (rolledEnchantments.isEmpty())
				return;

			ItemStack enchantedItem = inputItem;
			ItemStack doubleRoll = EnchantmentHelper.enchantItem(player.getRandom(), enchantedItem.copy(),
					Math.min(container.costs[clickedID] + 7, 40), level.registryAccess(), tableEnchantments);

			player.onEnchantmentPerformed(inputItem, levelsRequired);
			boolean isBookStack = inputItem.is(Items.BOOK);

			if (isBookStack) {
				enchantedItem = new ItemStack(Items.ENCHANTED_BOOK);
				CompoundTag compoundnbt = ItemNBTHelper.getNBT(inputItem);
				ItemNBTHelper.setNBT(enchantedItem, compoundnbt.copy());
				container.enchantSlots.setItem(0, enchantedItem);
			}

			for (EnchantmentInstance enchantmentdata : rolledEnchantments) {
				Holder<Enchantment> enchantment = enchantmentdata.enchantment;
				int enchantmentLevel = enchantmentdata.level;

				if (isBookStack) {
					EnchantmentHelper.updateEnchantments(enchantedItem,
							mutable -> mutable.set(enchantment, enchantmentLevel));
				} else {
					enchantedItem.enchant(enchantment, enchantmentLevel);
				}
			}

			enchantedItem = SuperpositionHandler.mergeEnchantments(enchantedItem, doubleRoll, false, false);
			enchantedItem = SuperpositionHandler.maybeApplyEternalBinding(enchantedItem);

			container.enchantSlots.setItem(0, enchantedItem);

			player.awardStat(Stats.ENCHANT_ITEM);
			if (player instanceof ServerPlayer serverPlayer) {
				CriteriaTriggers.ENCHANTED_ITEM.trigger(serverPlayer, enchantedItem, levelsRequired);
			}

			container.enchantSlots.setChanged();
			container.enchantmentSeed.set(player.getEnchantmentSeed());
			container.slotsChanged(container.enchantSlots);
			level.playSound(null, blockPos, SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.BLOCKS, 1.0F,
					level.random.nextFloat() * 0.1F + 0.9F);
		});

		info.setReturnValue(true);
	}

	@Inject(method = "getGoldCount", at = @At("HEAD"), cancellable = true)
	public void enigmaticlegacy$onGetLapisAmount(CallbackInfoReturnable<Integer> info) {
		EnchantmentMenu container = (EnchantmentMenu) (Object) this;
		Player containerUser = null;

		for (Slot slot : container.slots) {
			if (slot.container instanceof Inventory playerInv) {
				containerUser = playerInv.player;
				break;
			}
		}

		if (containerUser != null && EnigmaticItems.ENCHANTER_PEARL.isPresent(containerUser)) {
			info.setReturnValue(64);
		}
	}

}
