package dev.arakiel.enigmaticlegacy.api.materials;

import java.util.Map;
import java.util.Objects;

import dev.arakiel.enigmaticlegacy.EnigmaticLegacy;
import dev.arakiel.enigmaticlegacy.etherium.core.IEtheriumConfig;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.core.Holder;
import net.minecraft.world.item.ArmorMaterial;

/**
 * Armour materials of the mod. {@code ArmorMaterial} became a record in 1.21, so the material is
 * built here instead of being implemented by an enum.
 */

public final class EnigmaticArmorMaterials {
	private static IEtheriumConfig etheriumConfig;

	public static final ArmorMaterial ETHERIUM = new ArmorMaterial(
			Map.of(ArmorItem.Type.HELMET, 4, ArmorItem.Type.CHESTPLATE, 7,
					ArmorItem.Type.LEGGINGS, 9, ArmorItem.Type.BOOTS, 4),
			24, SoundEvents.ARMOR_EQUIP_IRON, () -> EnigmaticArmorMaterials.getEtheriumConfig().getRepairMaterial(),
			java.util.List.of(new ArmorMaterial.Layer(
					ResourceLocation.fromNamespaceAndPath(EnigmaticLegacy.MODID, "etherium"))),
			4F, 0F);

	private EnigmaticArmorMaterials() {

	}

	public static IEtheriumConfig getEtheriumConfig() {
		return etheriumConfig;
	}

	public static void setEtheriumConfig(IEtheriumConfig config) {
		etheriumConfig = Objects.requireNonNull(config);
	}

}
