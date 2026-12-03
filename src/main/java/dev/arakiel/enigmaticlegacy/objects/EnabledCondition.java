package dev.arakiel.enigmaticlegacy.objects;

import com.mojang.serialization.Codec;

import dev.arakiel.enigmaticlegacy.config.EnigmaticConfigHandler;
import dev.arakiel.enigmaticlegacy.registries.ModRegistration;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceCondition;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceConditionType;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceConditions;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;

/**
 * Condition that checks whether an item of the mod is enabled in the config. Used to disable the
 * recipes of items that the player turned off.
 * @author Integral
 */

public record EnabledCondition(ResourceLocation item) implements ResourceCondition {
	public static final Codec<EnabledCondition> CODEC = ResourceLocation.CODEC
			.xmap(EnabledCondition::new, EnabledCondition::item);

	public static final com.mojang.serialization.MapCodec<EnabledCondition> MAP_CODEC = CODEC.fieldOf("item");

	public static final ResourceConditionType<EnabledCondition> TYPE = ResourceConditionType
			.create(ModRegistration.id("is_enabled"), MAP_CODEC);

	public static void register() {
		ResourceConditions.register(TYPE);
	}

	@Override
	public ResourceConditionType<?> getType() {
		return TYPE;
	}

	@Override
	public boolean test(HolderLookup.Provider registryLookup) {
		Item item = BuiltInRegistries.ITEM.get(this.item);

		if (this.item.toString().equals(dev.arakiel.enigmaticlegacy.EnigmaticLegacy.MODID
				+ ":bonuswoolrecipes"))
			return EnigmaticConfigHandler.bonusWoolRecipesEnabled;
		else
			return EnigmaticConfigHandler.isItemEnabled(item);
	}

}
