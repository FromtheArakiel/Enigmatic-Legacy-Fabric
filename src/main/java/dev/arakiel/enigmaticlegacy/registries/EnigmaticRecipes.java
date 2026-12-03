package dev.arakiel.enigmaticlegacy.registries;

import dev.arakiel.enigmaticlegacy.crafting.BindToPlayerRecipe;
import dev.arakiel.enigmaticlegacy.crafting.CursedShapedRecipe;
import dev.arakiel.enigmaticlegacy.crafting.EnchantmentTransposingRecipe;
import dev.arakiel.enigmaticlegacy.crafting.HiddenRecipe;
import dev.arakiel.enigmaticlegacy.crafting.MendingMixtureRepairRecipe;
import dev.arakiel.enigmaticlegacy.crafting.OblivionStoneCombineRecipe;
import dev.arakiel.enigmaticlegacy.crafting.ShapelessNoReturnRecipe;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.crafting.RecipeSerializer;

public class EnigmaticRecipes {

	public static final RecipeSerializer<MendingMixtureRepairRecipe> MENDING_MIXTURE_REPAIR = register(
			"mending_mixture_repair", MendingMixtureRepairRecipe.SERIALIZER);

	public static final RecipeSerializer<EnchantmentTransposingRecipe> ENCHANTMENT_TRANSPOSING = register(
			"enchantment_transposing", EnchantmentTransposingRecipe.SERIALIZER);

	public static final RecipeSerializer<OblivionStoneCombineRecipe> OBLIVION_STONE_COMBINE = register(
			"void_stone_combine", OblivionStoneCombineRecipe.SERIALIZER);

	public static final RecipeSerializer<BindToPlayerRecipe> BIND_TO_PLAYER = register(
			"bind_to_player", BindToPlayerRecipe.SERIALIZER);

	public static final RecipeSerializer<HiddenRecipe> HIDDEN_SHAPED = register(
			"crafting_shaped_hidden", HiddenRecipe.SERIALIZER);

	public static final RecipeSerializer<ShapelessNoReturnRecipe> SHAPELESS_NO_RETURN = register(
			"shapeless_no_return_craft", new ShapelessNoReturnRecipe.Serializer());

	public static final RecipeSerializer<CursedShapedRecipe> CURSED_SHAPED = register(
			"crafting_shaped_cursed", new CursedShapedRecipe.Serializer());

	private EnigmaticRecipes() {

	}

	private static <T extends RecipeSerializer<?>> T register(String name, T serializer) {
		Registry.register(BuiltInRegistries.RECIPE_SERIALIZER, ModRegistration.id(name), serializer);
		return serializer;
	}

	public static void init() {
		// Touches the class so the serializers are registered during mod initialisation.
	}

}
