package dev.arakiel.enigmaticlegacy.registries;

import dev.arakiel.enigmaticlegacy.EnigmaticLegacy;
import dev.arakiel.enigmaticlegacy.entities.EnigmaticPotionEntity;
import dev.arakiel.enigmaticlegacy.entities.PermanentItemEntity;
import dev.arakiel.enigmaticlegacy.entities.UltimateWitherSkullEntity;
import dev.arakiel.gemini.registration.annotations.AssignedName;
import dev.arakiel.gemini.registration.container.EntityRegistryContainer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

public class EnigmaticEntities implements EntityRegistryContainer {
	public static final EntityType<PermanentItemEntity> PERMANENT_ITEM_ENTITY = register("permanent_item_entity",
			() -> EntityType.Builder.<PermanentItemEntity>of(PermanentItemEntity::new, MobCategory.MISC)
					.sized(0.25F, 0.25F)
					.clientTrackingRange(64)
					.updateInterval(2)
					.build());

	@AssignedName("enigmatic_potion_entity")
	public static final EntityType<EnigmaticPotionEntity> ENIGMATIC_POTION = register("enigmatic_potion_entity",
			() -> EntityType.Builder.<EnigmaticPotionEntity>of(EnigmaticPotionEntity::new, MobCategory.MISC)
					.sized(0.25F, 0.25F)
					.clientTrackingRange(64)
					.updateInterval(10)
					.build());

	@AssignedName("ultimate_wither_skull_entity")
	public static final EntityType<UltimateWitherSkullEntity> ULTIMATE_WITHER_SKULL = register(
			"ultimate_wither_skull_entity",
			() -> EntityType.Builder.<UltimateWitherSkullEntity>of(UltimateWitherSkullEntity::new, MobCategory.MISC)
					.sized(0.25F, 0.25F)
					.clientTrackingRange(64)
					.build());

	private static <T extends EntityType<?>> T register(String name, java.util.function.Supplier<T> supplier) {
		return supplier.get();
	}

	private EnigmaticEntities() {

	}

}
