package dev.arakiel.enigmaticlegacy.client;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import dev.arakiel.enigmaticlegacy.EnigmaticLegacy;
import dev.arakiel.enigmaticlegacy.proxy.ClientProxy;
import dev.arakiel.enigmaticlegacy.registries.EnigmaticItems;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/**
 * Client models that replace an item model in every non-GUI display context.
 *
 * <p>This mirrors the source project's separate-transforms models with the same approach used by
 * the Twilight Delight wrought-iron sword: the normal item model remains responsible for GUI
 * rendering, while this registry supplies explicitly loaded models for held and placed contexts.
 */
public final class ClientHeldItemModels {
	private static final Map<Item, ResourceLocation> HELD_MODELS = new LinkedHashMap<>();
	private static final ResourceLocation ELDRITCH_PAN_IDLE_HAND = id("item/eldritch_pan_idle_hand");
	private static final ResourceLocation ELDRITCH_PAN_BLOCKING_HAND = id("item/eldritch_pan_blocking_hand");
	private static final ResourceLocation INFERNAL_SHIELD_IDLE_HAND = id("item/infernal_shield_idle_hand");
	private static final ResourceLocation INFERNAL_SHIELD_BLOCKING_HAND = id("item/infernal_shield_blocking_hand");
	private static final List<ResourceLocation> INFINITUM_HAND_MODELS = List.of(
			id("item/the_infinitum_0_hand"),
			id("item/the_infinitum_1_hand"),
			id("item/the_infinitum_2_hand")
	);

	private ClientHeldItemModels() {
	}

	public static void register() {
		HELD_MODELS.put(EnigmaticItems.ANIMAL_GUIDEBOOK, id("item/animal_guidebook_hand"));
		HELD_MODELS.put(EnigmaticItems.HUNTER_GUIDEBOOK, id("item/hunter_guidebook_hand"));
		HELD_MODELS.put(EnigmaticItems.THE_ACKNOWLEDGMENT, id("item/the_acknowledgment_hand"));
		HELD_MODELS.put(EnigmaticItems.THE_CUBE, id("item/the_cube_hand"));
		HELD_MODELS.put(EnigmaticItems.THE_INFINITUM, INFINITUM_HAND_MODELS.get(0));
		HELD_MODELS.put(EnigmaticItems.THE_TWIST, id("item/the_twist_hand"));
		HELD_MODELS.put(EnigmaticItems.ELDRITCH_PAN, ELDRITCH_PAN_IDLE_HAND);
		HELD_MODELS.put(EnigmaticItems.INFERNAL_SHIELD, INFERNAL_SHIELD_IDLE_HAND);

		ModelLoadingPlugin.register(context -> {
			context.addModels(HELD_MODELS.values());
			context.addModels(INFINITUM_HAND_MODELS);
			context.addModels(
					ELDRITCH_PAN_IDLE_HAND,
					ELDRITCH_PAN_BLOCKING_HAND,
					INFERNAL_SHIELD_IDLE_HAND,
					INFERNAL_SHIELD_BLOCKING_HAND
			);
		});
	}

	public static BakedModel select(
			BakedModel original,
			ItemStack stack,
			ItemDisplayContext context
	) {
		if (context == ItemDisplayContext.GUI || stack.isEmpty()) {
			return original;
		}

		ResourceLocation selected = heldModel(stack);
		if (selected == null) {
			return original;
		}

		return Minecraft.getInstance().getModelManager().getModel(selected);
	}

	private static ResourceLocation heldModel(ItemStack stack) {
		if (stack.is(EnigmaticItems.THE_INFINITUM)) {
			int state = EnigmaticLegacy.PROXY instanceof ClientProxy proxy
					? proxy.getInfinitumModelState(stack)
					: 0;
			return INFINITUM_HAND_MODELS.get(Math.clamp(state, 0, INFINITUM_HAND_MODELS.size() - 1));
		}
		if (stack.is(EnigmaticItems.ELDRITCH_PAN)) {
			return isBlocking(stack) ? ELDRITCH_PAN_BLOCKING_HAND : ELDRITCH_PAN_IDLE_HAND;
		}
		if (stack.is(EnigmaticItems.INFERNAL_SHIELD)) {
			return isBlocking(stack) ? INFERNAL_SHIELD_BLOCKING_HAND : INFERNAL_SHIELD_IDLE_HAND;
		}
		return HELD_MODELS.get(stack.getItem());
	}

	private static boolean isBlocking(ItemStack stack) {
		if (stack.getEntityRepresentation() instanceof LivingEntity living) {
			return living.isUsingItem() && living.getUseItem() == stack;
		}

		Player player = Minecraft.getInstance().player;
		return player != null
				&& player.isUsingItem()
				&& (player.getMainHandItem() == stack || player.getOffhandItem() == stack);
	}

	private static ResourceLocation id(String path) {
		return ResourceLocation.fromNamespaceAndPath(EnigmaticLegacy.MODID, path);
	}
}
