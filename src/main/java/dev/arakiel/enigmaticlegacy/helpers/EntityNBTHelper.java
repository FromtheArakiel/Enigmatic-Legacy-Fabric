package dev.arakiel.enigmaticlegacy.helpers;

import dev.arakiel.enigmaticlegacy.component.PersistentEntityData;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;

/**
 * Access to the persistent data tag of an entity, replacing the Forge hook of the original.
 */

public final class EntityNBTHelper {

	private EntityNBTHelper() {

	}

	public static CompoundTag get(Entity entity) {
		return PersistentEntityData.get(entity);
	}

}
