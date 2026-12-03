package dev.arakiel.enigmaticlegacy.handlers;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import dev.arakiel.enigmaticlegacy.brewing.AbstractBrewingRecipe;
import dev.arakiel.enigmaticlegacy.brewing.ComplexBrewingRecipe;
import dev.arakiel.enigmaticlegacy.brewing.SpecialBrewingRecipe;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import vazkii.patchouli.api.IComponentProcessor;
import vazkii.patchouli.api.IVariable;
import vazkii.patchouli.api.IVariableProvider;

public class AdvancedBrewingRecipeProcessor implements IComponentProcessor {
	private AbstractBrewingRecipe recipe;

	public static List<IVariable> wrapStackList(net.minecraft.core.HolderLookup.Provider registries,
			ItemStack... stackList) {
		List<IVariable> variableList = new ArrayList<IVariable>();

		for (ItemStack catalyst : stackList) {
			variableList.add(IVariable.from(catalyst, registries));
		}

		return variableList;
	}

	public static List<IVariable> wrapIngredientSet(net.minecraft.core.HolderLookup.Provider registries,
			Iterable<Ingredient> ingredientSet) {
		List<IVariable> variableList = new ArrayList<IVariable>();

		for (Ingredient ingredient : ingredientSet) {
			variableList.addAll(AdvancedBrewingRecipeProcessor.wrapStackList(registries, ingredient.getItems()));
		}

		return variableList;
	}

	@Override
	public void setup(Level level, IVariableProvider variables) {
		ResourceLocation recipeId = ResourceLocation.parse(
				variables.get("recipe", level.registryAccess()).asString());
		int index = variables.get("index", level.registryAccess()).asNumber().intValue();

		this.recipe = AbstractBrewingRecipe.recipeMap.containsKey(recipeId) ? AbstractBrewingRecipe.recipeMap.get(recipeId).get(index) : AbstractBrewingRecipe.EMPTY_RECIPE;
	}

	@Override
	public IVariable process(Level level, String key) {
		net.minecraft.core.HolderLookup.Provider registries = level.registryAccess();

		if (this.recipe instanceof SpecialBrewingRecipe) {
			SpecialBrewingRecipe special = (SpecialBrewingRecipe) this.recipe;

			if (key.startsWith("catalyst"))
				return IVariable.wrapList(AdvancedBrewingRecipeProcessor.wrapStackList(registries, special.getIngredient().getItems()), registries);
			else if (key.startsWith("input"))
				return IVariable.wrapList(AdvancedBrewingRecipeProcessor.wrapStackList(registries, special.getInput().getItems()), registries);
			else if (key.startsWith("output"))
				return IVariable.from(special.getOutput(), registries);

		} else if (this.recipe instanceof ComplexBrewingRecipe) {
			ComplexBrewingRecipe complex = (ComplexBrewingRecipe) this.recipe;
			HashMap<Ingredient, Ingredient> processingMappings = complex.getProcessingMappings();

			if (key.startsWith("catalyst"))
				return IVariable.wrapList(AdvancedBrewingRecipeProcessor.wrapIngredientSet(registries, processingMappings.values()), registries);
			else if (key.startsWith("input"))
				return IVariable.wrapList(AdvancedBrewingRecipeProcessor.wrapIngredientSet(registries, processingMappings.keySet()), registries);
			else if (key.startsWith("output"))
				return IVariable.from(complex.getOutput(), registries);

		}
		return null;
	}

}
