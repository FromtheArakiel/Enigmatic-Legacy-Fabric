package dev.arakiel.enigmaticlegacy.client;

import dev.arakiel.curiosfabric.client.gui.CuriosScreen;
import dev.arakiel.enigmaticlegacy.EnigmaticLegacy;
import dev.arakiel.enigmaticlegacy.mixin.AccessorScreenWidgets;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.resources.ResourceLocation;

public final class PlayerInventoryButtons {
	private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
			EnigmaticLegacy.MODID, "textures/gui/ender_chest_button.png");

	private PlayerInventoryButtons() {
	}

	public static void register() {
		ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) ->
				addButtons(screen));
	}

	private static void addButtons(Screen screen) {
		if (!(screen instanceof InventoryScreen)
				&& !(screen instanceof CreativeModeInventoryScreen)
				&& !(screen instanceof CuriosScreen)) {
			return;
		}

		AbstractContainerScreen<?> gui = (AbstractContainerScreen<?>) screen;
		boolean creative = screen instanceof CreativeModeInventoryScreen;
		EnderChestInventoryButton enderButton = new EnderChestInventoryButton(gui, TEXTURE);
		ToggleMagnetEffectsButton magnetButton = new ToggleMagnetEffectsButton(gui, TEXTURE);

		var accessor = (dev.arakiel.enigmaticlegacy.mixin.AccessorAbstractContainerScreen) gui;
		var enderOffsets = enderButton.getOffsets(creative);
		enderButton.setPosition(accessor.enigmaticlegacy$getLeftPos() + enderOffsets.getA(),
				accessor.enigmaticlegacy$getTopPos() + enderOffsets.getB());
		var magnetOffsets = magnetButton.getOffsets(creative);
		magnetButton.setPosition(accessor.enigmaticlegacy$getLeftPos() + magnetOffsets.getA(),
				accessor.enigmaticlegacy$getTopPos() + magnetOffsets.getB());

		AccessorScreenWidgets screenAccessor = (AccessorScreenWidgets) screen;
		screenAccessor.enigmaticlegacy$addRenderableWidget(enderButton);
		screenAccessor.enigmaticlegacy$addRenderableWidget(magnetButton);
	}
}
