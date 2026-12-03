package dev.arakiel.enigmaticlegacy.packets.clients;

import net.minecraft.world.entity.player.Player;
import dev.arakiel.enigmaticlegacy.api.client.ClientBridge;
import java.util.function.Supplier;

import dev.arakiel.enigmaticlegacy.handlers.SuperpositionHandler;

import net.minecraft.network.FriendlyByteBuf;
import dev.arakiel.enigmaticlegacy.api.network.NetworkEvent;

/**
 * Packet for setting the player to look at specific point in space,
 * defined by absolute x/y/z coordinates.
 * @author Integral
 */

public class PacketPlayerSetlook {
	
	private double x;
	private double y;
	private double z;

	  public PacketPlayerSetlook(double x, double y, double z) {
	    this.x = x;
	    this.y = y;
	    this.z = z;
	  }

	  public static void encode(PacketPlayerSetlook msg, FriendlyByteBuf buf) {
	     buf.writeDouble(msg.x);
	     buf.writeDouble(msg.y);
	     buf.writeDouble(msg.z);
	  }

	  public static PacketPlayerSetlook decode(FriendlyByteBuf buf) {
	     return new PacketPlayerSetlook(buf.readDouble(), buf.readDouble(), buf.readDouble());
	  }


	  public static void handle(PacketPlayerSetlook msg, Supplier<NetworkEvent.Context> ctx) {

		    ctx.get().enqueueWork(() -> {
		    	Player player = dev.arakiel.enigmaticlegacy.api.client.ClientBridge.getClientPlayer();
		    	if (player == null) {
		    		return;
		    	}
		    	
		    	SuperpositionHandler.lookAt(msg.x, msg.y, msg.z, player);
		      	
		    });
		    ctx.get().setPacketHandled(true);
	  }

}
