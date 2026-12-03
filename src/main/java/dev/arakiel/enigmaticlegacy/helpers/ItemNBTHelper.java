package dev.arakiel.enigmaticlegacy.helpers;

import dev.arakiel.enigmaticlegacy.helpers.ItemNBTHelper;
import java.util.UUID;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

/**
 * A couple of methods for more convenient work with the custom data of ItemStacks.
 * Originated from Botania's code.
 * @author Integral
 */

public final class ItemNBTHelper {
	private ItemNBTHelper() {

	}

	private static void write(ItemStack stack, CompoundTag tag) {
		if (tag == null || tag.isEmpty()) {
			stack.remove(DataComponents.CUSTOM_DATA);
		} else {
			stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
		}
	}

	public static boolean detectNBT(final ItemStack stack) {
		return !ItemNBTHelper.getNBT(stack).isEmpty();
	}

	public static void initNBT(final ItemStack stack) {
		if (!ItemNBTHelper.detectNBT(stack)) {
			ItemNBTHelper.injectNBT(stack, new CompoundTag());
		}
	}

	public static void injectNBT(final ItemStack stack, final CompoundTag nbt) {
		ItemNBTHelper.write(stack, nbt);
	}

	public static void setNBT(final ItemStack stack, final CompoundTag nbt) {
		ItemNBTHelper.write(stack, nbt);
	}

	public static CompoundTag getNBT(final ItemStack stack) {
		CustomData data = stack.get(DataComponents.CUSTOM_DATA);
		return data == null ? new CompoundTag() : data.copyTag();
	}

	public static void setBoolean(final ItemStack stack, final String tag, final boolean b) {
		CompoundTag nbt = ItemNBTHelper.getNBT(stack);
		nbt.putBoolean(tag, b);
		ItemNBTHelper.write(stack, nbt);
	}

	public static void setByte(final ItemStack stack, final String tag, final byte b) {
		CompoundTag nbt = ItemNBTHelper.getNBT(stack);
		nbt.putByte(tag, b);
		ItemNBTHelper.write(stack, nbt);
	}

	public static void setShort(final ItemStack stack, final String tag, final short s) {
		CompoundTag nbt = ItemNBTHelper.getNBT(stack);
		nbt.putShort(tag, s);
		ItemNBTHelper.write(stack, nbt);
	}

	public static void setInt(final ItemStack stack, final String tag, final int i) {
		CompoundTag nbt = ItemNBTHelper.getNBT(stack);
		nbt.putInt(tag, i);
		ItemNBTHelper.write(stack, nbt);
	}

	public static void setLong(final ItemStack stack, final String tag, final long l) {
		CompoundTag nbt = ItemNBTHelper.getNBT(stack);
		nbt.putLong(tag, l);
		ItemNBTHelper.write(stack, nbt);
	}

	public static void setFloat(final ItemStack stack, final String tag, final float f) {
		CompoundTag nbt = ItemNBTHelper.getNBT(stack);
		nbt.putFloat(tag, f);
		ItemNBTHelper.write(stack, nbt);
	}

	public static void setDouble(final ItemStack stack, final String tag, final double d) {
		CompoundTag nbt = ItemNBTHelper.getNBT(stack);
		nbt.putDouble(tag, d);
		ItemNBTHelper.write(stack, nbt);
	}

	public static void setString(final ItemStack stack, final String tag, final String s) {
		CompoundTag nbt = ItemNBTHelper.getNBT(stack);
		nbt.putString(tag, s);
		ItemNBTHelper.write(stack, nbt);
	}

	public static void setUUID(final ItemStack stack, final String tag, final UUID id) {
		CompoundTag nbt = ItemNBTHelper.getNBT(stack);
		nbt.putUUID(tag, id);
		ItemNBTHelper.write(stack, nbt);
	}

	public static boolean verifyExistance(final ItemStack stack, final String tag) {
		return stack != null && ItemNBTHelper.getNBT(stack).contains(tag);
	}

	public static boolean getBoolean(final ItemStack stack, final String tag, final boolean defaultExpected) {
		return ItemNBTHelper.verifyExistance(stack, tag) ? ItemNBTHelper.getNBT(stack).getBoolean(tag) : defaultExpected;
	}

	public static boolean containsUUID(final ItemStack stack, final String tag) {
		return stack != null && ItemNBTHelper.getNBT(stack).hasUUID(tag);
	}

	public static UUID getUUID(final ItemStack stack, final String tag, UUID defaultExpected) {
		return ItemNBTHelper.containsUUID(stack, tag) ? ItemNBTHelper.getNBT(stack).getUUID(tag) : defaultExpected;
	}

	public static byte getByte(final ItemStack stack, final String tag, final byte defaultExpected) {
		return ItemNBTHelper.verifyExistance(stack, tag) ? ItemNBTHelper.getNBT(stack).getByte(tag) : defaultExpected;
	}

	public static short getShort(final ItemStack stack, final String tag, final short defaultExpected) {
		return ItemNBTHelper.verifyExistance(stack, tag) ? ItemNBTHelper.getNBT(stack).getShort(tag) : defaultExpected;
	}

	public static int getInt(final ItemStack stack, final String tag, final int defaultExpected) {
		return ItemNBTHelper.verifyExistance(stack, tag) ? ItemNBTHelper.getNBT(stack).getInt(tag) : defaultExpected;
	}

	public static long getLong(final ItemStack stack, final String tag, final long defaultExpected) {
		return ItemNBTHelper.verifyExistance(stack, tag) ? ItemNBTHelper.getNBT(stack).getLong(tag) : defaultExpected;
	}

	public static float getFloat(final ItemStack stack, final String tag, final float defaultExpected) {
		return ItemNBTHelper.verifyExistance(stack, tag) ? ItemNBTHelper.getNBT(stack).getFloat(tag) : defaultExpected;
	}

	public static double getDouble(final ItemStack stack, final String tag, final double defaultExpected) {
		return ItemNBTHelper.verifyExistance(stack, tag) ? ItemNBTHelper.getNBT(stack).getDouble(tag) : defaultExpected;
	}

	public static CompoundTag getCompound(final ItemStack stack, final String tag, final boolean nullifyOnFail) {
		return ItemNBTHelper.verifyExistance(stack, tag) ? ItemNBTHelper.getNBT(stack).getCompound(tag)
				: (nullifyOnFail ? null : new CompoundTag());
	}

	public static String getString(final ItemStack stack, final String tag, final String defaultExpected) {
		return ItemNBTHelper.verifyExistance(stack, tag) ? ItemNBTHelper.getNBT(stack).getString(tag) : defaultExpected;
	}

}
