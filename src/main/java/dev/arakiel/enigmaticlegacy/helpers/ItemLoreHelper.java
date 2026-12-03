package dev.arakiel.enigmaticlegacy.helpers;

import java.util.ArrayList;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import dev.arakiel.enigmaticlegacy.EnigmaticLegacy;
import dev.arakiel.enigmaticlegacy.api.client.ClientBridge;
import dev.arakiel.enigmaticlegacy.handlers.SuperpositionHandler;
import dev.arakiel.enigmaticlegacy.items.CursedRing;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemLore;

public class ItemLoreHelper {

	public static void indicateCursedOnesOnly(List<Component> list) {
		ChatFormatting format;
		Player player = ClientBridge.getClientPlayer();

		if (player != null) {
			format = SuperpositionHandler.isTheCursedOne(player) ? ChatFormatting.GOLD : ChatFormatting.DARK_RED;
		} else {
			format = ChatFormatting.DARK_RED;
		}

		list.add(Component.translatable("tooltip.enigmaticlegacy.cursedOnesOnly1").withStyle(format));
		list.add(Component.translatable("tooltip.enigmaticlegacy.cursedOnesOnly2").withStyle(format));

	}

	public static void indicateWorthyOnesOnly(List<Component> list) {
		ChatFormatting format = ChatFormatting.DARK_RED;
		Player player = ClientBridge.getClientPlayer();

		if (player != null) {
			format = SuperpositionHandler.isTheWorthyOne(player) ? ChatFormatting.GOLD : ChatFormatting.DARK_RED;
		}

		double requiredCurse = SuperpositionHandler.roundToPlaces(100 * CursedRing.superCursedTime, 1);

		list.add(Component.translatable("tooltip.enigmaticlegacy.worthyOnesOnly1"));
		list.add(Component.translatable("tooltip.enigmaticlegacy.worthyOnesOnly2",
						Component.literal(requiredCurse + "%").withStyle(ChatFormatting.GOLD))
				.withStyle(format));
		list.add(Component.translatable("tooltip.enigmaticlegacy.worthyOnesOnly3"));
		list.add(Component.translatable("tooltip.enigmaticlegacy.void"));
		list.add(Component.translatable("tooltip.enigmaticlegacy.worthyOnesOnly4")
				.withStyle(format).append(Component.literal(" " + SuperpositionHandler.getSufferingTime(player))
						.withStyle(ChatFormatting.LIGHT_PURPLE)));
	}

	public static void addLocalizedFormattedString(List<Component> list, String str, ChatFormatting format) {
		list.add(Component.translatable(str).withStyle(format));
	}

	public static void addLocalizedString(List<Component> list, String str) {
		list.add(Component.translatable(str));
	}

	public static void addLocalizedString(List<Component> list, String str, @Nullable ChatFormatting format, Object... values) {
		Component[] stringValues = new Component[values.length];

		int counter = 0;
		for (Object value : values) {
			MutableComponent comp;

			if (value instanceof MutableComponent mutable) {
				comp = mutable;
			} else {
				comp = Component.literal(value.toString());
			}

			if (format != null) {
				comp.withStyle(format);
			}

			stringValues[counter] = comp;
			counter++;
		}

		list.add(Component.translatable(str, (Object[])stringValues));
	}

	public static ItemStack mergeDisplayData(ItemStack from, ItemStack to) {
		ItemLore fromLore = from.get(DataComponents.LORE);
		ItemLore toLore = to.get(DataComponents.LORE);
		Component fromName = from.get(DataComponents.CUSTOM_NAME);

		List<Component> mergedLore = new ArrayList<>();

		if (fromLore != null && !fromLore.lines().isEmpty()) {
			mergedLore.addAll(fromLore.lines());
		} else if (toLore != null) {
			mergedLore.addAll(toLore.lines());
		}

		if (!mergedLore.isEmpty()) {
			to.set(DataComponents.LORE, new ItemLore(mergedLore));
		}

		if (fromName != null) {
			to.set(DataComponents.CUSTOM_NAME, fromName);
		}

		return to;
	}

