package dev.arakiel.enigmaticlegacy.api.events;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import dev.arakiel.enigmaticlegacy.api.events.PlayerEvent;

/**
 * Fired when player activates vanilla End Portal.
 * Not cancelable, no result, fired on {@link MinecraftForge#EVENT_BUS}.
 * @author Aizistral
 */

public class EndPortalActivatedEvent extends PlayerEvent {
	public final BlockPos pos;

	public EndPortalActivatedEvent(Player player, BlockPos pos) {
		super(player);
		this.pos = pos;
	}

	public BlockPos getPos() {
		return this.pos;
	}
}
