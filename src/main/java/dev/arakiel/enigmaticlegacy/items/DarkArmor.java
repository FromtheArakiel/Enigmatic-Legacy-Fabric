package dev.arakiel.enigmaticlegacy.items;

import org.jetbrains.annotations.NotNull;

import dev.arakiel.enigmaticlegacy.EnigmaticLegacy;
import dev.arakiel.enigmaticlegacy.items.generic.ItemBaseArmor;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.core.Holder;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;

public class DarkArmor extends ItemBaseArmor {
	public final String TEXTURE = EnigmaticLegacy.MODID + ":textures/models/armor/dark_armor.png";

	public DarkArmor(net.minecraft.core.Holder<ArmorMaterial> materialIn, ArmorItem.Type slot) {
		super(materialIn, slot, ItemBaseArmor.getDefaultProperties().rarity(Rarity.RARE).fireResistant());
	}

	@Override
	public CreativeModeTab getCreativeTab() {
		return null;
	}

	/*
	@Override
	public HumanoidModel<?> provideArmorModelForSlot(EquipmentSlot slot, HumanoidModel<?> original) {
		DarkArmorModel model = new DarkArmorModel(slot);
		return model;
	}
	 */

}
