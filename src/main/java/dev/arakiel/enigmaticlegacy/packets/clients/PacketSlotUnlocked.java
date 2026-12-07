package dev.arakiel.enigmaticlegacy.packets.clients;

import dev.arakiel.enigmaticlegacy.proxy.ClientRuntime;
import java.util.function.Supplier;

import dev.arakiel.enigmaticlegacy.EnigmaticLegacy;
import dev.arakiel.enigmaticlegacy.api.network.NetworkEvent;
import net.minecraft.network.FriendlyByteBuf;

/**
 * Packet for displaying a toast when a special curio slot is unlocked.
 * @author Integral
 */

public class PacketSlotUnlocked {
	private String type = "";

	public PacketSlotUnlocked(String type) {
		this.type = type;
	}

	public static void encode(PacketSlotUnlocked msg, FriendlyByteBuf buf) {
		buf.writeUtf(msg.type);
	}

	public static PacketSlotUnlocked decode(FriendlyByteBuf buf) {
		return new PacketSlotUnlocked(buf.readUtf());
	}

	public static void handle(PacketSlotUnlocked msg, Supplier<NetworkEvent.Context> ctx) {
		ctx.get().enqueueWork(() -> ClientRuntime.INSTANCE.handleSlotUnlocked(msg.type));
		ctx.get().setPacketHandled(true);
	}

}
