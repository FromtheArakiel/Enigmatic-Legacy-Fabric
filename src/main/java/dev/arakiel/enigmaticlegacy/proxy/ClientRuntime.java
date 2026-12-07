package dev.arakiel.enigmaticlegacy.proxy;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.UUID;

import dev.arakiel.enigmaticlegacy.EnigmaticLegacy;
import dev.arakiel.enigmaticlegacy.client.EnigmaticLegacyClient;
import dev.arakiel.enigmaticlegacy.client.QuoteHandler;
import dev.arakiel.enigmaticlegacy.client.fx.PermanentItemPickupParticle;
import dev.arakiel.enigmaticlegacy.client.renderers.EndAnchorRenderer;
import dev.arakiel.enigmaticlegacy.client.renderers.EnigmaticElytraLayer;
import dev.arakiel.enigmaticlegacy.client.renderers.PermanentItemRenderer;
import dev.arakiel.enigmaticlegacy.client.renderers.UltimateWitherSkullRenderer;
import dev.arakiel.enigmaticlegacy.gui.PermadeathScreen;
import dev.arakiel.enigmaticlegacy.handlers.SuperpositionHandler;
import dev.arakiel.enigmaticlegacy.handlers.EnigmaticKeybindHandler;
import dev.arakiel.enigmaticlegacy.objects.RevelationTomeToast;
import dev.arakiel.enigmaticlegacy.objects.SlotUnlockedToast;
import dev.arakiel.enigmaticlegacy.registries.EnigmaticEntities;
import dev.arakiel.enigmaticlegacy.registries.EnigmaticItems;
import dev.arakiel.enigmaticlegacy.registries.EnigmaticTiles;
import dev.arakiel.enigmaticlegacy.etherium.client.ShieldAuraLayer;