	public static ItemStack addLoreString(ItemStack stack, String string) {
		List<Component> lore = new ArrayList<>(getLoreLines(stack));
		lore.add(Component.literal(string));
		stack.set(DataComponents.LORE, new ItemLore(lore));

		return stack;
	}

	public static ItemStack setLoreString(ItemStack stack, String string, int index) {
		List<Component> lore = new ArrayList<>(getLoreLines(stack));

		if (index >= 0 && index < lore.size()) {
			lore.set(index, Component.literal(string));
		} else {
			lore.add(Component.literal(string));
		}

		stack.set(DataComponents.LORE, new ItemLore(lore));

		return stack;
	}

	public static ItemStack removeLoreString(ItemStack stack, int index) {
		List<Component> lore = new ArrayList<>(getLoreLines(stack));

		if (!lore.isEmpty()) {
			if (index == -1) {
				lore.remove(lore.size() - 1);
			} else if (index >= 0 && index < lore.size()) {
				lore.remove(index);
			}
		}

		stack.set(DataComponents.LORE, new ItemLore(lore));

		return stack;
	}

	public static ItemStack setLastLoreString(ItemStack stack, String string) {
		List<Component> lore = new ArrayList<>(getLoreLines(stack));

		if (!lore.isEmpty()) {
			lore.set(lore.size() - 1, Component.literal(string));
		} else {
			lore.add(Component.literal(string));
		}

		stack.set(DataComponents.LORE, new ItemLore(lore));

		return stack;
	}

	public static ItemStack setDisplayName(ItemStack stack, String name) {
		stack.set(DataComponents.CUSTOM_NAME, Component.literal(name));

		return stack;
	}

	private static List<Component> getLoreLines(ItemStack stack) {
		ItemLore lore = stack.get(DataComponents.LORE);
		return lore == null ? List.of() : lore.lines();
	}

	public static class AnvilParser {
		private boolean isLore;
		private int loreIndex;
		private boolean removeString;
		private String handledString;

		private AnvilParser(String string) {
			this.loreIndex = -1;
			this.handledString = string;
			this.isLore = this.handledString.startsWith("!");
			this.removeString = this.handledString.startsWith("-!");

			if (this.isLore) {
				this.handledString = this.handledString.replaceFirst("!", "");
				String index = AnvilParser.parseIndex(this.handledString);
				this.loreIndex = Integer.parseInt(index);

				if (this.loreIndex != -1) {
					this.handledString = this.handledString.replaceFirst(index, "");
				}
			} else if (this.removeString) {
				this.handledString = this.handledString.replaceFirst("-!", "");
				String index = AnvilParser.parseIndex(this.handledString);
				this.loreIndex = Integer.parseInt(index);

				if (this.loreIndex != -1) {
					this.handledString = this.handledString.replaceFirst(index, "");
				}
			}

			this.handledString = AnvilParser.parseFormatting(this.handledString);

		}

		public static AnvilParser parseField(String field) {
			return new AnvilParser(field);
		}

		private static String parseFormatting(String field) {
			String formatter = Component.translatable("tooltip.enigmaticlegacy.paragraph").getString();
			String subformat = Component.translatable("tooltip.enigmaticlegacy.subformat").getString();

			return field.replace(subformat, formatter);
		}

		private static String parseIndex(String field) {
			String number = "";
			int index = -1;

			for (char symbol : field.toCharArray()) {
				if (Character.isDigit(symbol)) {
					number = number + symbol;
				} else {
					break;
				}

				if (number.length() >= 2) {
					break;
				}
			}

			if (!number.equals(""))
				return number;

			return "" + index;
		}

		public boolean isLoreString() {
			return this.isLore;
		}

		public boolean shouldRemoveString() {
			return this.removeString;
		}

		public int getLoreIndex() {
			return this.loreIndex;
		}

		public String getFormattedString() {
			return this.handledString;
		}

	}

}
