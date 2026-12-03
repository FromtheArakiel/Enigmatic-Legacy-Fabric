package dev.arakiel.enigmaticlegacy.api.network;

import java.util.List;
import java.util.UUID;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

/**
 * Keeps track of the running server, replacing the static hooks the original mod used.
 */

public final class EnigmaticServer {
	private static MinecraftServer server;

	private EnigmaticServer() {

	}

	public static void set(MinecraftServer current) {
		server = current;
	}

	public static MinecraftServer get() {
		return server;
	}

	public static List<ServerPlayer> getPlayers() {
		return server == null ? List.of() : server.getPlayerList().getPlayers();
	}

	public static ServerPlayer getPlayer(UUID playerID) {
		return server == null ? null : server.getPlayerList().getPlayer(playerID);
	}

}
