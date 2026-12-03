package dev.arakiel.enigmaticlegacy.crafting;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.core.NonNullList;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapedRecipePattern;

/**
 * Rebuilds the pattern of a shaped recipe, which is not exposed by the vanilla class. Needed to wrap
 * a decoded {@code ShapedRecipe} into the recipe types of the mod.
 */

final class ShapedRecipeSupport {

	private ShapedRecipeSupport() {

	}

	static ShapedRecipePattern patternOf(ShapedRecipe recipe) {
		int width = recipe.getWidth();
		int height = recipe.getHeight();
		NonNullList<Ingredient> ingredients = recipe.getIngredients();
		Map<Character, Ingredient> key = new LinkedHashMap<>();
		List<String> rows = new ArrayList<>();

		for (int row = 0; row < height; row++) {
			StringBuilder builder = new StringBuilder();

			for (int column = 0; column < width; column++) {
				Ingredient ingredient = ingredients.get(row * width + column);

				if (ingredient.isEmpty()) {
					builder.append(' ');
					continue;
				}

				char symbol = (char) ('a' + key.size());
				key.put(symbol, ingredient);
				builder.append(symbol);
			}

			rows.add(builder.toString());
		}

		return ShapedRecipePattern.of(key, rows);
	}

}
