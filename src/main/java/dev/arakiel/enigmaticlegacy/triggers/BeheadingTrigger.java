package dev.arakiel.enigmaticlegacy.triggers;

import java.util.Optional;

import com.mojang.serialization.Codec;

import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.server.level.ServerPlayer;

/**
 * Special trigger that activates if a player successfully beheads a mob with the Axe of Executioner.
 * @author Integral
 */

public class BeheadingTrigger extends SimplePlayerTrigger<BeheadingTrigger.Instance> {
	public static final BeheadingTrigger INSTANCE = new BeheadingTrigger();

	private BeheadingTrigger() {

	}

	@Override
	public Codec<Instance> codec() {
		return Instance.CODEC;
	}

	public record Instance(Optional<ContextAwarePredicate> player) implements
			net.minecraft.advancements.critereon.SimpleCriterionTrigger.SimpleInstance {
		public static final Codec<Instance> CODEC = com.mojang.serialization.codecs.RecordCodecBuilder
				.create(builder -> builder.group(
						net.minecraft.advancements.critereon.EntityPredicate.ADVANCEMENT_CODEC
								.optionalFieldOf("player").forGetter(Instance::player))
						.apply(builder, Instance::new));
	}

}
