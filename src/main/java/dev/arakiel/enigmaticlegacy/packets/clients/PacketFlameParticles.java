package dev.arakiel.enigmaticlegacy.packets.clients;

import net.minecraft.world.entity.player.Player;
import dev.arakiel.enigmaticlegacy.api.client.ClientBridge;
import java.util.Random;
import java.util.function.Supplier;

import dev.arakiel.enigmaticlegacy.items.AstralBreaker;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.FriendlyByteBuf;
import dev.arakiel.enigmaticlegacy.api.network.NetworkEvent;

/**
 * Packet for bursting out a bunch of flame breath particles.
 * @author Integral
 */

public class PacketFlameParticles {
	public static final Random random = new Random();

	private double x;
	private double y;
	private double z;
	private int num;
	private boolean check;

	public PacketFlameParticles(double x, double y, double z, int number, boolean checkSettings) {
		this.x = x;
		this.y = y;
		this.z = z;
		this.num = number;
		this.check = checkSettings;
	}

	public static void encode(PacketFlameParticles msg, FriendlyByteBuf buf) {
		buf.writeDouble(msg.x);
		buf.writeDouble(msg.y);
		buf.writeDouble(msg.z);
		buf.writeInt(msg.num);
		buf.writeBoolean(msg.check);
	}

	public static PacketFlameParticles decode(FriendlyByteBuf buf) {
		return new PacketFlameParticles(buf.readDouble(), buf.readDouble(), buf.readDouble(), buf.readInt(), buf.readBoolean());
	}

	public static void handle(PacketFlameParticles msg, Supplier<NetworkEvent.Context> ctx) {
		if (AstralBreaker.flameParticlesToggle) {
			ctx.get().enqueueWork(() -> {
				Player player = dev.arakiel.enigmaticlegacy.api.client.ClientBridge.getClientPlayer();
				if (player == null) {
					return;
				}

				int amount = msg.num;
				float modifier = 1.0F;

				if (msg.check) {
					if (dev.arakiel.enigmaticlegacy.api.client.ClientBridge.getParticleSetting() == dev.arakiel.enigmaticlegacy.api.client.ClientBridge.PARTICLES_MINIMAL) {
						modifier = 0.10F;
					} else if (dev.arakiel.enigmaticlegacy.api.client.ClientBridge.getParticleSetting() == dev.arakiel.enigmaticlegacy.api.client.ClientBridge.PARTICLES_DECREASED) {
						modifier = 0.25F;
					} else {
						modifier = 0.35F;
					}
				}

				amount = (int) (amount * modifier);

				for (int counter = 0; counter <= amount; counter++) {
					player.level().addParticle(ParticleTypes.FLAME, true, msg.x + (Math.random() - 0.5), msg.y + (Math.random() - 0.5), msg.z + (Math.random() - 0.5), (Math.random() - 0.5D) * 0.1D, (Math.random() - 0.5D) * 0.1D, (Math.random() - 0.5D) * 0.1D);
				}

			});

			ctx.get().setPacketHandled(true);
		}
	}
}
