package dev.arakiel.enigmaticlegacy.triggers;

import java.util.Optional;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import dev.arakiel.enigmaticlegacy.items.RevelationTome;
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.EntityPredicate;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.server.level.ServerPlayer;

/**
 * Special trigger that activates when a player gains revelation points.
 * @author Integral
 */

public class RevelationGainTrigger extends SimpleCriterionTrigger<RevelationGainTrigger.Instance> {
	public static final RevelationGainTrigger INSTANCE = new RevelationGainTrigger();

	private RevelationGainTrigger() {

	}

	@Override
	public Codec<Instance> codec() {
		return Instance.CODEC;
	}

	public void trigger(ServerPlayer player, RevelationTome.TomeType type, int amount) {
		this.trigger(player, instance -> instance.test(type, amount));
	}

	public record Instance(Optional<ContextAwarePredicate> player, Optional<String> revelationType,
			Optional<Integer> requiredAmount) implements SimpleCriterionTrigger.SimpleInstance {
		public static final Codec<Instance> CODEC = RecordCodecBuilder.create(builder -> builder.group(
				EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("player").forGetter(Instance::player),
				Codec.STRING.optionalFieldOf("point_type").forGetter(Instance::revelationType),
				Codec.INT.optionalFieldOf("point_amount").forGetter(Instance::requiredAmount))
				.apply(builder, Instance::new));

		boolean test(RevelationTome.TomeType type, int count) {
			boolean typeMatches = this.revelationType
					.map(value -> RevelationTome.TomeType.resolveType(value).equals(type)).orElse(true);
			boolean amountMatches = this.requiredAmount.map(value -> count >= value).orElse(true);

			return typeMatches && amountMatches;
		}
	}

}
