package dev.arakiel.enigmaticlegacy.triggers;

import java.util.Optional;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.EntityPredicate;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.server.level.ServerPlayer;

/**
 * Special trigger that activates when a player drinks from the Unholy Grail.
 * @author Integral
 */

public class UseUnholyGrailTrigger extends SimpleCriterionTrigger<UseUnholyGrailTrigger.Instance> {
	public static final UseUnholyGrailTrigger INSTANCE = new UseUnholyGrailTrigger();

	private UseUnholyGrailTrigger() {

	}

	@Override
	public Codec<Instance> codec() {
		return Instance.CODEC;
	}

	public void trigger(ServerPlayer player, boolean isTheWorthyOne) {
		this.trigger(player, instance -> instance.test(isTheWorthyOne));
	}

	public record Instance(Optional<ContextAwarePredicate> player, Optional<Boolean> isTheWorthyOne)
			implements SimpleCriterionTrigger.SimpleInstance {
		public static final Codec<Instance> CODEC = RecordCodecBuilder.create(builder -> builder.group(
				EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("player").forGetter(Instance::player),
				Codec.BOOL.optionalFieldOf("is_the_worthy_one").forGetter(Instance::isTheWorthyOne))
				.apply(builder, Instance::new));

		boolean test(boolean worthy) {
			return this.isTheWorthyOne.map(value -> value.booleanValue() == worthy).orElse(true);
		}
	}

}
