package dev.arakiel.enigmaticlegacy.effects;

import net.minecraft.resources.ResourceLocation;
import dev.arakiel.enigmaticlegacy.api.generic.SubscribeConfig;
import dev.arakiel.enigmaticlegacy.config.EnigmaticConfig;
import com.google.common.collect.ImmutableList;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

import java.util.List;
import java.util.Map;

public class GrowingHungerEffect extends MobEffect {
    public static double damageBoost;
    public static double exhaustionGain;
    public static int ticksPerLevel;

    @SubscribeConfig(receiveClient = true)
    public static void onConfig(EnigmaticConfig.Builder builder) {
        builder.pushPrefix("GrowingHunger");

        if (!builder.isClient()) {
            damageBoost = builder
                    .comment("Damage boost granted by the Growing Hunger, per level of effect.")
                    .max(100)
                    .getDouble("DamageBoost", 0.1);

            exhaustionGain = builder
                    .comment("Exhaustion applied by Growing Hunger every 4 ticks, per level of effect.")
                    .getDouble("ExhaustionGain", 0.5);

            ticksPerLevel = builder
                    .comment("How lock the The Voracious Pan needs to be held, in ticks, to increase the strength "
                        + "of the Growing Hunger effect by one level.")
                    .getInt("TicksPerLevel", 300);
        }

        builder.popPrefix();
    }

    public GrowingHungerEffect() {
        super(MobEffectCategory.BENEFICIAL, 0xBD1BE5);
        this.addAttributeModifier(Attributes.ATTACK_DAMAGE, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(dev.arakiel.enigmaticlegacy.EnigmaticLegacy.MODID, "c281d54f-3277-4e4c-899e-c27f4f697b24"),
                damageBoost, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
    }

    @Override
    public boolean applyEffectTick(LivingEntity living, int amplifier) {
        if (living instanceof ServerPlayer player) {
            player.causeFoodExhaustion((float) (exhaustionGain * (1 + amplifier)));
        }

        return true;
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return duration % 4 == 0;
    }

}
