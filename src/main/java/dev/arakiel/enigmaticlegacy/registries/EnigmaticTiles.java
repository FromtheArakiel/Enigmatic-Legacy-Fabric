package dev.arakiel.enigmaticlegacy.registries;

import java.util.Set;

import dev.arakiel.enigmaticlegacy.blocks.TileEndAnchor;
import dev.arakiel.gemini.registration.annotations.AssignedName;
import dev.arakiel.gemini.registration.container.BlockEntityRegistryContainer;
import net.minecraft.world.level.block.entity.BlockEntityType;

public class EnigmaticTiles implements BlockEntityRegistryContainer {
	@AssignedName("tile_end_anchor")
	public static final BlockEntityType<TileEndAnchor> END_ANCHOR =
			new BlockEntityType<>(TileEndAnchor::new, Set.of(EnigmaticBlocks.END_ANCHOR), null);

	private EnigmaticTiles() {

	}

}
