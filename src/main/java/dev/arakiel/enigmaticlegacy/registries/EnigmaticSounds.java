package dev.arakiel.enigmaticlegacy.registries;

import dev.arakiel.enigmaticlegacy.quotes.Quote;
import dev.arakiel.gemini.registration.annotations.AssignedName;
import dev.arakiel.gemini.registration.container.SoundEventRegistryContainer;
import net.minecraft.sounds.SoundEvent;

public class EnigmaticSounds implements SoundEventRegistryContainer {
	@AssignedName("misc.hhon")
	public static final SoundEvent CHARGED_ON = register("misc.hhon");

	@AssignedName("misc.hhoff")
	public static final SoundEvent CHARGED_OFF = register("misc.hhoff");

	@AssignedName("misc.shield_trigger")
	public static final SoundEvent SHIELD_TRIGGER = register("misc.shield_trigger");

	@AssignedName("misc.deflect")
	public static final SoundEvent DEFLECT = register("misc.deflect");

	@AssignedName("misc.write")
	public static final SoundEvent WRITE = register("misc.write");

	@AssignedName("misc.learn")
	public static final SoundEvent LEARN = register("misc.learn");

	@AssignedName("misc.sword_hit_reject")
	public static final SoundEvent SWORD_HIT_REJECT = register("misc.sword_hit_reject");

	@AssignedName("misc.uneat")
	public static final SoundEvent EAT_REVERSE = register("misc.uneat");

	@AssignedName("misc.pan_clang")
	public static final SoundEvent PAN_CLANG = register("misc.pan_clang");

	@AssignedName("misc.pan_clang_fr")
	public static final SoundEvent PAN_CLANG_FR = register("misc.pan_clang_fr");

	private static SoundEvent register(String name) {
		return SoundEvent.createVariableRangeEvent(ModRegistration.id(name));
	}

	private EnigmaticSounds() {

	}

	public static void init() {
		// Touches the quote registry so the narrator sounds are registered alongside the misc ones.
		Quote.getByID(0);
	}

}
