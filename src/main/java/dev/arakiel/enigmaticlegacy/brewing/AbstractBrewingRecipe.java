package dev.arakiel.enigmaticlegacy.brewing;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import dev.arakiel.enigmaticlegacy.EnigmaticLegacy;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

/**
 * Base of the brewing recipes of the mod. The original implemented the Forge brewing interface;
 * here the recipes are looked up by {@link ModBrewingRecipes}, which the brewing stand mixin calls.
 */

public abstract class AbstractBrewingRecipe {

	public static final Map<ResourceLocation, List<AbstractBrewingRecipe>> recipeMap = new HashMap<>();
	public static final AbstractBrewingRecipe EMPTY_RECIPE = new SpecialBrewingRecipe(Ingredient.of(ItemStack.EMPTY),
			Ingredient.of(ItemStack.EMPTY), ItemStack.EMPTY,
			ResourceLocation.fromNamespaceAndPath(EnigmaticLegacy.MODID, "empty_recipe"));

	protected AbstractBrewingRecipe(ResourceLocation registryName) {
		AbstractBrewingRecipe.recipeMap.computeIfAbsent(registryName, key -> new ArrayList<>()).add(this);
	}

	public abstract boolean isInput(ItemStack stack);

	public abstract ItemStack getOutput(ItemStack input, ItemStack ingredient);

	public abstract boolean isIngredient(ItemStack stack);

}
