package dev.arakiel.enigmaticlegacy.items.generic;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import dev.arakiel.enigmaticlegacy.EnigmaticLegacy;
import dev.arakiel.enigmaticlegacy.api.items.ICreativeTabMember;
import dev.arakiel.enigmaticlegacy.registries.EnigmaticTabs;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.core.Holder;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;

@SuppressWarnings("deprecation")
public abstract class ItemBaseArmor extends ArmorItem implements ICreativeTabMember {
	public ItemBaseArmor(Holder<ArmorMaterial> materialIn, ArmorItem.Type slot, Properties builder) {
		super(materialIn, slot, builder);
	}

	public ItemBaseArmor(Holder<ArmorMaterial> materialIn, ArmorItem.Type slot) {
		this(materialIn, slot, ItemBaseArmor.getDefaultProperties());
	}

	public boolean hasFullSet(@NotNull Player player) {
		if (player == null)
			return false;

		for (ItemStack stack : player.getArmorSlots()) {
			if (!(stack.getItem().getClass() == this.getClass()))
				return false;
		}

		return true;
	}

	@Override
	public CreativeModeTab getCreativeTab() {
		return EnigmaticTabs.MAIN;
	}

	public static Properties getDefaultProperties() {
		Properties props = new Item.Properties();

		props.stacksTo(1);
		props.rarity(Rarity.COMMON);

		return props;
	}

}
