package dev.arakiel.enigmaticlegacy.integration;

import dev.arakiel.gemini.integration.GeminiIntegration;

@GeminiIntegration("enigmaticlockbox")
public final class LockboxIntegration {
	private LockboxIntegration() {

	}

	public void apply() {
		// Availability is exposed through GeminiIntegrations.hasActiveIntegration.
	}

}
