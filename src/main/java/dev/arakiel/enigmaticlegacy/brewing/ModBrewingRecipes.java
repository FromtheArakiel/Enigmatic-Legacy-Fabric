package dev.arakiel.enigmaticlegacy.brewing;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;

/**
 * Registry and lookup of the brewing recipes of the mod. Requires the brewing stand mixin to
 * actually be applied by the game.
 */

public final class ModBrewingRecipes {
	private static final List<AbstractBrewingRecipe> RECIPES = new ArrayList<>();

	private ModBrewingRecipes() {

	}

	public static void addRecipe(AbstractBrewingRecipe recipe) {
		RECIPES.add(recipe);
	}

	public static ItemStack findOutput(ItemStack input, ItemStack ingredient) {
		for (AbstractBrewingRecipe recipe : RECIPES) {
			ItemStack output = recipe.getOutput(input, ingredient);

			if (!output.isEmpty())
				return output;
		}

		return ItemStack.EMPTY;
	}

	public static boolean isValidCombination(ItemStack input, ItemStack ingredient) {
		for (AbstractBrewingRecipe recipe : RECIPES) {
			if (recipe.isInput(input) && recipe.isIngredient(ingredient))
				return true;
		}

		return false;
	}

	public static boolean hasRecipe(NonNullList<ItemStack> items) {
		ItemStack ingredient = items.get(3);

		if (ingredient.isEmpty())
			return false;

		for (int slot = 0; slot < 3; slot++) {
			ItemStack input = items.get(slot);

			if (!input.isEmpty() && ModBrewingRecipes.isValidCombination(input, ingredient))
				return true;
		}

		return false;
	}

	/**
	 * Applies the recipes of the mod together with the vanilla mixes of the remaining slots.
	 * Returns whether a recipe of the mod was part of the brew, in which case vanilla must not run.
	 */
	public static boolean applyBrew(net.minecraft.world.item.alchemy.PotionBrewing brewing,
			NonNullList<ItemStack> items) {
		ItemStack ingredient = items.get(3);

		if (ingredient.isEmpty())
			return false;

		boolean modBrewed = false;

		for (int slot = 0; slot < 3; slot++) {
			ItemStack input = items.get(slot);

			if (input.isEmpty())
				continue;

			if (!ModBrewingRecipes.findOutput(input, ingredient).isEmpty()) {
				modBrewed = true;
				break;
			}
		}

		if (!modBrewed)
			return false;

		for (int slot = 0; slot < 3; slot++) {
			ItemStack input = items.get(slot);

			if (input.isEmpty())
				continue;

			ItemStack output = ModBrewingRecipes.findOutput(input, ingredient);

			if (!output.isEmpty()) {
				items.set(slot, output);
			} else if (brewing.hasMix(input, ingredient)) {
				items.set(slot, brewing.mix(input, ingredient));
			}
		}

		ingredient.shrink(1);

		return true;
	}

}
