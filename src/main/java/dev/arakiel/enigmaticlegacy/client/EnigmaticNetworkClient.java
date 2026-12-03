package dev.arakiel.enigmaticlegacy.client;

import dev.arakiel.gemini.network.client.GeminiNetworkClient;

public final class EnigmaticNetworkClient {
	private EnigmaticNetworkClient() {

	}

	public static void init() {
		GeminiNetworkClient.init();
	}
}
