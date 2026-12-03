package dev.arakiel.enigmaticlegacy.api.capabilities;

import dev.arakiel.enigmaticlegacy.EnigmaticLegacy;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.player.Player;

public class PlayerPlaytimeCounter implements IPlaytimeCounter {
	public static final ResourceLocation TIME_WITH_CURSES_STAT = ResourceLocation.fromNamespaceAndPath(
			EnigmaticLegacy.MODID, "play_time_with_seven_curses");
	public static final ResourceLocation TIME_WITHOUT_CURSES_STAT = ResourceLocation.fromNamespaceAndPath(
			EnigmaticLegacy.MODID, "play_time_without_seven_curses");

	private long timeWithCurses;
	private long timeWithoutCurses;

	public PlayerPlaytimeCounter(Player player) {
		this.player = player;
	}

	@Override
	public long getTimeWithoutCurses() {
		return this.timeWithoutCurses;
	}

	@Override
	public long getTimeWithCurses() {
		return this.timeWithCurses;
	}

	@Override
	public void setTimeWithoutCurses(long time) {
		if (time != this.timeWithoutCurses) {
			this.updateStat(TIME_WITHOUT_CURSES_STAT, (int) time);
		}

		this.timeWithoutCurses = time;
	}

	@Override
	public void setTimeWithCurses(long time) {
		if (time != this.timeWithCurses) {
			this.updateStat(TIME_WITH_CURSES_STAT, (int) time);
		}

		this.timeWithCurses = time;
	}

	@Override
	public void incrementTimeWithoutCurses() {
		this.updateStat(TIME_WITHOUT_CURSES_STAT, (int) ++this.timeWithoutCurses);
	}

	@Override
	public void incrementTimeWithCurses() {
		this.updateStat(TIME_WITH_CURSES_STAT, (int) ++this.timeWithCurses);
	}

	@Override
	public void matchStats() {
		this.updateStat(TIME_WITH_CURSES_STAT, (int) this.timeWithCurses);
		this.updateStat(TIME_WITHOUT_CURSES_STAT, (int) this.timeWithoutCurses);
	}

	private void updateStat(ResourceLocation stat, int value) {
		if (this.player instanceof ServerPlayer player) {
			player.getStats().setValue(player, Stats.CUSTOM.get(stat), value);
		}
	}

	private final Player player;

	@Override
	public CompoundTag serializeNBT() {
		CompoundTag tag = new CompoundTag();
		tag.putLong("timeWithCurses", this.timeWithCurses);
		tag.putLong("timeWithoutCurses", this.timeWithoutCurses);
		return tag;
	}

	@Override
	public void deserializeNBT(CompoundTag tag) {
		this.timeWithCurses = tag.getLong("timeWithCurses");
		this.timeWithoutCurses = tag.getLong("timeWithoutCurses");
	}

	@Override
	public void readFromNbt(CompoundTag tag, HolderLookup.Provider registries) {
		deserializeNBT(tag);
	}

	@Override
	public void writeToNbt(CompoundTag tag, HolderLookup.Provider registries) {
		tag.putLong("timeWithCurses", this.timeWithCurses);
		tag.putLong("timeWithoutCurses", this.timeWithoutCurses);
	}

}
