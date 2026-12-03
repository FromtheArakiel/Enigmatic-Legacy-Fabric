package dev.arakiel.enigmaticlegacy.items;

import dev.arakiel.enigmaticlegacy.api.client.ClientBridge;
import dev.arakiel.enigmaticlegacy.api.items.TooltipItem;
import dev.arakiel.enigmaticlegacy.api.items.TooltipData;
import java.awt.TextComponent;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import dev.arakiel.enigmaticlegacy.EnigmaticLegacy;
import dev.arakiel.enigmaticlegacy.api.generic.SubscribeConfig;
import dev.arakiel.enigmaticlegacy.handlers.SuperpositionHandler;
import dev.arakiel.enigmaticlegacy.helpers.ItemLoreHelper;
import dev.arakiel.enigmaticlegacy.items.generic.ItemBase;
import dev.arakiel.enigmaticlegacy.config.EnigmaticConfig;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.Bee;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.monster.hoglin.Hoglin;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.Level;
import net.minecraft.core.registries.BuiltInRegistries;

public class PetGuidebook extends ItemBase implements TooltipItem {
	public static final List<ResourceLocation> animalExclusionList = new ArrayList<>();

	@SubscribeConfig
	public static void onConfig(EnigmaticConfig.Builder builder) {
		animalExclusionList.clear();
		String[] blacklist = builder.getStringList("AnimalGuideAnimalExclusionList", builder.getCurrentCategory(), new String[0],
				"List of entities that should count towards the curse-altering effect of Guide to Animal Companionship, and thus remain"
						+ " neutral to players bearing Ring of the Seven Curses if they posses such guide. Examples: minecraft:iron_golem, minecraft:zombified_piglin");

		Arrays.stream(blacklist).forEach(entry -> animalExclusionList.add(ResourceLocation.parse(entry)));
	}

	public PetGuidebook() {
		super(getDefaultProperties().stacksTo(1).rarity(Rarity.UNCOMMON));
	}

	@Override
	public void addTooltip(ItemStack stack, Level worldIn, TooltipData data, List<Component> list) {
		if (data.shiftDown()) {
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.animalGuidebook1");
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.animalGuidebook2");
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.animalGuidebook3");

			if (dev.arakiel.enigmaticlegacy.api.client.ClientBridge.getClientPlayer() != null && SuperpositionHandler.isTheCursedOne(dev.arakiel.enigmaticlegacy.api.client.ClientBridge.getClientPlayer())) {
				ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.void");
				ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.animalGuidebook4");
				ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.animalGuidebook5");
			}
		} else {
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.holdShift");
		}

		if (dev.arakiel.enigmaticlegacy.api.client.ClientBridge.getClientPlayer() != null && dev.arakiel.enigmaticlegacy.api.client.ClientBridge.getClientPlayer().isCreative()) {
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.void");
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.animalGuidebookCreative1");
			ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.animalGuidebookCreative2");
		}
	}

	@Override
	public void inventoryTick(ItemStack stack, Level worldIn, Entity entityIn, int itemSlot, boolean isSelected) {
		if (!(entityIn instanceof Player) || worldIn.isClientSide)
			return;

		Player player = (Player) entityIn;
	}

	@Override
	public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
		if (player.isCreative()) {
			if (!player.level().isClientSide) {
				boolean tamable = this.isTamableAnimal(target);
				MutableComponent reply = Component.literal(tamable ?
						"Yep, this animal seems tamable." : "Nope, this animal is not considered tamable.");
				player.sendSystemMessage(reply.withStyle(tamable ? ChatFormatting.GREEN : ChatFormatting.RED));
			}

			return InteractionResult.SUCCESS;
		} else
			return InteractionResult.PASS;
	}

	public boolean isProtectedAnimal(LivingEntity animal) {
		return !(animal instanceof NeutralMob) || animal instanceof Hoglin || animal instanceof Bee || animal instanceof Wolf;
	}

	public boolean isTamableAnimal(LivingEntity entity) {
		if (entity instanceof TamableAnimal || entity instanceof Bee)
			return true;
		else
			return animalExclusionList.contains(BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()));
	}

	// Props to Forge for making what I tried below impossible

	/*
	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		if (player.isCreative()) {
			if (!player.getLevel().isClientSide) {

				var entries = ForgeRegistries.ENTITIES.getEntries();

				EnigmaticLegacy.LOGGER.info("Checking up the list of " + entries.size() + " entities to find which are affected by curse-altering effect of Guide to Animal Companionship...");
				ForgeRegistries.ENTITIES.getEntries().forEach(entry -> {
					EntityType<?> type = entry;

					if (TamableAnimal.class.isAssignableFrom(type.getBaseClass()) || animalExclusionList.contains(type.getRegistryName())) {
						EnigmaticLegacy.LOGGER.info(" - Entity: " + type.getRegistryName() + ", Class: " + type.getBaseClass());
					}
				});

				EnigmaticLegacy.LOGGER.info("The analysis is complete.");
				player.sendMessage(Component.translatable("message.enigmaticlegacy.animal_analysis_complete").withStyle(ChatFormatting.DARK_PURPLE), player.getUUID());
			}

			return InteractionResultHolder.consume(player.getItemInHand(hand));
		} else
			return super.use(level, player, hand);
	}
	 */

}