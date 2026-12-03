package dev.arakiel.enigmaticlegacy.api.network;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.function.Supplier;

import dev.arakiel.enigmaticlegacy.registries.ModRegistration;
import dev.arakiel.gemini.network.GeminiNetwork;
import dev.arakiel.gemini.network.NetworkChannel;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Enigmatic Legacy's packet catalogue backed by a typed Gemini network channel.
 */
public final class EnigmaticNetwork {
	private static final NetworkChannel CHANNEL = GeminiNetwork.channel(ModRegistration.id("packets")).required();
	private static final Map<Class<?>, Entry<?>> BY_CLASS = new HashMap<>();

	private EnigmaticNetwork() {

	}

	@FunctionalInterface
	public interface Encoder<T> {
		void encode(T message, FriendlyByteBuf buffer);
	}

	@FunctionalInterface
	public interface Decoder<T> {
		T decode(FriendlyByteBuf buffer);
	}

	@FunctionalInterface
	public interface Handler<T> {
		void handle(T message, Supplier<NetworkEvent.Context> context);
	}

	private record Entry<T>(Class<T> type, Encoder<T> encoder, Decoder<T> decoder, Handler<T> handler) {

	}

	public static <T> void register(String name, Class<T> type, Encoder<T> encoder, Decoder<T> decoder,
			Handler<T> handler) {
		if (BY_CLASS.containsKey(type)) {
			throw new IllegalStateException("Duplicate packet registration: " + name);
		}

		Entry<T> entry = new Entry<>(type, encoder, decoder, handler);
		String path = name.toLowerCase(Locale.ROOT);
		StreamCodec<RegistryFriendlyByteBuf, T> codec = StreamCodec.of(
				(buffer, message) -> entry.encoder().encode(message, buffer),
				buffer -> entry.decoder().decode(buffer));

		CHANNEL.registerClientbound(path, type, codec,
				message -> entry.handler().handle(message, () -> new NetworkEvent.Context(null, Runnable::run)));
		CHANNEL.registerServerbound(path, type, codec,
				(message, player) -> player.server.execute(() -> entry.handler().handle(message,
						() -> new NetworkEvent.Context(player, Runnable::run))));
		BY_CLASS.put(type, entry);
	}

	public static void init() {
		CHANNEL.freeze();
	}

	public static void sendToPlayer(ServerPlayer player, Object message) {
		CHANNEL.sendTo(player, message);
	}

	public static void sendToAll(Object message) {
		MinecraftServer server = EnigmaticServer.get();
		if (server != null) {
			CHANNEL.sendToAll(server, message);
		}
	}

	public static void sendNear(double x, double y, double z, double radius, ResourceKey<Level> dimension,
			Object message) {
		MinecraftServer server = EnigmaticServer.get();
		if (server == null || dimension == null) {
			return;
		}
		ServerLevel level = server.getLevel(dimension);
		if (level != null) {
			CHANNEL.sendToNear(level, new Vec3(x, y, z), radius, message);
		}
	}

	public static void sendToServer(Object message) {
		if (GeminiNetwork.canSendToServer(CHANNEL)) {
			CHANNEL.sendToServer(message);
		}
	}

}
