package dev.arakiel.enigmaticlegacy.crafting;

import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;

import dev.arakiel.enigmaticlegacy.config.EnigmaticConfigHandler;
import dev.arakiel.enigmaticlegacy.helpers.ItemNBTHelper;
import dev.arakiel.enigmaticlegacy.registries.EnigmaticItems;

import java.util.Optional;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import net.minecraft.world.level.Level;
import net.minecraft.core.registries.BuiltInRegistries;

public class HiddenRecipe extends CustomRecipe {
	public static final SimpleCraftingRecipeSerializer<HiddenRecipe> SERIALIZER = new SimpleCraftingRecipeSerializer<>(HiddenRecipe::new);
	static final Map<ItemStack[][], ItemStack> RECIPES = new HashMap<>();
	static final Entry<ItemStack[][], ItemStack> EMPTY = new Entry<ItemStack[][], ItemStack>() {
		private final ItemStack[][] recipe = new ItemStack[][] {
			{ ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY },
			{ ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY },
			{ ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY }
		};

		@Override
		public ItemStack[][] getKey() {
			return this.recipe;
		}

		@Override
		public ItemStack getValue() {
			return ItemStack.EMPTY;
		}

		@Override
		public ItemStack setValue(ItemStack value) {
			throw new UnsupportedOperationException();
		}
	};

	public HiddenRecipe(CraftingBookCategory ctg) {
		super(ctg);
	}

	@Override
	public ItemStack assemble(CraftingInput inv, HolderLookup.Provider access) {
		ItemStack output = ItemStack.EMPTY;

		Optional<CompoundTag> amuletNBT = Optional.empty();

		recipes: for (Map.Entry<ItemStack[][], ItemStack> entry : RECIPES.entrySet()) {
			for (int r = 0; r < 3; r++) {
				for (int i = 0; i < 3; i++) {
					ItemStack slotStack = inv.getItem(3 * r + i);

					if (slotStack.getItem() != entry.getKey()[r][i].getItem()) {
						continue recipes;
					} else {
						if (slotStack.is(EnigmaticItems.ENIGMATIC_AMULET) || slotStack.is(EnigmaticItems.ASCENSION_AMULET)) {
							amuletNBT = Optional.of(ItemNBTHelper.getNBT(slotStack));
						}
					}
				}
			}

			final ItemStack result = entry.getValue().copy();
			output = result;
			final Optional<CompoundTag> copiedNBT = amuletNBT;
			copiedNBT.ifPresent(tag -> ItemNBTHelper.setNBT(result, tag));
			break;
		}

		if (!EnigmaticConfigHandler.isItemEnabled(output.getItem())) {
			output = ItemStack.EMPTY;
		}

		return output;
	}

	@Override
	public boolean matches(CraftingInput inv, Level world) {
		recipes: for (ItemStack[][] array : RECIPES.keySet()) {
			for (int r = 0; r < 3; r++) {
				for (int i = 0; i < 3; i++) {
					ItemStack slotStack = inv.getItem(3 * r + i);

					if (slotStack.getItem() != array[r][i].getItem()) {
						continue recipes;
					}
				}
			}

			return true;
		}

		return false;
	}

	@Override
	public ItemStack getResultItem(HolderLookup.Provider access) {
		return ItemStack.EMPTY;
	}

	@Override
	public boolean canCraftInDimensions(int width, int height) {
		return width * height >= 9;
	}

	@Override
	public RecipeSerializer<?> getSerializer() {
		return SERIALIZER;
	}

	public static void addRecipe(ItemStack output, ItemStack... inputs) {
		ItemStack[][] array = new ItemStack[][] {
			{ inputs[0], inputs[1], inputs[2] },
			{ inputs[3], inputs[4], inputs[5] },
			{ inputs[6], inputs[7], inputs[8] }
		};
		RECIPES.put(array, output);
	}

	public static Entry<ItemStack[][], ItemStack> getRecipe(ResourceLocation output) {
		return RECIPES.entrySet().stream().filter(entry -> BuiltInRegistries.ITEM.getKey(entry.getValue().getItem())
				.equals(output)).findFirst().orElse(EMPTY);
	}

}
