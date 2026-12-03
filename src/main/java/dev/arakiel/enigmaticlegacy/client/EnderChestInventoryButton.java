package dev.arakiel.enigmaticlegacy.client;

import dev.arakiel.enigmaticlegacy.api.network.EnigmaticNetwork;
import dev.arakiel.enigmaticlegacy.handlers.SuperpositionHandler;
import dev.arakiel.enigmaticlegacy.items.EnderRing;
import dev.arakiel.enigmaticlegacy.packets.server.PacketEnderRingKey;
import dev.arakiel.enigmaticlegacy.registries.EnigmaticItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Tuple;

public final class EnderChestInventoryButton extends PlayerInventoryButton {
	public EnderChestInventoryButton(AbstractContainerScreen<?> parentGui, ResourceLocation texture) {
		super(parentGui, 20, 18, 0, 0, 19, texture,
				button -> EnigmaticNetwork.sendToServer(new PacketEnderRingKey(true)));
	}

	@Override
	protected boolean beforeRender(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
		boolean hasRing = SuperpositionHandler.hasCurio(Minecraft.getInstance().player,
				EnigmaticItems.ENDER_RING)
				|| SuperpositionHandler.hasCurio(Minecraft.getInstance().player,
						EnigmaticItems.CURSED_RING);
		this.active = hasRing && EnderRing.inventoryButtonEnabled;
		return this.active;
	}

	@Override
	public Tuple<Integer, Integer> getOffsets(boolean creative) {
		int x = creative
				? 170 + EnderRing.buttonOffsetXCreative
				: 150 + EnderRing.buttonOffsetX;
		int y = creative
				? 5 + EnderRing.buttonOffsetYCreative
				: 61 + EnderRing.buttonOffsetY;
		return new Tuple<>(x, y);
	}
}
