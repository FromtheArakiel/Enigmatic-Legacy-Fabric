package dev.arakiel.enigmaticlegacy.api.client;

import java.util.function.IntSupplier;
import java.util.function.Supplier;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * Common side access point to the handful of client facilities the shared code needs. The client
 * entrypoint fills these in; on a dedicated server they stay inert.
 */

public final class ClientBridge {
	public static final int PARTICLES_ALL = 0;
	public static final int PARTICLES_DECREASED = 1;
	public static final int PARTICLES_MINIMAL = 2;

	public static Supplier<Player> playerSupplier = () -> null;
	public static Supplier<Level> levelSupplier = () -> null;
	public static IntSupplier particleSetting = () -> PARTICLES_ALL;
	public static java.util.function.BooleanSupplier jumpDown = () -> false;

	private ClientBridge() {

	}

	public static Player getClientPlayer() {
		return playerSupplier.get();
	}

	public static Level getClientLevel() {
		return levelSupplier.get();
	}

	public static int getParticleSetting() {
		return particleSetting.getAsInt();
	}

	public static boolean isJumpDown() {
		return jumpDown.getAsBoolean();
	}

}
