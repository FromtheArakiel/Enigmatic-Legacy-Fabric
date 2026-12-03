package dev.arakiel.enigmaticlegacy.client;

import dev.arakiel.enigmaticlegacy.api.network.EnigmaticNetwork;
import dev.arakiel.enigmaticlegacy.handlers.SuperpositionHandler;
import dev.arakiel.enigmaticlegacy.items.MagnetRing;
import dev.arakiel.enigmaticlegacy.objects.TransientPlayerData;
import dev.arakiel.enigmaticlegacy.packets.server.PacketToggleMagnetEffects;
import dev.arakiel.enigmaticlegacy.registries.EnigmaticItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Tuple;

public final class ToggleMagnetEffectsButton extends PlayerInventoryButton {
	public ToggleMagnetEffectsButton(AbstractContainerScreen<?> parentGui, ResourceLocation texture) {
		super(parentGui, 20, 18, 21, 0, 19, texture,
				button -> EnigmaticNetwork.sendToServer(new PacketToggleMagnetEffects()));
	}

	@Override
	protected boolean beforeRender(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
		boolean hasRing = SuperpositionHandler.hasCurio(Minecraft.getInstance().player,
				EnigmaticItems.MAGNET_RING)
				|| SuperpositionHandler.hasCurio(Minecraft.getInstance().player,
						EnigmaticItems.SUPER_MAGNET_RING);
		this.active = hasRing && MagnetRing.inventoryButtonEnabled;
		if (!this.active) {
			return false;
		}

		this.textureX = TransientPlayerData.get(Minecraft.getInstance().player)
				.getDisabledMagnetRingEffects() ? 42 : 21;
		return true;
	}

	@Override
	public Tuple<Integer, Integer> getOffsets(boolean creative) {
		int x = creative
				? 147 + MagnetRing.buttonOffsetXCreative
				: 127 + MagnetRing.buttonOffsetX;
		int y = creative
				? 5 + MagnetRing.buttonOffsetYCreative
				: 61 + MagnetRing.buttonOffsetY;
		return new Tuple<>(x, y);
	}
}
