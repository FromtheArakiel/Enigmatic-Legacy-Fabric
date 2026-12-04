package dev.arakiel.enigmaticlegacy.client;

import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.arakiel.curiosfabric.client.gui.CuriosScreen;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Tuple;

public abstract class PlayerInventoryButton extends Button {
	private static final int TEXTURE_SIZE = 256;

	protected final AbstractContainerScreen<?> parentGui;
	protected final ResourceLocation texture;
	protected int textureX;
	protected final int textureY;
	protected final int hoverTextureY;
	private boolean recipeBookVisible;

	protected PlayerInventoryButton(
			AbstractContainerScreen<?> parentGui,
			int width,
			int height,
			int textureX,
			int textureY,
			int hoverTextureY,
			ResourceLocation texture,
			OnPress onPress
	) {
		super(0, 0, width, height, Component.empty(), onPress, DEFAULT_NARRATION);
		this.parentGui = parentGui;
		this.textureX = textureX;
		this.textureY = textureY;
		this.hoverTextureY = hoverTextureY;
		this.texture = texture;
	}

	@Override
	protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
		this.active = true;

		if (this.parentGui instanceof InventoryScreen inventory) {
			this.updateRecipeBookPosition(inventory.getRecipeBookComponent().isVisible());
		} else if (this.parentGui instanceof CuriosScreen curios) {
			this.updateRecipeBookPosition(curios.getRecipeBookComponent().isVisible());
		} else if (this.parentGui instanceof CreativeModeInventoryScreen creative
				&& !creative.isInventoryOpen()) {
			this.active = false;
			return;
		}

		if (!this.beforeRender(graphics, mouseX, mouseY, partialTick)) {
			return;
		}

		int textureY = this.isHoveredOrFocused() ? this.hoverTextureY : this.textureY;
		drawTexture(graphics, this.texture, this.getX(), this.getY(), this.width, this.height,
				this.textureX, textureY);
	}

	@Override
	public void renderString(GuiGraphics graphics, net.minecraft.client.gui.Font font, int color) {
		// This is an icon-only button.
	}

	protected abstract boolean beforeRender(
			GuiGraphics graphics,
			int mouseX,
			int mouseY,
			float partialTick
	);

	public abstract Tuple<Integer, Integer> getOffsets(boolean creative);

	private void updateRecipeBookPosition(boolean visible) {
		if (this.recipeBookVisible == visible) {
			return;
		}

		Tuple<Integer, Integer> offsets = this.getOffsets(false);
		var accessor = (dev.arakiel.enigmaticlegacy.mixin.AccessorAbstractContainerScreen) this.parentGui;
		this.setPosition(accessor.enigmaticlegacy$getLeftPos() + offsets.getA(),
				accessor.enigmaticlegacy$getTopPos() + offsets.getB());
		this.recipeBookVisible = visible;
	}

	private static void drawTexture(
			GuiGraphics graphics,
			ResourceLocation texture,
			int x,
			int y,
			int width,
			int height,
			int textureX,
			int textureY
	) {
		float u0 = textureX / (float) TEXTURE_SIZE;
		float u1 = (textureX + width) / (float) TEXTURE_SIZE;
		float v0 = textureY / (float) TEXTURE_SIZE;
		float v1 = (textureY + height) / (float) TEXTURE_SIZE;
		var pose = graphics.pose().last().pose();
		VertexConsumer buffer = graphics.bufferSource().getBuffer(RenderType.text(texture));

		buffer.addVertex(pose, x, y + height, 0.0F).setUv(u0, v1)
				.setUv2(0xF0, 0xF0).setColor(0xFFFFFFFF);
		buffer.addVertex(pose, x + width, y + height, 0.0F).setUv(u1, v1)
				.setUv2(0xF0, 0xF0).setColor(0xFFFFFFFF);
		buffer.addVertex(pose, x + width, y, 0.0F).setUv(u1, v0)
				.setUv2(0xF0, 0xF0).setColor(0xFFFFFFFF);
		buffer.addVertex(pose, x, y, 0.0F).setUv(u0, v0)
				.setUv2(0xF0, 0xF0).setColor(0xFFFFFFFF);
		graphics.flush();
	}
}
