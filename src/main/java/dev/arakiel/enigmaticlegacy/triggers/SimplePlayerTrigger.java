package dev.arakiel.enigmaticlegacy.triggers;

import java.util.Optional;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.EntityPredicate;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.server.level.ServerPlayer;

/**
 * Base of the triggers of the mod that only depend on the player predicate, which is how the
 * criterion triggers of 1.21 are shaped.
 */

public abstract class SimplePlayerTrigger<T extends SimpleCriterionTrigger.SimpleInstance>
		extends SimpleCriterionTrigger<T> {

	public void trigger(ServerPlayer player) {
		this.trigger(player, instance -> true);
	}

	public record Instance(Optional<ContextAwarePredicate> player) implements SimpleCriterionTrigger.SimpleInstance {
		public static final Codec<Instance> CODEC = RecordCodecBuilder.create(builder -> builder.group(
				EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("player").forGetter(Instance::player))
				.apply(builder, Instance::new));
	}

}
