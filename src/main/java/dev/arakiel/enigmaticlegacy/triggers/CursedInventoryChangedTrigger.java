package dev.arakiel.enigmaticlegacy.triggers;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import dev.arakiel.enigmaticlegacy.api.items.IEldritch;
import dev.arakiel.enigmaticlegacy.handlers.SuperpositionHandler;
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.EntityPredicate;
import net.minecraft.advancements.critereon.InventoryChangeTrigger;
import net.minecraft.advancements.critereon.ItemPredicate;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

/**
 * A copy of the vanilla inventory change trigger, which additionally only accepts eldritch items
 * for players that are worthy of them.
 * @author Integral
 */

public class CursedInventoryChangedTrigger
		extends SimpleCriterionTrigger<CursedInventoryChangedTrigger.TriggerInstance> {
	public static final CursedInventoryChangedTrigger INSTANCE = new CursedInventoryChangedTrigger();

	private CursedInventoryChangedTrigger() {

	}

	@Override
	public Codec<TriggerInstance> codec() {
		return TriggerInstance.CODEC;
	}

	public void trigger(ServerPlayer player, Inventory inventory, ItemStack stack) {
		int full = 0;
		int empty = 0;
		int occupied = 0;

		for (int slot = 0; slot < inventory.getContainerSize(); ++slot) {
			ItemStack itemstack = inventory.getItem(slot);

			if (itemstack.isEmpty()) {
				++empty;
			} else {
				++occupied;

				if (itemstack.getCount() >= itemstack.getMaxStackSize()) {
					++full;
				}
			}
		}

		final int fullCount = full;
		final int emptyCount = empty;
		final int occupiedCount = occupied;

		this.trigger(player,
				instance -> instance.matches(inventory, stack, fullCount, emptyCount, occupiedCount));
	}

	public record TriggerInstance(Optional<ContextAwarePredicate> player,
			InventoryChangeTrigger.TriggerInstance.Slots slots, Optional<List<ItemPredicate>> items)
			implements SimpleCriterionTrigger.SimpleInstance {
		public static final Codec<TriggerInstance> CODEC = RecordCodecBuilder.create(builder -> builder.group(
				EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("player").forGetter(TriggerInstance::player),
				InventoryChangeTrigger.TriggerInstance.Slots.CODEC
						.optionalFieldOf("slots", InventoryChangeTrigger.TriggerInstance.Slots.ANY)
						.forGetter(TriggerInstance::slots),
				ItemPredicate.CODEC.listOf().optionalFieldOf("items").forGetter(TriggerInstance::items))
				.apply(builder, TriggerInstance::new));

		public boolean matches(Inventory inventory, ItemStack stack, int full, int empty, int occupied) {
			if (!this.slots.matches(full, empty, occupied))
				return false;

			List<ItemPredicate> predicates = this.items.map(ArrayList::new).orElseGet(ArrayList::new);

			if (predicates.isEmpty())
				return true;

			if (predicates.size() == 1) {
				return !stack.isEmpty() && this.matchesPredicate(predicates.get(0), stack, inventory);
			}

			for (int slot = 0; slot < inventory.getContainerSize(); ++slot) {
				if (predicates.isEmpty())
					return true;

				ItemStack itemstack = inventory.getItem(slot);

				if (!itemstack.isEmpty()) {
					predicates.removeIf(predicate -> this.matchesPredicate(predicate, itemstack, inventory));
				}
			}

			return predicates.isEmpty();
		}

		private boolean matchesPredicate(ItemPredicate predicate, ItemStack stack, Inventory inventory) {
			if (!predicate.test(stack))
				return false;

			return !(stack.getItem() instanceof IEldritch) || SuperpositionHandler.isTheWorthyOne(inventory.player);
		}
	}

}
