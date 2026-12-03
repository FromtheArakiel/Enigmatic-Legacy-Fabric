package dev.arakiel.enigmaticlegacy.effects;

import net.minecraft.resources.ResourceLocation;
import dev.arakiel.enigmaticlegacy.api.generic.SubscribeConfig;
import dev.arakiel.enigmaticlegacy.config.EnigmaticConfig;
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

    @SubscribeConfig(receiveClient = true)
    public static void onConfig(EnigmaticConfig.Builder builder) {
        builder.pushPrefix("GrowingBloodlust");

        if (!builder.isClient()) {
            damageBoost = builder
                    .comment("Damage boost granted by the Growing Bloodlust, per level of effect.")
                    .max(100)
                    .getDouble("DamageBoost", 0.05);

            lifestealBoost = builder
                    .comment("Lifesteal granted by the Growing Bloodlust, per level of effect.")
                    .max(100)
                    .getDouble("LifestealBoost", 0.025);

            healthLossTicks = builder
                    .comment("How often the player loses 1 HP at level one of Growing Bloodlust, in ticks.")
                    .getInt("HealthLossTicks", 160);

            healthLossLimit = builder
                    .comment("How much health Growing Bloodlust leaves the player with, as a fraction of max health.")
                    .getDouble("HealthLossLimit", 0.3);

            ticksPerLevel = builder
                    .comment("How lock the The Voracious Pan needs to be held, in ticks, to increase the strength "
                            + "of the Growing Bloodlust effect by one level.")
                    .getInt("TicksPerLevel", 300);
        }

        builder.popPrefix();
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
