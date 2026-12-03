package dev.arakiel.enigmaticlegacy.integration;

import dev.arakiel.gemini.integration.GeminiIntegration;

@GeminiIntegration("customstartinggear")
public final class CustomStartingGearIntegration {
	private CustomStartingGearIntegration() {

	}

	public void apply() {
		// Availability is exposed through GeminiIntegrations.hasActiveIntegration.
	}

}
