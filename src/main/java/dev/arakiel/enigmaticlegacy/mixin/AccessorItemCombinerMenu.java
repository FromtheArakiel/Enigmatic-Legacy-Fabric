package dev.arakiel.enigmaticlegacy.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ItemCombinerMenu;
import net.minecraft.world.inventory.ResultContainer;

@Mixin(ItemCombinerMenu.class)
public interface AccessorItemCombinerMenu {

	@Accessor("inputSlots")
	Container enigmaticlegacy$getInputSlots();

	@Accessor("resultSlots")
	ResultContainer enigmaticlegacy$getResultSlots();

	@Accessor("player")
	Player enigmaticlegacy$getPlayer();

}
