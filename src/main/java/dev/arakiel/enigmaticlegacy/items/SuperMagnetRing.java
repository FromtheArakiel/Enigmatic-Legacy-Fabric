package dev.arakiel.enigmaticlegacy.items;

import dev.arakiel.enigmaticlegacy.api.items.TooltipItem;
import dev.arakiel.enigmaticlegacy.api.items.TooltipData;
import dev.arakiel.enigmaticlegacy.api.network.EnigmaticNetwork;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import dev.arakiel.enigmaticlegacy.EnigmaticLegacy;
import dev.arakiel.enigmaticlegacy.api.generic.SubscribeConfig;
import dev.arakiel.enigmaticlegacy.handlers.SuperpositionHandler;
import dev.arakiel.enigmaticlegacy.helpers.ItemLoreHelper;
import dev.arakiel.enigmaticlegacy.items.generic.ItemBaseCurio;
import dev.arakiel.enigmaticlegacy.registries.EnigmaticItems;
import dev.arakiel.enigmaticlegacy.config.EnigmaticConfig;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import dev.arakiel.curiosfabric.api.SlotContext;

public class SuperMagnetRing extends MagnetRing implements TooltipItem {
	public static int range;
	public static boolean soundEnabled;

	@SubscribeConfig
	public static void onConfig(EnigmaticConfig.Builder builder) {
		builder.pushPrefix("SuperMagnetRing");

		range = builder
				.comment("The radius in which Dislocation Ring will collect items.")
				.min(1)
				.max(256)
				.getInt("Range", 16);

		soundEnabled = builder
				.comment("Whether or not Dislocation Ring should play sound effect when teleporting items to player.")
				.getBoolean("Sound", false);

		builder.popPrefix();
	}

	public SuperMagnetRing() {
		super(ItemBaseCurio.getDefaultProperties().rarity(Rarity.EPIC));
	}

	@Override
	public void addTooltip(ItemStack stack, Level worldIn, TooltipData data, List<Component> list) {
		ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.void");

		if (data.shiftDown()) {
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.superMagnetRing1");
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.superMagnetRing2", ChatFormatting.GOLD, range);
			ItemLoreHelper.addLocalizedString(list, invertShift ? "tooltip.enigmaticlegacy.superMagnetRing3_alt" : "tooltip.enigmaticlegacy.superMagnetRing3");
		} else {
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.holdShift");
		}
	}

	@Override
	public void curioTick(SlotContext context, ItemStack stack) {
		LivingEntity living = context.entity();

		if (invertShift ? !living.isCrouching() : living.isCrouching() || living.level().isClientSide || !(living instanceof Player))
			return;

		Player player = (Player) living;

		if (this.hasMagnetEffectsDisabled(player))
			return;

		double x = living.getX();
		double y = living.getY() + 0.75;
		double z = living.getZ();

		List<ItemEntity> items = living.level().getEntitiesOfClass(ItemEntity.class, new AABB(x - range, y - range, z - range, x + range, y + range, z + range));
		int pulled = 0;
		for (ItemEntity item : items)
			if (this.canPullItem(item)) {
				if (pulled > 512) {
					break;
				}

				if (!SuperpositionHandler.canPickStack(player, item.getItem())) {
					continue;
				}

				/*
				EnigmaticNetwork.sendNear(item.getPosX(), item.getPosY(), item.getPosZ(), 24, item.world.getDimensionKey(), new PacketPortalParticles(item.getPosX(), item.getPosY() + (item.getHeight() / 2), item.getPosZ(), 24, 0.75D, true));

				if (ConfigHandler.SUPER_MAGNET_RING_SOUND)
					item.world.playSound(null, item.getPosition(), SoundEvents.ENTITY_ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.0F, (float) (0.8F + (Math.random() * 0.2D)));
				 */

				item.setNoPickUpDelay();
				item.playerTouch(player);

				pulled++;
			}

	}

	@Override
	public boolean canEquip(SlotContext context, ItemStack stack) {
		return super.canEquip(context, stack) && !SuperpositionHandler.hasCurio(context.entity(), EnigmaticItems.MAGNET_RING);
	}

	@Override
	protected boolean canPullItem(ItemEntity item) {
		return super.canPullItem(item);
	}

}
