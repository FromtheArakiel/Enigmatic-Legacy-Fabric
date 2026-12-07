package dev.arakiel.enigmaticlegacy.items;

import dev.arakiel.enigmaticlegacy.helpers.EntityNBTHelper;
import dev.arakiel.enigmaticlegacy.api.items.TooltipItem;
import dev.arakiel.enigmaticlegacy.api.items.TooltipData;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import dev.arakiel.enigmaticlegacy.EnigmaticLegacy;
import dev.arakiel.enigmaticlegacy.config.EnigmaticConfigDefinitions.Client;
import dev.arakiel.enigmaticlegacy.config.EnigmaticConfigDefinitions.Common;
import dev.arakiel.enigmaticlegacy.handlers.SuperpositionHandler;
import dev.arakiel.enigmaticlegacy.helpers.ItemLoreHelper;
import dev.arakiel.enigmaticlegacy.items.generic.ItemBaseCurio;
import dev.arakiel.enigmaticlegacy.objects.TransientPlayerData;
import dev.arakiel.enigmaticlegacy.objects.Vector3;
import dev.arakiel.enigmaticlegacy.registries.EnigmaticItems;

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

public class MagnetRing extends ItemBaseCurio implements TooltipItem {
	public static final String disabledMagnetTag = "DisabledMagnetEffects";
	public static int range;
	public static boolean invertShift;
	public static boolean inventoryButtonEnabled;
	public static int buttonOffsetX;
	public static int buttonOffsetY;
	public static int buttonOffsetXCreative;
	public static int buttonOffsetYCreative;

        public static void onConfig(Common config) {
                range = config.MagnetRingRange;
                invertShift = config.MagnetRingInvertShift;
        }

        public static void onClientConfig(Client config) {
                inventoryButtonEnabled = config.MagnetRingButtonEnabled;
                buttonOffsetX = config.MagnetRingButtonOffsetX;
                buttonOffsetY = config.MagnetRingButtonOffsetY;
                buttonOffsetXCreative = config.MagnetRingButtonOffsetXCreative;
                buttonOffsetYCreative = config.MagnetRingButtonOffsetYCreative;
	}

	public MagnetRing() {
		this(ItemBaseCurio.getDefaultProperties().rarity(Rarity.RARE));
	}

	public MagnetRing(Properties properties) {
		super(properties);
	}

	@Override
	public void addTooltip(ItemStack stack, Level worldIn, TooltipData data, List<Component> list) {

		ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.void");

		if (data.shiftDown()) {
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.magnetRing1", ChatFormatting.GOLD, range);
			ItemLoreHelper.addLocalizedString(list, invertShift ? "tooltip.enigmaticlegacy.magnetRing2_alt" : "tooltip.enigmaticlegacy.magnetRing2");
		} else {
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.holdShift");
		}
	}

	@Override
	public void curioTick(SlotContext context, ItemStack stack) {
		LivingEntity living = context.entity();

		if ((invertShift ? !living.isShiftKeyDown() : living.isShiftKeyDown()) || !(living instanceof Player))
			return;

		if (this.hasMagnetEffectsDisabled((Player) living))
			return;

		double x = living.getX();
		double y = living.getY() + 0.75;
		double z = living.getZ();

		List<ItemEntity> items = living.level().getEntitiesOfClass(ItemEntity.class, new AABB(x - range, y - range, z - range, x + range, y + range, z + range));
		int pulled = 0;
		for (ItemEntity item : items)
			if (this.canPullItem(item)) {
				if (pulled > 200) {
					break;
				}

				if (!SuperpositionHandler.canPickStack((Player) living, item.getItem())) {
					continue;
				}

				SuperpositionHandler.setEntityMotionFromVector(item, new Vector3(x, y, z), 0.45F);
				item.setNoPickUpDelay();

				//for (int counter = 0; counter <= 2; counter++)
				//	living.world.addParticle(ParticleTypes.WITCH, item.getPosX(), item.getPosY() - item.getYOffset() + item.getHeight() / 2, item.getPosZ(), (Math.random() - 0.5D) * 0.1D, (Math.random() - 0.5D) * 0.1D, (Math.random() - 0.5D) * 0.1D);
				pulled++;
			}

	}

	@Override
	public boolean canEquip(SlotContext context, ItemStack stack) {
		return super.canEquip(context, stack) && !SuperpositionHandler.hasCurio(context.entity(), EnigmaticItems.SUPER_MAGNET_RING);
	}

	public boolean hasMagnetEffectsDisabled(Player player) {
		return TransientPlayerData.get(player).getDisabledMagnetRingEffects();
	}

	protected boolean canPullItem(ItemEntity item) {
		ItemStack stack = item.getItem();
		if (!item.isAlive() || stack.isEmpty() || EntityNBTHelper.get(item).getBoolean("PreventRemoteMovement"))
			return false;

		return true;
	}

}
