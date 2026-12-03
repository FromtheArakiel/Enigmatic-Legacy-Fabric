package dev.arakiel.enigmaticlegacy.crafting;

import dev.arakiel.enigmaticlegacy.registries.EnigmaticRecipes;
import com.mojang.serialization.MapCodec;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapelessRecipe;

/**
 * A copy of the regular shapeless recipe, but any container items are destroyed instead of being
 * returned to the crafting grid.
 */

public class ShapelessNoReturnRecipe extends ShapelessRecipe {

	public ShapelessNoReturnRecipe(String group, CraftingBookCategory category, ItemStack output,
			NonNullList<Ingredient> inputs) {
		super(group, category, output, inputs);
	}

	private ShapelessNoReturnRecipe(ShapelessRecipe recipe) {
		this(recipe.getGroup(), recipe.category(), recipe.getResultItem(null), recipe.getIngredients());
	}

	@Override
	public NonNullList<ItemStack> getRemainingItems(CraftingInput input) {
		return NonNullList.withSize(input.size(), ItemStack.EMPTY);
	}

	@Override
	public RecipeSerializer<?> getSerializer() {
		return EnigmaticRecipes.SHAPELESS_NO_RETURN;
	}

	@Override
	public ItemStack assemble(CraftingInput input, HolderLookup.Provider access) {
		return super.assemble(input, access);
	}

	public static class Serializer implements RecipeSerializer<ShapelessNoReturnRecipe> {

		@Override
		public MapCodec<ShapelessNoReturnRecipe> codec() {
			return RecipeSerializer.SHAPELESS_RECIPE.codec().xmap(ShapelessNoReturnRecipe::new, recipe -> recipe);
		}

		@Override
		public StreamCodec<RegistryFriendlyByteBuf, ShapelessNoReturnRecipe> streamCodec() {
			return RecipeSerializer.SHAPELESS_RECIPE.streamCodec().map(ShapelessNoReturnRecipe::new, recipe -> recipe);
		}

	}

}
