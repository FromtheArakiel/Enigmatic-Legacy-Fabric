package dev.arakiel.enigmaticlegacy.client;

import dev.arakiel.enigmaticlegacy.EnigmaticLegacy;
import dev.arakiel.enigmaticlegacy.api.client.ClientBridge;
import dev.arakiel.gemini.event.GeminiEvents;
import dev.arakiel.gemini.event.client.ClientTickEvent;
import dev.arakiel.gemini.event.client.RenderGuiEvent;
import dev.arakiel.gemini.event.client.ScreenEvent;
import dev.arakiel.enigmaticlegacy.handlers.EnigmaticKeybindHandler;
import dev.arakiel.enigmaticlegacy.proxy.ClientRuntime;

import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.Minecraft;

public class EnigmaticLegacyClient implements ClientModInitializer {
	public static final EnigmaticKeybindHandler KEYBIND_HANDLER = new EnigmaticKeybindHandler();

	@Override
	public void onInitializeClient() {
		ClientItemModelVariants.register();
		ClientHeldItemModels.register();
		PlayerInventoryButtons.register();
		EnigmaticNetworkClient.init();
		ClientRuntime clientRuntime = ClientRuntime.INSTANCE;
		clientRuntime.loadComplete();

		ClientBridge.playerSupplier = () -> Minecraft.getInstance().player;
		ClientBridge.levelSupplier = () -> Minecraft.getInstance().level;
		ClientBridge.particleSetting = () -> switch (Minecraft.getInstance().options.particles().get()) {
			case ALL -> ClientBridge.PARTICLES_ALL;
			case DECREASED -> ClientBridge.PARTICLES_DECREASED;
			case MINIMAL -> ClientBridge.PARTICLES_MINIMAL;
		};
		ClientBridge.jumpDown = () -> Minecraft.getInstance().options.keyJump.isDown();

		clientRuntime.registerKeyBinds();

		GeminiEvents.listen(ClientTickEvent.class, event -> {
			if (event.getPhase() == ClientTickEvent.Phase.POST) {
				ClientRuntime.INSTANCE.handleClientTick();
			}
		});
		GeminiEvents.listen(RenderGuiEvent.class, event -> {
			if (event.getPhase() == RenderGuiEvent.Phase.POST) {
				QuoteHandler.INSTANCE.onOverlayRender(event.getGraphics());
			}
		});
		GeminiEvents.listen(ScreenEvent.class, event -> {
			if (event.getPhase() == ScreenEvent.Phase.RENDER_POST && event.getGraphics() != null) {
				QuoteHandler.INSTANCE.onScreenRender(event.getGraphics());
			}
		});

		clientRuntime.initClientSetup();
		clientRuntime.initEntityRendering();
		clientRuntime.registerTooltipProviders();
	}

}
