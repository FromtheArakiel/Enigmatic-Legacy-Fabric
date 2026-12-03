package dev.arakiel.enigmaticlegacy.items;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.Holder;
import dev.arakiel.enigmaticlegacy.EnigmaticLegacy;
import dev.arakiel.enigmaticlegacy.api.items.TooltipItem;
import dev.arakiel.enigmaticlegacy.api.items.TooltipData;
import java.util.List;

import org.jetbrains.annotations.NotNull;

import dev.arakiel.enigmaticlegacy.api.items.ICursed;
import dev.arakiel.enigmaticlegacy.api.materials.EnigmaticMaterials;
import dev.arakiel.enigmaticlegacy.helpers.ItemLoreHelper;
import dev.arakiel.enigmaticlegacy.helpers.ItemNBTHelper;
import dev.arakiel.enigmaticlegacy.items.generic.ItemBase;
import dev.arakiel.enigmaticlegacy.items.generic.ItemBaseCurio;
import dev.arakiel.enigmaticlegacy.items.generic.ItemBaseTool;
import dev.arakiel.enigmaticlegacy.registries.EnigmaticSounds;
import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.decoration.HangingEntity;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.decoration.Painting;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LavaCauldronBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
public class TheJudgement extends ItemBase implements TooltipItem {
	public static final float ATTACK_DAMAGE = Float.POSITIVE_INFINITY;
	public static final double ATTACK_RADIUS = 64D;
	public TheJudgement() {
		super(withAttributes(ItemBase.getDefaultProperties().rarity(Rarity.EPIC).stacksTo(1).fireResistant()));
	}

	/** The item attributes became a data component in 1.21. */
	private static Properties withAttributes(Properties props) {
		ResourceLocation modifierId = ResourceLocation.fromNamespaceAndPath(EnigmaticLegacy.MODID,
				"tool_modifier");
		net.minecraft.world.item.component.ItemAttributeModifiers modifiers = net.minecraft.world.item.component.ItemAttributeModifiers
				.builder()
				.add(Attributes.ATTACK_DAMAGE, new AttributeModifier(modifierId, ATTACK_DAMAGE - 1,
						AttributeModifier.Operation.ADD_VALUE), net.minecraft.world.entity.EquipmentSlotGroup.MAINHAND)
				.add(Attributes.ATTACK_SPEED, new AttributeModifier(modifierId, 28,
						AttributeModifier.Operation.ADD_VALUE), net.minecraft.world.entity.EquipmentSlotGroup.MAINHAND)
				.build();

		return props.component(net.minecraft.core.component.DataComponents.ATTRIBUTE_MODIFIERS, modifiers);
	}

	@Override
	public boolean canAttackBlock(BlockState state, Level level, BlockPos pos, Player player) {
		return !player.isCreative();
	}

	@Override
	public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
		if (target.level().isClientSide)
			return false;

		Level level = target.level();
		boolean player = attacker instanceof Player;
		AABB box = target.getBoundingBox().inflate(64);
		DamageSource source = player ? level.damageSources().playerAttack((Player) attacker)
				: level.damageSources().mobAttack(attacker);

		var targets = level.getEntitiesOfClass(LivingEntity.class, box, e -> e != attacker && e != target
				&& e.distanceToSqr(target) < ATTACK_RADIUS * ATTACK_RADIUS);
		targets.forEach(t -> t.hurt(source, ATTACK_DAMAGE));

		if (this.noDrops(stack)) {
			var drops = level.getEntitiesOfClass(Entity.class, box, e -> (e instanceof ItemEntity
					|| e instanceof ExperienceOrb) && e.distanceToSqr(target) < ATTACK_RADIUS * ATTACK_RADIUS);
			drops.forEach(e -> e.hurt(source, ATTACK_DAMAGE));
		}

		return false;
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level world, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		boolean prevNoDrops = this.noDrops(stack);

		this.setNoDrops(stack, !prevNoDrops);
		world.playSound(null, player.blockPosition(), prevNoDrops ? EnigmaticSounds.CHARGED_OFF
				: EnigmaticSounds.CHARGED_ON, SoundSource.PLAYERS, 1F, 0.8F + random.nextFloat() * 0.2F);
		player.swing(hand);

		return new InteractionResultHolder<>(InteractionResult.SUCCESS, stack);
	}

	@Override // TODO Do this for other right-clickables
	public InteractionResult useOn(UseOnContext context) {
		return this.use(context.getLevel(), context.getPlayer(), context.getHand()).getResult();
	}

	@Override
	public boolean isFoil(ItemStack pStack) {
		return this.noDrops(pStack);
	}

	@Override
	public void addTooltip(ItemStack stack, Level worldIn, TooltipData data, List<Component> list) {
		if (data.shiftDown()) {
			int mode = this.noDrops(stack) ? 1 : 0;

			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.theJudgement1");
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.theJudgement2",
					ChatFormatting.GOLD, (int) ATTACK_RADIUS);
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.theJudgement3");
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.void");
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.theJudgement4");
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.theJudgement5");
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.void");
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.theJudgement6",
					null, Component.translatable("tooltip.enigmaticlegacy.theJudgementMode" + mode));
		} else {
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.holdShift");
		}
	}

	private boolean noDrops(ItemStack stack) {
		return ItemNBTHelper.getBoolean(stack, "noDrops", false);
	}

	private void setNoDrops(ItemStack stack, boolean value) {
		ItemNBTHelper.setBoolean(stack, "noDrops", value);
	}

}
