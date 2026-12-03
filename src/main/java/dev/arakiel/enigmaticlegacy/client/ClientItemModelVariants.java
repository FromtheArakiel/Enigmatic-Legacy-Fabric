package dev.arakiel.enigmaticlegacy.client;

import java.util.Objects;

import dev.arakiel.enigmaticlegacy.EnigmaticLegacy;
import dev.arakiel.enigmaticlegacy.handlers.SuperpositionHandler;
import dev.arakiel.enigmaticlegacy.helpers.ItemNBTHelper;
import dev.arakiel.enigmaticlegacy.helpers.PotionHelper;
import dev.arakiel.enigmaticlegacy.items.EnigmaticAmulet;
import dev.arakiel.enigmaticlegacy.registries.EnigmaticItems;
import net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.ClampedItemPropertyFunction;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * Client-only item properties and tint providers from the source mod's client setup.
 */
public final class ClientItemModelVariants {
	private static final ResourceLocation AMULET_COLOR = id("enigmatic_amulet_color");
	private static final ResourceLocation EYE_ACTIVATED = id("enigmatic_eye_activated");
	private static final ResourceLocation COMPASS_ANGLE = id("angle");

	private static final CompassWobble COMPASS_WOBBLE = new CompassWobble(0.1);
	private static final CompassWobble COMPASS_RANDOM_WOBBLE = new CompassWobble(0.6);
	@Nullable
	private static BlockPos lastCompassTarget;

	private ClientItemModelVariants() {
	}

	public static void register() {
		ItemProperties.register(
				EnigmaticItems.ENIGMATIC_AMULET,
				AMULET_COLOR,
				(ClampedItemPropertyFunction) (stack, level, entity, seed) ->
						ItemNBTHelper.getFloat(stack, EnigmaticAmulet.amuletColorTag, 0F)
		);

		ItemProperties.register(
				EnigmaticItems.ENIGMATIC_EYE,
				EYE_ACTIVATED,
				(ClampedItemPropertyFunction) (stack, level, entity, seed) -> {
					if (!EnigmaticItems.ENIGMATIC_EYE.isDormant(stack)) {
						return 1F;
					}

					int animationTicks = ItemNBTHelper.getInt(stack, "ActivationAnimation", -1);
					if (animationTicks > -1) {
						return animationTicks > 2 ? 0.4F : 0.8F;
					}
					return 0F;
				}
		);

		ItemProperties.register(
				EnigmaticItems.SOUL_COMPASS,
				COMPASS_ANGLE,
				(ClampedItemPropertyFunction) ClientItemModelVariants::getCompassAngle
		);

		ColorProviderRegistry.ITEM.register(
				(stack, tintIndex) -> tintIndex > 0 ? -1 : PotionHelper.getColor(stack),
				EnigmaticItems.ULTIMATE_POTION,
				EnigmaticItems.ULTIMATE_POTION_SPLASH,
				EnigmaticItems.ULTIMATE_POTION_LINGERING,
				EnigmaticItems.COMMON_POTION,
				EnigmaticItems.COMMON_POTION_SPLASH,
				EnigmaticItems.COMMON_POTION_LINGERING
		);
	}

	private static float getCompassAngle(
			ItemStack stack,
			@Nullable ClientLevel level,
			@Nullable LivingEntity living,
			int seed
	) {
		Entity entity = living != null ? living : stack.getEntityRepresentation();
		if (entity == null) {
			return 0F;
		}

		if (level == null && entity.level() instanceof ClientLevel clientLevel) {
			level = clientLevel;
		}
		if (level == null) {
			return 0F;
		}

		BlockPos target = EnigmaticItems.SOUL_COMPASS.getNearestCrystal();
		updateCompassTarget(target);

		if (target == null || entity.position().distanceToSqr(
				target.getX() + 0.5D, entity.position().y, target.getZ() + 0.5D) < 1.0E-5F) {
			return randomAngle(level.getGameTime(), seed);
		}

		if (!(living instanceof Player player) || !player.isLocalPlayer()
				|| !SuperpositionHandler.isTheCursedOne(player)
				|| !SuperpositionHandler.hasExactStack(player, stack)
				|| level.getBiome(living.blockPosition()).is(Biomes.SOUL_SAND_VALLEY)) {
			return randomAngle(level.getGameTime(), seed);
		}

		double bodyRotation = Mth.positiveModulo(player.getYRot() / 360.0D, 1.0D);
		double angle = angleTo(Vec3.atCenterOf(target), entity) / ((float) Math.PI * 2F);

		if (COMPASS_WOBBLE.shouldUpdate(level.getGameTime())) {
			COMPASS_WOBBLE.update(level.getGameTime(), 0.5D - (bodyRotation - 0.25D));
		}

		return Mth.positiveModulo((float) (angle + COMPASS_WOBBLE.rotation), 1.0F);
	}

	private static void updateCompassTarget(@Nullable BlockPos target) {
		if (Objects.equals(lastCompassTarget, target)) {
			return;
		}

		if (target != null && lastCompassTarget != null) {
			COMPASS_WOBBLE.rotation = 1.0D;
			COMPASS_WOBBLE.deltaRotation = 0.3D;
		} else {
			COMPASS_WOBBLE.rotation = COMPASS_RANDOM_WOBBLE.rotation;
			COMPASS_WOBBLE.deltaRotation = COMPASS_RANDOM_WOBBLE.deltaRotation;
		}

		lastCompassTarget = target;
	}

	private static float randomAngle(long gameTime, int seed) {
		if (COMPASS_RANDOM_WOBBLE.shouldUpdate(gameTime)) {
			COMPASS_RANDOM_WOBBLE.update(gameTime, Math.random());
		}

		double randomAngle = COMPASS_RANDOM_WOBBLE.rotation + hash(seed) / 2.14748365E9F;
		return Mth.positiveModulo((float) randomAngle, 1.0F);
	}

	private static int hash(int value) {
		return value * 1327217883;
	}

	private static double angleTo(Vec3 position, Entity entity) {
		return Math.atan2(position.z() - entity.getZ(), position.x() - entity.getX());
	}

	private static ResourceLocation id(String path) {
		return ResourceLocation.fromNamespaceAndPath(EnigmaticLegacy.MODID, path);
	}

	private static final class CompassWobble {
		private final double needleMobility;
		private double rotation;
		private double deltaRotation;
		private long lastUpdateTick;

		private CompassWobble(double needleMobility) {
			this.needleMobility = needleMobility;
		}

		private boolean shouldUpdate(long gameTime) {
			return this.lastUpdateTick != gameTime;
		}

		private void update(long gameTime, double wobbleAmount) {
			this.lastUpdateTick = gameTime;
			double difference = wobbleAmount - this.rotation;
			difference = Mth.positiveModulo(difference + 0.5D, 1.0D) - 0.5D;
			this.deltaRotation += difference * this.needleMobility;
			this.deltaRotation *= 0.8D;
			this.rotation = Mth.positiveModulo(this.rotation + this.deltaRotation, 1.0D);
		}
	}
}
