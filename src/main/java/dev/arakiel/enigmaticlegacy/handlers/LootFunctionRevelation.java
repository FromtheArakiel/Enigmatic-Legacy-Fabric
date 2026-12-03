package dev.arakiel.enigmaticlegacy.handlers;

import java.util.List;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import dev.arakiel.enigmaticlegacy.helpers.ItemNBTHelper;
import dev.arakiel.enigmaticlegacy.items.RevelationTome;
import dev.arakiel.enigmaticlegacy.registries.EnigmaticLootFunctions;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.providers.number.NumberProvider;
import net.minecraft.world.level.storage.loot.providers.number.NumberProviders;

/**
 * Fills a Revelation Tome with random knowledge points and experience.
 */

public class LootFunctionRevelation extends LootItemConditionalFunction {
	public static final MapCodec<LootFunctionRevelation> CODEC = RecordCodecBuilder.mapCodec(instance ->
			LootFunctionRevelation.commonFields(instance).and(instance.group(
					NumberProviders.CODEC.fieldOf("randomPoints")
							.forGetter(function -> function.randomPoints),
					NumberProviders.CODEC.fieldOf("randomXP")
							.forGetter(function -> function.randomXP)))
					.apply(instance, LootFunctionRevelation::new));

	private final NumberProvider randomPoints;
	private final NumberProvider randomXP;

	private LootFunctionRevelation(List<LootItemCondition> conditions, NumberProvider minMaxPoints,
			NumberProvider minMaxXP) {
		super(conditions);
		this.randomPoints = minMaxPoints;
		this.randomXP = minMaxXP;
	}

	@Override
	public LootItemFunctionType<LootFunctionRevelation> getType() {
		return EnigmaticLootFunctions.REVELATION;
	}

	@Override
	public ItemStack run(ItemStack stack, LootContext context) {
		if (stack.getItem() instanceof RevelationTome tome) {
			ItemNBTHelper.setNBT(stack, ItemNBTHelper.getNBT(
					tome.createTome(this.randomPoints.getInt(context), this.randomXP.getInt(context))).copy());
		}

		return stack;
	}

	public static LootFunctionRevelation.Builder of(NumberProvider minMaxPoints, NumberProvider minMaxXP) {
		return new LootFunctionRevelation.Builder(minMaxPoints, minMaxXP);
	}

	public static class Builder extends LootItemConditionalFunction.Builder<LootFunctionRevelation.Builder> {
		private final NumberProvider randomPoints;
		private final NumberProvider randomXP;

		public Builder(NumberProvider minMaxPoints, NumberProvider minMaxXP) {
			this.randomPoints = minMaxPoints;
			this.randomXP = minMaxXP;
		}

		@Override
		protected LootFunctionRevelation.Builder getThis() {
			return this;
		}

		@Override
		public net.minecraft.world.level.storage.loot.functions.LootItemFunction build() {
			return new LootFunctionRevelation(this.getConditions(), this.randomPoints, this.randomXP);
		}
	}

}
