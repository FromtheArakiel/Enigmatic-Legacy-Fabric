package dev.arakiel.enigmaticlegacy.client;

import dev.arakiel.enigmaticlegacy.EnigmaticLegacy;
import dev.arakiel.enigmaticlegacy.api.client.ClientBridge;
import dev.arakiel.gemini.event.GeminiEvents;
import dev.arakiel.gemini.event.client.ClientTickEvent;
import dev.arakiel.gemini.event.client.RenderGuiEvent;
import dev.arakiel.gemini.event.client.ScreenEvent;
import dev.arakiel.enigmaticlegacy.api.events.TickEvent;
import dev.arakiel.enigmaticlegacy.handlers.EnigmaticKeybindHandler;
import dev.arakiel.enigmaticlegacy.proxy.ClientProxy;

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
		EnigmaticLegacy.PROXY = new ClientProxy();
		ClientProxy proxy = (ClientProxy) EnigmaticLegacy.PROXY;
		proxy.loadComplete();

		ClientBridge.playerSupplier = () -> Minecraft.getInstance().player;
		ClientBridge.levelSupplier = () -> Minecraft.getInstance().level;
		ClientBridge.particleSetting = () -> switch (Minecraft.getInstance().options.particles().get()) {
			case ALL -> ClientBridge.PARTICLES_ALL;
			case DECREASED -> ClientBridge.PARTICLES_DECREASED;
			case MINIMAL -> ClientBridge.PARTICLES_MINIMAL;
		};
		ClientBridge.jumpDown = () -> Minecraft.getInstance().options.keyJump.isDown();

		proxy.registerKeyBinds();

		GeminiEvents.listen(ClientTickEvent.class, event -> {
			TickEvent.Phase phase = event.getPhase() == ClientTickEvent.Phase.PRE
					? TickEvent.Phase.START : TickEvent.Phase.END;
			GeminiEvents.post(new TickEvent.ClientTickEvent(phase));
			if (phase == TickEvent.Phase.END) {
				EnigmaticLegacy.PROXY.handleClientTick();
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

		proxy.initClientSetup();
		proxy.initEntityRendering();
		proxy.registerTooltipProviders();
	}

}
