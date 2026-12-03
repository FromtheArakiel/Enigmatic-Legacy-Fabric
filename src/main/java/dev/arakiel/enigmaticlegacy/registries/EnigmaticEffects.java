package dev.arakiel.enigmaticlegacy.registries;

import dev.arakiel.enigmaticlegacy.effects.BlazingStrengthEffect;
import dev.arakiel.enigmaticlegacy.effects.GrowingBloodlustEffect;
import dev.arakiel.enigmaticlegacy.effects.GrowingHungerEffect;
import dev.arakiel.enigmaticlegacy.effects.MoltenHeartEffect;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;

public class EnigmaticEffects {
	public static final Holder<MobEffect> BLAZING_STRENGTH = register("blazing_strength", BlazingStrengthEffect::new);

	public static final Holder<MobEffect> MOLTEN_HEART = register("molten_heart", MoltenHeartEffect::new);

	public static final Holder<MobEffect> GROWING_HUNGER = register("growing_hunger", GrowingHungerEffect::new);

	public static final Holder<MobEffect> GROWING_BLOODLUST = register("growing_bloodlust", GrowingBloodlustEffect::new);

	private static Holder<MobEffect> register(String name, java.util.function.Supplier<? extends MobEffect> supplier) {
		MobEffect effect = supplier.get();
		net.minecraft.core.Registry.register(BuiltInRegistries.MOB_EFFECT, ModRegistration.id(name), effect);
		return BuiltInRegistries.MOB_EFFECT.wrapAsHolder(effect);
	}

	private EnigmaticEffects() {

	}

}
