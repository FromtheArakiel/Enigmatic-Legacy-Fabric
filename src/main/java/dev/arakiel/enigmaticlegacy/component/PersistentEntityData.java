package dev.arakiel.enigmaticlegacy.component;

import dev.arakiel.gemini.component.Component;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;

/**
 * Structured replacement for the old free-form persistent entity attachment.
 */
public final class PersistentEntityData implements Component {
	private final CompoundTag data = new CompoundTag();

	public static CompoundTag get(Entity entity) {
		return EnigmaticComponents.persistentEntityData().get(entity).data;
	}

	@Override
	public void readFromNbt(CompoundTag tag, HolderLookup.Provider registries) {
		CompoundTag stored = tag.getCompound("data");
		data.getAllKeys().clear();
		data.merge(stored.copy());
	}

	@Override
	public void writeToNbt(CompoundTag tag, HolderLookup.Provider registries) {
		tag.put("data", data.copy());
	}

}
