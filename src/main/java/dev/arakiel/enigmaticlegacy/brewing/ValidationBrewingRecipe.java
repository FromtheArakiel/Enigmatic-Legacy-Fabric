package dev.arakiel.enigmaticlegacy.brewing;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

/**
 * Stub brewing recipe used to validate some potions as valid inputs
 * for brewing stand, even though they cannot actually be processed
 * or upgraded any further.
 * @author Integral
 */

public class ValidationBrewingRecipe extends AbstractBrewingRecipe {

	private final Ingredient input;
	private final Ingredient ingredient;

	public ValidationBrewingRecipe(Ingredient input, Ingredient ingredient) {
		this(input, ingredient, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(
				dev.arakiel.enigmaticlegacy.EnigmaticLegacy.MODID, "validation"));
	}

	public ValidationBrewingRecipe(Ingredient input, Ingredient ingredient, net.minecraft.resources.ResourceLocation name) {
		super(name);
		this.input = input;
		this.ingredient = ingredient;
	}

	@Override
	public boolean isInput(ItemStack stack) {
		if (stack != null && this.input != null)
			if (this.input.test(stack))
				return true;

		return false;
	}

	@Override
	public ItemStack getOutput(ItemStack input, ItemStack ingredient) {
		return ItemStack.EMPTY;
	}

	public Ingredient getInput() {
		return this.input;
	}

	public Ingredient getIngredient() {
		return this.ingredient;
	}

	@Override
	public boolean isIngredient(ItemStack ingredient) {
		if (ingredient != null && this.ingredient != null)
			return this.ingredient.test(ingredient);

		return false;
	}

}
