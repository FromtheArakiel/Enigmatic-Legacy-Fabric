package dev.arakiel.enigmaticlegacy.items;

import net.minecraft.core.Holder;
import dev.arakiel.enigmaticlegacy.helpers.ItemNBTHelper;
import dev.arakiel.enigmaticlegacy.api.items.TooltipItem;
import dev.arakiel.enigmaticlegacy.api.items.TooltipData;
import java.awt.TextComponent;
import java.util.List;
import java.util.Map;

import org.jetbrains.annotations.NotNull;

import dev.arakiel.enigmaticlegacy.EnigmaticLegacy;
import dev.arakiel.enigmaticlegacy.helpers.ItemLoreHelper;
import dev.arakiel.enigmaticlegacy.items.generic.ItemBase;
import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.ImmutableMultimap.Builder;
import com.google.common.collect.Multimap;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import vazkii.patchouli.api.PatchouliAPI;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.item.component.ItemAttributeModifiers;

public class TheAcknowledgment extends ItemBase implements TooltipItem {
	private static final ItemStack UNSUSPECTING_DIAMOND_SWORD = new ItemStack(Items.DIAMOND_SWORD);
	private static final ResourceLocation BOOK_ID = ResourceLocation.fromNamespaceAndPath(EnigmaticLegacy.MODID, "the_acknowledgment");
	private boolean allowAllEnchantments = false;

	protected TheAcknowledgment(Properties props, String name, double attackDamage, double attackSpeed) {
		super(withAttributes(props, attackDamage, attackSpeed));
	}

	/** The item attributes became a data component in 1.21. */
	private static Properties withAttributes(Properties props, double attackDamage, double attackSpeed) {
		ResourceLocation modifierId = ResourceLocation.fromNamespaceAndPath(EnigmaticLegacy.MODID,
				"weapon_modifier");
		ItemAttributeModifiers modifiers = ItemAttributeModifiers.builder()
				.add(Attributes.ATTACK_DAMAGE, new AttributeModifier(modifierId, attackDamage,
						AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
				.add(Attributes.ATTACK_SPEED, new AttributeModifier(modifierId, attackSpeed,
						AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
				.build();

		return props.component(DataComponents.ATTRIBUTE_MODIFIERS, modifiers);
	}

	public TheAcknowledgment() {
		this(getDefaultProperties().rarity(Rarity.EPIC).stacksTo(1), BOOK_ID.getPath(), 3.5, -2.1);
	}

	public static boolean isOpen() {
		return BOOK_ID.equals(PatchouliAPI.get().getOpenBookGui());
	}

	public static Component getEdition() {
		return PatchouliAPI.get().getSubtitle(BOOK_ID);
	}

	public static Component getTitle(ItemStack stack) {
		Component title = stack.getHoverName();

		String akashicTomeNBT = "akashictome:displayName";
		if (ItemNBTHelper.detectNBT(stack) && ItemNBTHelper.getNBT(stack).contains(akashicTomeNBT)) {
			title = Component.literal(ItemNBTHelper.getNBT(stack).getString(akashicTomeNBT));
		}

		return title;
	}

	protected void setAllowAllEnchantments(boolean allowAllEnchantments) {
		this.allowAllEnchantments = allowAllEnchantments;
	}

	public boolean allowsAllEnchantments() {
		return this.allowAllEnchantments;
	}

	@Override
	public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
		target.igniteForSeconds(4);

		return super.hurtEnemy(stack, target, attacker);
	}

	@Override
	public int getEnchantmentValue() {
		return 24;
	}

	@NotNull
	@Override
	public InteractionResultHolder<ItemStack> use(Level world, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);

		if (player instanceof ServerPlayer playerMP) {
			PatchouliAPI.get().openBookGUI(playerMP, BOOK_ID);
		}

		return new InteractionResultHolder<>(InteractionResult.SUCCESS, stack);
	}

	@Override
	public boolean isEnchantable(ItemStack stack) {
		return true;
	}

	@Override
	public void addTooltip(ItemStack stack, Level world, TooltipData data, List<Component> list) {
		if (data.shiftDown()) {
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.theAcknowledgment1");
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.theAcknowledgment2");
		} else {
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.holdShift");
		}

		try {
			//list.add(Component.literal("").append(TheAcknowledgment.getEdition()).mergeStyle(ChatFormatting.DARK_PURPLE));
		} catch (Exception ex) {
			// Just don't do it lol
		}
	}

}
