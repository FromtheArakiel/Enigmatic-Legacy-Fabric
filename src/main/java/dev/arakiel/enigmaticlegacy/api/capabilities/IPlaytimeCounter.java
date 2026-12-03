package dev.arakiel.enigmaticlegacy.api.capabilities;

import dev.arakiel.enigmaticlegacy.component.EnigmaticComponents;
import dev.arakiel.gemini.component.Component;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;

public interface IPlaytimeCounter extends Component {

	static IPlaytimeCounter get(Player player) {
		return EnigmaticComponents.playtimeCounter().get(player);
	}

	long getTimeWithoutCurses();

	long getTimeWithCurses();

	void setTimeWithoutCurses(long time);

	void setTimeWithCurses(long time);

	void incrementTimeWithoutCurses();

	void incrementTimeWithCurses();

	void matchStats();

	CompoundTag serializeNBT();

	void deserializeNBT(CompoundTag nbt);

}
