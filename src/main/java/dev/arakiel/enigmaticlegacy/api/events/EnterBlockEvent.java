package dev.arakiel.enigmaticlegacy.api.events;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import dev.arakiel.enigmaticlegacy.api.events.PlayerEvent;

/**
 * Fired when player enters block.
 * Not cancelable, no result, fired on {@link MinecraftForge#EVENT_BUS}.
 * @author Aizistral
 */

public class EnterBlockEvent extends PlayerEvent {
	public final BlockState blockState;

	public EnterBlockEvent(Player player, BlockState blockState) {
		super(player);
		this.blockState = blockState;
	}

	public BlockState getBlockState() {
		return this.blockState;
	}
}
