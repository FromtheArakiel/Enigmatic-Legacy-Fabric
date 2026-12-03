package dev.arakiel.enigmaticlegacy.brewing;

import dev.arakiel.enigmaticlegacy.helpers.PotionHelper;
import org.jetbrains.annotations.NotNull;

import dev.arakiel.enigmaticlegacy.EnigmaticLegacy;
import dev.arakiel.enigmaticlegacy.helpers.ItemNBTHelper;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

/**
 * Variation of brewing recipe sensitive to NBT of input stack.
 * @author Integral
 */

public class SpecialBrewingRecipe extends AbstractBrewingRecipe {
	@NotNull private final Ingredient input;
	@NotNull private final Ingredient ingredient;
	@NotNull private final ItemStack output;

	public SpecialBrewingRecipe(Ingredient input, Ingredient ingredient, ItemStack output) {
		this(input, ingredient, output, ResourceLocation.fromNamespaceAndPath(EnigmaticLegacy.MODID, ItemNBTHelper.getString(output, "EnigmaticPotion", "unknown")));
	}

	public SpecialBrewingRecipe(Ingredient input, Ingredient ingredient, ItemStack output, ResourceLocation name) {
		super(name);
		this.input = input;
		this.ingredient = ingredient;
		this.output = output;
	}

	@Override
	public boolean isInput(@NotNull ItemStack stack) {

		if (stack != null) {
			for (ItemStack testStack : this.getInput().getItems()) {
				if (testStack.getItem() == stack.getItem() && PotionHelper.getPotion(testStack).equals(PotionHelper.getPotion(stack)))
					return true;
			}
		}

		return false;
	}

	@Override
	public ItemStack getOutput(ItemStack input, ItemStack ingredient) {
		return this.isInput(input) && this.isIngredient(ingredient) ? this.getOutput().copy() : ItemStack.EMPTY;
	}

	public Ingredient getInput() {
		return this.input;
	}

	public Ingredient getIngredient() {
		return this.ingredient;
	}

	public ItemStack getOutput() {
		return this.output;
	}

	@Override
	public boolean isIngredient(ItemStack ingredient) {
		if (ingredient != null)
			return this.ingredient.test(ingredient);
		else
			return false;
	}

}
