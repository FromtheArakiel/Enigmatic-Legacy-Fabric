package dev.arakiel.enigmaticlegacy.config;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import dev.arakiel.enigmaticlegacy.EnigmaticLegacy;
import dev.arakiel.enigmaticlegacy.objects.Perhaps;
import dev.arakiel.gemini.config.ConfigEntry;
import dev.arakiel.gemini.config.ConfigHandle;
import dev.arakiel.gemini.config.GeminiConfig;

/**
 * Direct Gemini Config-backed option store used by the mod's configuration sections.
 */
public final class EnigmaticConfig {
	public static final class Storage {
		@ConfigEntry(value = "entries", comment = "Enigmatic Legacy configuration values.")
		public List<String> entries = new ArrayList<>();

		public Storage() {

		}
	}

	private record Value(String type, String value) {

	}

	public static final class Builder {
		private final ConfigHandle<Storage> handle;
		private final boolean client;
		private final Map<String, Value> values = new LinkedHashMap<>();
		private String category = "General";
		private String prefix = "";
		private boolean clientOnly;

		private Builder(String name, boolean client) {
			String id = name.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9._-]", "_");
			this.handle = GeminiConfig.register(EnigmaticLegacy.MODID, id, true, Storage.class);
			this.client = client;
			this.readValues();
		}

		public static Builder common(String name) {
			return new Builder(name, false);
		}

		public static Builder client(String name) {
			return new Builder(name, true);
		}

		public Builder loadConfigFile() {
			return this;
		}

		public Builder pushCategory(String category) {
			this.category = category;
			return this;
		}

		public Builder pushCategory(String category, String comment) {
			return this.pushCategory(category);
		}

		public Builder popCategory() {
			this.category = "General";
			return this;
		}

		public String getCurrentCategory() {
			return this.category;
		}

		public Builder pushPrefix(String prefix) {
			this.prefix = prefix;
			return this;
		}

		public Builder popPrefix() {
			this.prefix = "";
			return this;
		}

		public Builder comment(String comment) {
			return this;
		}

		public Builder min(double min) {
			return this;
		}

		public Builder max(double max) {
			return this;
		}

		public Builder minMax(double value) {
			return this;
		}

		public Builder sync() {
			return this;
		}

		public Builder nosync() {
			return this;
		}

		public Builder sync(boolean synchronizedValue) {
			return this;
		}

		public Builder clientOnly() {
			this.clientOnly = true;
			return this;
		}

		public Builder clientOnly(boolean clientOnly) {
			this.clientOnly = clientOnly;
			return this;
		}

		public Builder forceSynchronized(boolean forced) {
			return this;
		}

		public Builder deferInvocation(boolean deferred) {
			return this;
		}

		public Builder setReloadable() {
			return this;
		}

		public Builder pushTerminateNonInvokedKeys(boolean terminate) {
			return this;
		}

		public boolean isClient() {
			return this.client;
		}

		public boolean getBoolean(String name, boolean defaultValue) {
			if (this.clientOnly && !this.client) {
				return defaultValue;
			}
			return Boolean.parseBoolean(this.read("boolean", this.key(name), Boolean.toString(defaultValue)));
		}

		public int getInt(String name, int defaultValue) {
			if (this.clientOnly && !this.client) {
				return defaultValue;
			}
			try {
				return Integer.parseInt(this.read("integer", this.key(name), Integer.toString(defaultValue)));
			} catch (NumberFormatException exception) {
				return defaultValue;
			}
		}

		public double getDouble(String name, double defaultValue) {
			if (this.clientOnly && !this.client) {
				return defaultValue;
			}
			try {
				return Double.parseDouble(this.read("double", this.key(name), Double.toString(defaultValue)));
			} catch (NumberFormatException exception) {
				return defaultValue;
			}
		}

		public String getString(String name, String defaultValue) {
			return this.getString(name, defaultValue, (String[]) null);
		}

