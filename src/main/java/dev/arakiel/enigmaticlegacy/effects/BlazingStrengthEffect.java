package dev.arakiel.enigmaticlegacy.effects;

import net.minecraft.resources.ResourceLocation;
import dev.arakiel.enigmaticlegacy.EnigmaticLegacy;

import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

public class BlazingStrengthEffect extends MobEffect {

	public BlazingStrengthEffect() {
		super(MobEffectCategory.BENEFICIAL, 0xFF5000);
		this.addAttributeModifier(Attributes.ATTACK_DAMAGE,
				net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(EnigmaticLegacy.MODID,
						"blazing_strength_bonus"),
				0.0D, AttributeModifier.Operation.ADD_VALUE);
	}

}
