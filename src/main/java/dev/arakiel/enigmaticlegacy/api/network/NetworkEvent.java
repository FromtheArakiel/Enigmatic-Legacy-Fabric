package dev.arakiel.enigmaticlegacy.api.network;

import java.util.function.Consumer;

import net.minecraft.server.level.ServerPlayer;

/**
 * Stand-in for the Forge network event context, so the packet handlers kept their signature.
 */

public final class NetworkEvent {

	private NetworkEvent() {

	}

	public static final class Context {
		private final ServerPlayer sender;
		private final Consumer<Runnable> executor;

		public Context(ServerPlayer sender, Consumer<Runnable> executor) {
			this.sender = sender;
			this.executor = executor;
		}

		public void enqueueWork(Runnable runnable) {
			this.executor.accept(runnable);
		}

		public ServerPlayer getSender() {
			return this.sender;
		}

		public void setPacketHandled(boolean handled) {
			// The dispatcher already scheduled this packet for handling.
		}

	}

}
