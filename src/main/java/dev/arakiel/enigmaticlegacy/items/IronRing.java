package dev.arakiel.enigmaticlegacy.items;

import net.minecraft.core.Holder;
import java.util.UUID;

import dev.arakiel.enigmaticlegacy.EnigmaticLegacy;
import dev.arakiel.enigmaticlegacy.items.generic.ItemBaseCurio;
import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import dev.arakiel.curiosfabric.api.SlotContext;

public class IronRing extends ItemBaseCurio {

	public IronRing() {
		super(ItemBaseCurio.getDefaultProperties());
	}

	@Override
	public Multimap<Holder<Attribute>, AttributeModifier> getAttributeModifiers(SlotContext slotContext, ResourceLocation id, ItemStack stack) {
		Multimap<Holder<Attribute>, AttributeModifier> atts = HashMultimap.create();
		atts.put(Attributes.ARMOR, new AttributeModifier(ResourceLocation.fromNamespaceAndPath(EnigmaticLegacy.MODID, "armor_bonus"), 1.0, AttributeModifier.Operation.ADD_VALUE));

		return atts;
	}

}
