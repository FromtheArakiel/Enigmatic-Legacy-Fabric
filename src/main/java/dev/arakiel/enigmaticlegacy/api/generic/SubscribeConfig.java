package dev.arakiel.enigmaticlegacy.api.generic;

import static java.lang.annotation.RetentionPolicy.RUNTIME;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.Target;

import dev.arakiel.enigmaticlegacy.config.EnigmaticConfigHandler;
import dev.arakiel.enigmaticlegacy.handlers.SuperpositionHandler;
import dev.arakiel.enigmaticlegacy.config.EnigmaticConfig;

/**
 * This is used to annotate methods that should receive EnigmaticConfig.Builder object
 * when {@link SuperpositionHandler#dispatchWrapperToHolders(String, EnigmaticConfig.Builder)}
 * is called in {@link EnigmaticConfigHandler#loadCommon(EnigmaticConfig.Builder)} &
 * {@link EnigmaticConfigHandler#loadClient(EnigmaticConfig.Builder)}.
 * @author Integral
 */

@Retention(RUNTIME)
@Target(value = ElementType.METHOD)
public @interface SubscribeConfig {
	public static final boolean defaultReceiveClient = false;

	/**
	 * @return By default only wrapper for common file is dispatched, by some handlers define themselves
	 * to receive client wrapper through overriding return value of this method.
	 */

	boolean receiveClient() default defaultReceiveClient;
}