		public String getString(String name, String defaultValue, String... validValues) {
			if (this.clientOnly && !this.client) {
				return defaultValue;
			}
			String value = this.read("string", this.key(name), defaultValue);
			if (validValues == null || validValues.length == 0) {
				return value;
			}
			for (String valid : validValues) {
				if (valid.equals(value)) {
					return value;
				}
			}
			return defaultValue;
		}

		public Perhaps getPerhaps(String name, int defaultPercentage) {
			int value = this.getInt(name, defaultPercentage);
			return new Perhaps(Math.max(0, Math.min(100, value)));
		}

		@SafeVarargs
		public final <V extends Enum<V>> V getEnum(String name, V defaultValue, V... validValues) {
			if (this.clientOnly && !this.client) {
				return defaultValue;
			}
			String stored = this.read("enum", this.key(name), defaultValue.name());
			V[] allowed = defaultValue.getDeclaringClass().getEnumConstants();
			for (V value : allowed) {
				if (value.name().equalsIgnoreCase(stored)) {
					return value;
				}
			}
			return defaultValue;
		}

		public String[] getStringList(String name, String category, String[] defaultValues, String comment) {
			String key = category + "$" + name;
			String stored = this.read("list", key, encodeList(defaultValues));
			return decodeList(stored, defaultValues);
		}

		public Builder build() {
			List<String> encoded = new ArrayList<>(this.values.size());
			for (Map.Entry<String, Value> entry : this.values.entrySet()) {
				encoded.add(encode(entry.getKey(), entry.getValue()));
			}
			this.handle.value().entries = encoded;
			this.handle.save();
			return this;
		}

		private String key(String name) {
			return this.category + "$" + this.prefix + name;
		}

		private String read(String type, String key, String fallback) {
			Value value = this.values.get(key);
			if (value == null) {
				this.values.put(key, new Value(type, fallback));
				return fallback;
			}
			return value.value();
		}

		private void readValues() {
			for (String encoded : this.handle.value().entries) {
				String[] parts = encoded.split(":", 3);
				if (parts.length != 3) {
					continue;
				}
				try {
					Base64.Decoder decoder = Base64.getUrlDecoder();
					String key = new String(decoder.decode(parts[1]), StandardCharsets.UTF_8);
					String value = new String(decoder.decode(parts[2]), StandardCharsets.UTF_8);
					this.values.put(key, new Value(parts[0], value));
				} catch (IllegalArgumentException exception) {
					EnigmaticLegacy.LOGGER.warn("Ignoring malformed Gemini config entry.");
				}
			}
		}
	}

	private EnigmaticConfig() {

	}

	private static String encode(String key, Value value) {
		Base64.Encoder encoder = Base64.getUrlEncoder().withoutPadding();
		return value.type() + ":" + encoder.encodeToString(key.getBytes(StandardCharsets.UTF_8)) + ":"
				+ encoder.encodeToString(value.value().getBytes(StandardCharsets.UTF_8));
	}

	private static String encodeList(String[] values) {
		Base64.Encoder encoder = Base64.getUrlEncoder().withoutPadding();
		List<String> encoded = new ArrayList<>(values.length);
		for (String value : values) {
			encoded.add(encoder.encodeToString(value.getBytes(StandardCharsets.UTF_8)));
		}
		return String.join(",", encoded);
	}

	private static String[] decodeList(String stored, String[] fallback) {
		if (stored.isEmpty()) {
			return fallback.clone();
		}
		Base64.Decoder decoder = Base64.getUrlDecoder();
		String[] parts = stored.split(",");
		String[] values = new String[parts.length];
		try {
			for (int i = 0; i < parts.length; i++) {
				values[i] = new String(decoder.decode(parts[i]), StandardCharsets.UTF_8);
			}
			return values;
		} catch (IllegalArgumentException exception) {
			return fallback.clone();
		}
	}

}
