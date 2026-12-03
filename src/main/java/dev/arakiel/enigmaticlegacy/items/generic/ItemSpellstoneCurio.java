package dev.arakiel.enigmaticlegacy.items.generic;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.function.Predicate;
import java.util.function.Supplier;

import org.jetbrains.annotations.Nullable;

import dev.arakiel.enigmaticlegacy.api.generic.SubscribeConfig;
import dev.arakiel.enigmaticlegacy.api.items.ISpellstone;
import dev.arakiel.enigmaticlegacy.handlers.SuperpositionHandler;
import dev.arakiel.enigmaticlegacy.config.EnigmaticConfig;

import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import dev.arakiel.curiosfabric.api.SlotContext;

public abstract class ItemSpellstoneCurio extends ItemBaseCurio implements ISpellstone {
	public static boolean multiequip;
	public static Predicate<Player> reducedCooldowns = SuperpositionHandler::hasArchitectsFavor;

	@SubscribeConfig
	public static void onConfig(EnigmaticConfig.Builder builder) {
		builder.pushPrefix("Spellstones");

		multiequip = builder.comment("Whether or not it should be allowed to equip multiple spellstones if they are different items," + " granted player somehow gets more than one spellstone slot.").getBoolean("Multiequip", false);

		builder.popPrefix();
	}

	public List<ResourceKey<DamageType>> immunityList = new ArrayList<>();
	public HashMap<ResourceKey<DamageType>, Supplier<Float>> resistanceList = new HashMap<>();

	public ItemSpellstoneCurio() {
		this(ItemSpellstoneCurio.getDefaultProperties());
	}

	public ItemSpellstoneCurio(Properties props) {
		super(props);
	}

	public boolean isResistantTo(String damageType) {
		return this.resistanceList.containsKey(damageType);
	}

	public boolean isImmuneTo(String damageType) {
		return this.immunityList.contains(damageType);
	}

	public Supplier<Float> getResistanceModifier(String damageType) {
		return this.resistanceList.get(damageType);
	}

	public static Properties getDefaultProperties() {
		return ItemBaseCurio.getDefaultProperties();
	}

	@Override
	public boolean canEquip(SlotContext context, ItemStack stack) {
		if (multiequip)
			return super.canEquip(context, stack);
		else
			return super.canEquip(context, stack) && SuperpositionHandler.getSpellstone(context.entity()) == null;
	}

	public int getCooldown(@Nullable Player player) {
		throw new UnsupportedOperationException("This spellstone does not implement getCooldown method.");
	}

}
