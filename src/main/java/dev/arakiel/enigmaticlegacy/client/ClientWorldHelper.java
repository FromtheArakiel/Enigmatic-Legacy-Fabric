package dev.arakiel.enigmaticlegacy.client;

import java.io.File;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.contents.PlainTextContents;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.storage.LevelStorageSource;
import net.minecraft.world.level.storage.LevelSummary;

import dev.arakiel.enigmaticlegacy.handlers.SuperpositionHandler;

/**
 * Client facilities for world selection, replacing the client-only methods of the original
 * {@code SuperpositionHandler}.
 */
public final class ClientWorldHelper {

	private ClientWorldHelper() {

	}

	public static File getSaveFolder(LevelSummary summary) {
		LevelStorageSource levels = Minecraft.getInstance().getLevelSource();
		return new File(levels.getBaseDir().toFile(), summary.getLevelId());
	}

	public static Component getAltInfo(LevelSummary summary) {
		Component info = summary.getInfo();
		File world = getSaveFolder(summary);
		boolean fractured = SuperpositionHandler.isWorldFractured(world);

		if (summary.getGameMode() == GameType.SURVIVAL || fractured) {
			String key = "gameMode.enigmaticlegacy.";

			if (fractured) {
				key += "fractured";
			} else if (SuperpositionHandler.isWorldCursed(world)) {
				key += "cursed";

				if (summary.isHardcore()) {
					key += "Hardcore";
				}
			} else
				return info;

			MutableComponent tcn = Component.translatable(key);
			tcn.withStyle(info.getStyle());

			if (info instanceof MutableComponent mutable)
				if (mutable.getContents() instanceof TranslatableContents) {
					info.getSiblings().forEach(tcn::append);
				} else if (mutable.getContents() instanceof PlainTextContents.LiteralContents) {
					for (int i = 1; i < info.getSiblings().size(); i++) {
						tcn.append(info.getSiblings().get(i));
					}
				}

			return tcn;
		}

		return info;
	}

}
