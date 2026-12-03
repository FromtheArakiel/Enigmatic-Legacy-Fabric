package dev.arakiel.enigmaticlegacy.crafting;

import com.mojang.serialization.MapCodec;
import dev.arakiel.enigmaticlegacy.api.items.ITaintable;
import dev.arakiel.enigmaticlegacy.registries.EnigmaticRecipes;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.level.Level;

/**
 * Shaped recipe requiring every taintable ingredient to carry the original mod's taint flag.
 */
public final class CursedShapedRecipe implements CraftingRecipe {
	private final ShapedRecipe delegate;

	public CursedShapedRecipe(ShapedRecipe delegate) {
		this.delegate = delegate;
	}

	@Override
	public boolean matches(CraftingInput input, Level level) {
		for (int index = 0; index < input.size(); index++) {
			ItemStack stack = input.getItem(index);
			if (stack.getItem() instanceof ITaintable taintable
					&& !taintable.isTainted(stack)) {
				return false;
			}
		}
		return this.delegate.matches(input, level);
	}

	@Override
	public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
		return this.delegate.assemble(input, registries);
	}

	@Override
	public boolean canCraftInDimensions(int width, int height) {
		return this.delegate.canCraftInDimensions(width, height);
	}

	@Override
	public ItemStack getResultItem(HolderLookup.Provider registries) {
		return this.delegate.getResultItem(registries);
	}

	@Override
	public NonNullList<ItemStack> getRemainingItems(CraftingInput input) {
		return this.delegate.getRemainingItems(input);
	}

	@Override
	public NonNullList<Ingredient> getIngredients() {
		return this.delegate.getIngredients();
	}

	@Override
	public boolean isSpecial() {
		return this.delegate.isSpecial();
	}

	@Override
	public boolean showNotification() {
		return this.delegate.showNotification();
	}

	@Override
	public String getGroup() {
		return this.delegate.getGroup();
	}

	@Override
	public ItemStack getToastSymbol() {
		return this.delegate.getToastSymbol();
	}

	@Override
	public CraftingBookCategory category() {
		return this.delegate.category();
	}

	@Override
	public RecipeSerializer<?> getSerializer() {
		return EnigmaticRecipes.CURSED_SHAPED;
	}

	public static final class Serializer implements RecipeSerializer<CursedShapedRecipe> {
		@Override
		public MapCodec<CursedShapedRecipe> codec() {
			return RecipeSerializer.SHAPED_RECIPE.codec()
					.xmap(CursedShapedRecipe::new, recipe -> recipe.delegate);
		}

		@Override
		public StreamCodec<RegistryFriendlyByteBuf, CursedShapedRecipe> streamCodec() {
			return RecipeSerializer.SHAPED_RECIPE.streamCodec()
					.map(CursedShapedRecipe::new, recipe -> recipe.delegate);
		}
	}
}
