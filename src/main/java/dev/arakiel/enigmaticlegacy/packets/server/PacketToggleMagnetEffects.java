package dev.arakiel.enigmaticlegacy.packets.server;

import java.util.function.Supplier;

import dev.arakiel.enigmaticlegacy.objects.TransientPlayerData;

import net.minecraft.ChatFormatting;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import dev.arakiel.enigmaticlegacy.api.network.NetworkEvent;

/**
 * Packet for toggling magnet rings effects.
 * @author Integral
 */

public class PacketToggleMagnetEffects {

	public PacketToggleMagnetEffects() {
		// NO-OP
	}

	public static void encode(PacketToggleMagnetEffects msg, FriendlyByteBuf buf) {
		// NO-OP
	}

	public static PacketToggleMagnetEffects decode(FriendlyByteBuf buf) {
		return new PacketToggleMagnetEffects();
	}

	public static void handle(PacketToggleMagnetEffects msg, Supplier<NetworkEvent.Context> ctx) {
		ctx.get().enqueueWork(() -> {
			ServerPlayer playerServ = ctx.get().getSender();
			TransientPlayerData data = TransientPlayerData.get(playerServ);

			boolean disabled = !data.getDisabledMagnetRingEffects();
			data.setDisabledMagnetRingEffects(disabled);
			data.syncToAllClients();
			playerServ.displayClientMessage(Component.translatable(disabled
					? "message.enigmaticlegacy.magnetRingDisabled"
					: "message.enigmaticlegacy.magnetRingEnabled").withStyle(ChatFormatting.YELLOW), false);
		});

		ctx.get().setPacketHandled(true);
	}

}
