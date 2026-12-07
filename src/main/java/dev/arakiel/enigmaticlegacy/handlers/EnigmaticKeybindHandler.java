package dev.arakiel.enigmaticlegacy.handlers;

import org.lwjgl.glfw.GLFW;

import dev.arakiel.enigmaticlegacy.EnigmaticLegacy;
import dev.arakiel.enigmaticlegacy.config.EnigmaticConfigHandler;
import dev.arakiel.enigmaticlegacy.packets.server.PacketEnderRingKey;
import dev.arakiel.enigmaticlegacy.packets.server.PacketSpellstoneKey;
import dev.arakiel.enigmaticlegacy.packets.server.PacketToggleMagnetEffects;
import dev.arakiel.enigmaticlegacy.packets.server.PacketXPScrollKey;
import dev.arakiel.enigmaticlegacy.registries.EnigmaticItems;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import dev.arakiel.gemini.event.client.ClientTickEvent;
import dev.arakiel.gemini.event.SubscribeEvent;
import dev.arakiel.enigmaticlegacy.api.network.EnigmaticNetwork;

/**
 * Class for creating and handling keybinds on the client.
 * @author Integral
 */

public class EnigmaticKeybindHandler {
	public static boolean checkVariable;

	public KeyMapping enderRingKey;
	public KeyMapping spellstoneAbilityKey;
	public KeyMapping xpScrollKey;
	public KeyMapping magnetRingKey;

	private boolean spaceDown = false;

	/** Registers the three keybinds of the mod through the Fabric keybinding API. */
	public void registerKeyBinds() {
		this.enderRingKey = new KeyMapping("key.enderRing", GLFW.GLFW_KEY_I, "key.categories.enigmaticLegacy");
		this.spellstoneAbilityKey = new KeyMapping("key.spellstoneAbility", GLFW.GLFW_KEY_K, "key.categories.enigmaticLegacy");
		this.xpScrollKey = new KeyMapping("key.xpScroll", GLFW.GLFW_KEY_J, "key.categories.enigmaticLegacy");
		this.magnetRingKey = new KeyMapping("key.magnetRing", GLFW.GLFW_KEY_P, "key.categories.enigmaticLegacy");

		KeyBindingHelper.registerKeyBinding(this.enderRingKey);
		KeyBindingHelper.registerKeyBinding(this.spellstoneAbilityKey);
		KeyBindingHelper.registerKeyBinding(this.xpScrollKey);
		KeyBindingHelper.registerKeyBinding(this.magnetRingKey);
	}

	@SubscribeEvent
	public void onKeyInput(ClientTickEvent event) {
		if (event.getPhase() != ClientTickEvent.Phase.PRE || !Minecraft.getInstance().isWindowActive() || Minecraft.getInstance().player == null)
			return;

		boolean spaceDown = Minecraft.getInstance().options.keyJump.isDown();
		boolean jumpClicked = false;

		if (this.spaceDown != spaceDown) {
			this.spaceDown = spaceDown;
			if (spaceDown) {
				jumpClicked = true;
			}
		}

		if (Minecraft.getInstance().player.isFallFlying()) {
			jumpClicked = Minecraft.getInstance().options.keyJump.isDown();
		}

		if (!EnigmaticConfigHandler.angelBlessingDoubleJump) {
			jumpClicked = false;
		}

		if (this.enderRingKey.consumeClick()) {
			if (Minecraft.getInstance().isWindowActive()) {
				EnigmaticNetwork.sendToServer(new PacketEnderRingKey(true));
			}
		}

		if (this.xpScrollKey.consumeClick()) {
			EnigmaticNetwork.sendToServer(new PacketXPScrollKey(true));
		}

		if (this.magnetRingKey.consumeClick()
				&& (SuperpositionHandler.hasCurio(Minecraft.getInstance().player, EnigmaticItems.MAGNET_RING)
						|| SuperpositionHandler.hasCurio(Minecraft.getInstance().player, EnigmaticItems.SUPER_MAGNET_RING))) {
			EnigmaticNetwork.sendToServer(new PacketToggleMagnetEffects());
		}

		if (this.spellstoneAbilityKey.isDown() && SuperpositionHandler.hasCurio(Minecraft.getInstance().player, EnigmaticItems.ENIGMATIC_ITEM)) {
			EnigmaticNetwork.sendToServer(new PacketSpellstoneKey(true));
		} else if (this.spellstoneAbilityKey.consumeClick() && SuperpositionHandler.hasSpellstone(Minecraft.getInstance().player)) {
			EnigmaticNetwork.sendToServer(new PacketSpellstoneKey(true));
		} else if (jumpClicked) {
			LocalPlayer player = Minecraft.getInstance().player;

			if (!player.isInWater() && !player.onGround() && !player.isCreative() && !player.isSpectator()
					&& SuperpositionHandler.hasCurio(player, EnigmaticItems.ANGEL_BLESSING)) {
				EnigmaticNetwork.sendToServer(new PacketSpellstoneKey(true));
			}
		}
	}

}
