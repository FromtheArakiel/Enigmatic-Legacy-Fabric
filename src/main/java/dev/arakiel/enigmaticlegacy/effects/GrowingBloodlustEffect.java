package dev.arakiel.enigmaticlegacy.effects;

import dev.arakiel.enigmaticlegacy.config.EnigmaticConfigDefinitions.Common;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import dev.arakiel.gemini.util.GeminiLivingEntity;

public class GrowingBloodlustEffect extends MobEffect {
    public static double damageBoost;
    public static double lifestealBoost;
    public static double healthLossLimit;
    public static int healthLossTicks;
    public static int ticksPerLevel;

    public static void onConfig(Common config) {
        damageBoost = config.GrowingBloodlustDamageBoost;
        lifestealBoost = config.GrowingBloodlustLifestealBoost;
        healthLossTicks = config.GrowingBloodlustHealthLossTicks;
        healthLossLimit = config.GrowingBloodlustHealthLossLimit;
        ticksPerLevel = config.GrowingBloodlustTicksPerLevel;
    }

    public GrowingBloodlustEffect() {
        super(MobEffectCategory.BENEFICIAL, 0xC30018);
        this.addAttributeModifier(Attributes.ATTACK_DAMAGE, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(dev.arakiel.enigmaticlegacy.EnigmaticLegacy.MODID, "d88f6930-fefb-4bf7-a418-f368458355ff"),
                damageBoost, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
    }

    @Override
    public boolean applyEffectTick(LivingEntity living, int amplifier) {
        if (living instanceof ServerPlayer player && !player.isCreative() && !player.isSpectator()) {
            if (GeminiLivingEntity.healthPercent(player) > healthLossLimit) {
                player.setHealth(player.getHealth() - 1);
            }
        }

        return true;
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        int period = healthLossTicks / (1 + amplifier);
        return duration % period == 0;
    }

}
