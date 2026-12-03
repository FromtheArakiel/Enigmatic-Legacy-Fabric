package dev.arakiel.enigmaticlegacy.packets.server;

import java.util.function.Supplier;

import dev.arakiel.enigmaticlegacy.EnigmaticLegacy;
import dev.arakiel.enigmaticlegacy.handlers.SuperpositionHandler;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import dev.arakiel.enigmaticlegacy.api.network.NetworkEvent;

/**
 * Packet for opening Ender Chest inventory to a player.
 * @author Integral
 */

public class PacketEnchantingGUI {

	public PacketEnchantingGUI() {
		// NO-OP
	}

	public static void encode(PacketEnchantingGUI msg, FriendlyByteBuf buf) {
		// NO-OP
	}

	public static PacketEnchantingGUI decode(FriendlyByteBuf buf) {
		return new PacketEnchantingGUI();
	}

	public static void handle(PacketEnchantingGUI msg, Supplier<NetworkEvent.Context> ctx) {
		ctx.get().enqueueWork(() -> {
			SuperpositionHandler.grantAdvancement(ctx.get().getSender(), ResourceLocation.fromNamespaceAndPath(EnigmaticLegacy.MODID, "book/enchantments/generic"));
		});
		ctx.get().setPacketHandled(true);
	}

}