import dev.arakiel.gemini.event.GeminiEvents;
import dev.arakiel.gemini.event.client.ItemTooltipEvent;
import dev.arakiel.enigmaticlegacy.api.items.TooltipData;
import dev.arakiel.enigmaticlegacy.api.items.TooltipItem;
import dev.arakiel.enigmaticlegacy.quotes.Quote;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.toasts.ToastComponent;
import net.minecraft.client.gui.screens.GenericMessageScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.client.renderer.entity.ArmorStandRenderer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public final class ClientRuntime {
	public static final ClientRuntime INSTANCE = new ClientRuntime();
	private static final Random RANDOM = new Random();
	protected final List<InfinitumCounterEntry> theInfinitumHoldTicks;

	private ClientRuntime() {
		this.theInfinitumHoldTicks = new ArrayList<>();

		GeminiEvents.register(QuoteHandler.INSTANCE);
	}

	public void displayPermadeathScreen() {
		if (Minecraft.getInstance().level != null) {
			boolean local = Minecraft.getInstance().isLocalServer();
			Minecraft.getInstance().level.disconnect();

			if (local) {
			Minecraft.getInstance().disconnect(new GenericMessageScreen(Component.translatable("menu.savingLevel")));
			} else {
				Minecraft.getInstance().disconnect();
			}
		}

		PermadeathScreen permadeath = new PermadeathScreen(new SelectWorldScreen(new TitleScreen()),
				Component.translatable("gui.enigmaticlegacy.permadeathTitle"),
				Component.translatable("message.enigmaticlegacy.permadeath"));
		PermadeathScreen.active = permadeath;
		Minecraft.getInstance().setScreen(permadeath);
	}

	public void clearTransientData() {
		this.theInfinitumHoldTicks.clear();
	}

	public void displayReviveAnimation(int entityID, int reviveType) {
		Player player = this.getClientPlayer();
		Entity entity = player.level().getEntity(entityID);

		if (entity != null) {
			Item item = reviveType == 0 ? EnigmaticItems.COSMIC_SCROLL : EnigmaticItems.THE_CUBE;
			int i = 40;
			Minecraft.getInstance().particleEngine.createTrackingEmitter(entity, ParticleTypes.TOTEM_OF_UNDYING, 30);

			int amount = 50;

			for (int counter = 0; counter <= amount; counter++) {
				player.level().addParticle(ParticleTypes.FLAME, true, entity.getX() + (Math.random() - 0.5), entity.getY() + (entity.getBbHeight()/2) + (Math.random() - 0.5), entity.getZ() + (Math.random() - 0.5), (Math.random() - 0.5D) * 0.2, (Math.random() - 0.5D) * 0.2, (Math.random() - 0.5D) * 0.2);
			}

			player.level().playLocalSound(entity.getX(), entity.getY(), entity.getZ(), SoundEvents.TOTEM_USE, entity.getSoundSource(), 1.0F, 1.0F, false);

			if (entity == player) {
				ItemStack stack = SuperpositionHandler.getCurioStack(player, item);

				if (stack == null) {
					stack = new ItemStack(item, 1);
				}

				Minecraft.getInstance().gameRenderer.displayItemActivation(stack);
			}
		}
	}

	public void handleItemPickup(int pickuper_id, int item_id) {
		try {
			Entity pickuper = Minecraft.getInstance().level.getEntity(pickuper_id);
			Entity entity = Minecraft.getInstance().level.getEntity(item_id);

			// TODO Verify fix... someday

			Minecraft.getInstance().particleEngine.add(new PermanentItemPickupParticle(Minecraft.getInstance().getEntityRenderDispatcher(), Minecraft.getInstance().renderBuffers(), Minecraft.getInstance().level, pickuper, entity));
			Minecraft.getInstance().level.playLocalSound(pickuper.getX(), pickuper.getY(), pickuper.getZ(), SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.2F, (ClientRuntime.RANDOM.nextFloat() - ClientRuntime.RANDOM.nextFloat()) * 1.4F + 2.0F, false);
		} catch (Throwable ex) {
			Exception log = new Exception("Unknown error when rendering permanent item pickup", ex);
			EnigmaticLegacy.LOGGER.catching(log);
		}
	}

	public void initAuxiliaryRender() {
		LivingEntityFeatureRendererRegistrationCallback.EVENT.register((entityType, entityRenderer, registrationHelper, context) -> {
			if (entityRenderer instanceof PlayerRenderer playerRenderer) {
				registrationHelper.register(new EnigmaticElytraLayer<>(playerRenderer, context.getModelSet()));
				registrationHelper.register(new ShieldAuraLayer(playerRenderer, context.getModelSet()));
			} else if (entityType == EntityType.ARMOR_STAND
					&& entityRenderer instanceof ArmorStandRenderer armorStandRenderer) {
				registrationHelper.register(new EnigmaticElytraLayer<>(armorStandRenderer, context.getModelSet()));
			}
		});
	}

	private void registerBlockingProperty(Item item) {
		ItemProperties.register(item, ResourceLocation.parse("blocking"),
				(stack, world, entity, seed) -> entity != null && entity.isUsingItem()
						&& entity.getUseItem() == stack ? 1 : 0);
	}

	public void onClientSetup() {
		this.registerBlockingProperty(EnigmaticItems.INFERNAL_SHIELD);
		this.registerBlockingProperty(EnigmaticItems.ELDRITCH_PAN);

		ItemProperties.register(EnigmaticItems.THE_INFINITUM, ResourceLocation.fromNamespaceAndPath(EnigmaticLegacy.MODID, "the_infinitum_open"), (stack, world, entity, seed) -> {
			if (entity instanceof Player player) {
				for (InfinitumCounterEntry entry : this.theInfinitumHoldTicks) {
					if (entry.getPlayer() == player && entry.getStack() == stack)
						return entry.animValue;
				}

				ItemStack mainhand = player.getMainHandItem();
				ItemStack offhand = player.getOffhandItem();

				if (mainhand == stack || offhand == stack)
					if (SuperpositionHandler.isTheWorthyOne(player)) {
						this.theInfinitumHoldTicks.add(new InfinitumCounterEntry(player, stack));
					}
			}

			return 0;
		});

		BlockEntityRenderers.register(EnigmaticTiles.END_ANCHOR, EndAnchorRenderer::new);
	}

	public void updateInfinitumCounters() {
		for (InfinitumCounterEntry entry : new ArrayList<>(this.theInfinitumHoldTicks)) {
			if (entry.getPlayer() == null || entry.getStack() == null) {
				this.theInfinitumHoldTicks.remove(entry);
				continue;
			}

			ItemStack stack = entry.getStack();
			Player player = entry.getPlayer();
			int holdTicks = entry.counter;
			ItemStack mainhand = player.getMainHandItem();
			ItemStack offhand = player.getOffhandItem();

			if (mainhand == stack || offhand == stack)
				if (SuperpositionHandler.isTheWorthyOne(player)) {
					if (entry.counter > 5) {
						entry.animValue = 1F;
					} else if (entry.counter == 5) {
						entry.animValue = 0.5F;
					} else {
						entry.animValue = 0F;
					}

					entry.counter++;
					continue;
				}

			if (entry.counter <= 0) {
				this.theInfinitumHoldTicks.remove(entry);
			} else {
				if (entry.counter > 5) {
					entry.counter = 5;
				}

				if (entry.counter > 1) {
					entry.animValue = 1F;
				} else if (entry.counter == 1) {
					entry.animValue = 0.5F;
				} else {
					entry.animValue = 0F;
				}

				entry.counter--;

			}
		}
	}

	public void initEntityRendering() {
		EntityRendererRegistry.register(EnigmaticEntities.PERMANENT_ITEM_ENTITY,
				renderManager -> new PermanentItemRenderer(renderManager, Minecraft.getInstance().getItemRenderer()));
		EntityRendererRegistry.register(EnigmaticEntities.ENIGMATIC_POTION, ThrownItemRenderer::new);
		EntityRendererRegistry.register(EnigmaticEntities.ULTIMATE_WITHER_SKULL, UltimateWitherSkullRenderer::new);
	}

	public void loadComplete() {
		this.initAuxiliaryRender();
	}

	public boolean isInVanillaDimension(Player player) {
		return player.level().dimension().equals(Level.OVERWORLD)
				|| player.level().dimension().equals(Level.NETHER)
				|| player.level().dimension().equals(Level.END);
	}

	public boolean isInDimension(Player player, ResourceKey<Level> world) {
		return player.level().dimension().equals(world);
	}

	public Level getCentralWorld() {
		return Minecraft.getInstance().level;
	}

	public UseAnim getVisualBlockAction() {
		return UseAnim.BLOCK;
	}

	public Player getPlayer(UUID playerID) {
		if (Minecraft.getInstance().level != null)
			return Minecraft.getInstance().level.getPlayerByUUID(playerID);
		else
			return null;
	}

	public void pushRevelationToast(ItemStack renderedStack, int xp, int knowledge) {
		ToastComponent gui = Minecraft.getInstance().getToasts();
		gui.addToast(new RevelationTomeToast(renderedStack, xp, knowledge));
	}

	@SuppressWarnings("deprecation")
	public void spawnBonemealParticles(Level world, BlockPos pos, int data) {
		if (data == 0) {
			data = 15;
		}

		BlockState blockstate = world.getBlockState(pos);
		if (!blockstate.isAir()) {
			double d0 = 0.5D;
			double d1;
			if (blockstate.is(Blocks.WATER)) {
				data *= 3;
				d1 = 1.0D;
				d0 = 3.0D;
			} else if (blockstate.isSolidRender(world, pos)) {
				pos = pos.above();
				data *= 3;
				d0 = 3.0D;
				d1 = 1.0D;
			} else {
				d1 = blockstate.getShape(world, pos).max(Direction.Axis.Y);
			}

			world.addParticle(ParticleTypes.HAPPY_VILLAGER, pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, 0.0D, 0.0D, 0.0D);

			for(int i = 0; i < data; ++i) {
				double d2 = RANDOM.nextGaussian() * 0.02D;
				double d3 = RANDOM.nextGaussian() * 0.02D;
				double d4 = RANDOM.nextGaussian() * 0.02D;
				double d5 = 0.5D - d0;
				double d6 = pos.getX() + d5 + RANDOM.nextDouble() * d0 * 2.0D;
				double d7 = pos.getY() + RANDOM.nextDouble() * d1;
				double d8 = pos.getZ() + d5 + RANDOM.nextDouble() * d0 * 2.0D;

				world.addParticle(ParticleTypes.HAPPY_VILLAGER, d6, d7, d8, d2, d3, d4);
			}

		}
	}

	public Player getClientPlayer() {
		return Minecraft.getInstance().player;
	}

	public String getClientUsername() {
		return Minecraft.getInstance().getUser().getName();
	}

	public void handleSlotUnlocked(String type) {
		ItemStack stack;

		if (type.equals("ring"))
			stack = new ItemStack(EnigmaticItems.IRON_RING);
		else if (type.equals("scroll"))
			stack = new ItemStack(EnigmaticItems.THICC_SCROLL);
		else if (type.equals("spellstone"))
			stack = new ItemStack(EnigmaticItems.VOID_PEARL);
		else
			stack = new ItemStack(EnigmaticItems.IRON_RING);

		Minecraft.getInstance().getToasts().addToast(new SlotUnlockedToast(stack, type));
	}

	public void playQuote(Quote quote, int delayTicks) {
		QuoteHandler.INSTANCE.playQuote(quote, delayTicks);
	}

	public boolean isClientLevelReady() {
		Minecraft minecraft = Minecraft.getInstance();
		return minecraft.level != null && minecraft.screen == null;
	}

	public void registerKeyBinds() {
		EnigmaticKeybindHandler keybinds = EnigmaticLegacyClient.KEYBIND_HANDLER;
		keybinds.registerKeyBinds();
		GeminiEvents.register(keybinds);
	}

	public void handleClientTick() {
		this.updateInfinitumCounters();
	}

	public int getInfinitumModelState(ItemStack stack) {
		for (InfinitumCounterEntry entry : this.theInfinitumHoldTicks) {
			if (entry.getStack() == stack) {
				if (entry.animValue >= 1.0F) {
					return 2;
				}
				if (entry.animValue >= 0.5F) {
					return 1;
				}
				return 0;
			}
		}
		return 0;
	}

	public void registerTooltipProviders() {
		GeminiEvents.listen(ItemTooltipEvent.class, event -> {
			if (event.getStack().getItem() instanceof TooltipItem tooltipItem) {
				tooltipItem.addTooltip(event.getStack(), Minecraft.getInstance().level, new TooltipData(
						Screen.hasShiftDown(), Screen.hasControlDown(), Screen.hasAltDown()), event.getLines());
			}
		});
	}

	public void initClientSetup() {
		this.onClientSetup();
	}

	private static class InfinitumCounterEntry {
		private final WeakReference<ItemStack> stack;
		private final WeakReference<Player> player;
		private int counter = 0;
		private float animValue = 0F;

		public InfinitumCounterEntry(Player player, ItemStack stack) {
			this.player = new WeakReference<>(player);
			this.stack = new WeakReference<>(stack);
		}

		public Player getPlayer() {
			return this.player.get();
		}

		public ItemStack getStack() {
			return this.stack.get();
		}
	}

}
