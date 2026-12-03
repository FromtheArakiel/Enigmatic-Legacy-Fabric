package dev.arakiel.enigmaticlegacy.client;

import java.util.Arrays;

import com.mojang.blaze3d.vertex.PoseStack;

import org.joml.Matrix4f;

import dev.arakiel.enigmaticlegacy.EnigmaticLegacy;
import dev.arakiel.enigmaticlegacy.registries.EnigmaticItems;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.world.entity.Entity;

/**
 * Client-only text helpers of the original {@code SuperpositionHandler}.
 */
public final class ClientSuperposition {

	private ClientSuperposition() {

	}

	public static int greatestWidth(Font font, String[] lines) {
		return Arrays.stream(lines).mapToInt(font::width).reduce((num1, num2) -> num1 > num2 ? num1 : num2)
				.getAsInt();
	}

	public static String[] wrapString(String string, Font font, int width) {
		var list = font.getSplitter().splitLines(string, width, Style.EMPTY);
		String[] lines = new String[list.size()];

		for (int i = 0; i < lines.length; i++) {
			FormattedText text = list.get(i);
			lines[i] = text.getString();
		}

		return lines;
	}

	public static void renderInsigniaNameplate(Entity entity, Component name, PoseStack stack, MultiBufferSource buffer,
			int packedLight, EntityRenderDispatcher entityRenderDispatcher, Font font) {
		double d0 = entityRenderDispatcher.distanceToSqr(entity);

		if (d0 < 4096.0D) {
			boolean render = font.width(name) > 0;
			boolean override = false;

			if (!render && entity != Minecraft.getInstance().player
					&& EnigmaticItems.INSIGNIA.canSeeTrueName(Minecraft.getInstance().player)) {
				name = entity.getDisplayName();
				render = override = true;
			}

			boolean flag = !entity.isDiscrete();
			float f = entity.getBbHeight() + 0.5F;
			int i = 0;
			stack.pushPose();
			stack.translate(0.0D, f, 0.0D);
			stack.mulPose(entityRenderDispatcher.cameraOrientation());
			stack.scale(-0.025F, -0.025F, 0.025F);
			Matrix4f matrix4f = stack.last().pose();
			float f1 = Minecraft.getInstance().options.getBackgroundOpacity(0.25F);
			int j = (int) (f1 * 255.0F) << 24;
			float f2 = -font.width(name) / 2;

			if (render) {
				font.drawInBatch(name, f2, i, 553648127, false, matrix4f, buffer,
						flag ? Font.DisplayMode.SEE_THROUGH : Font.DisplayMode.NORMAL, j, packedLight);

				if (flag) {
					font.drawInBatch(name, f2, i, -1, false, matrix4f, buffer, Font.DisplayMode.NORMAL, 0, packedLight);
				}
			}

			if (!override && entity != Minecraft.getInstance().player
					&& EnigmaticItems.INSIGNIA.canSeeTrueName(Minecraft.getInstance().player)) {
				stack.pushPose();
				name = Component.literal("(" + entity.getDisplayName().getString() + ")");
				f2 = -font.width(name) / 2;

				float scale = 0.4F;
				int offset = (int) (-10 * (1.0F / scale));
				stack.scale(scale, scale, scale);
				matrix4f = stack.last().pose();

				font.drawInBatch(name, f2, i - offset, 553648127, false, matrix4f, buffer,
						flag ? Font.DisplayMode.SEE_THROUGH : Font.DisplayMode.NORMAL, j, packedLight);

				if (flag) {
					font.drawInBatch(name, f2, i - offset, -1, false, matrix4f, buffer, Font.DisplayMode.NORMAL, 0,
							packedLight);
				}
				stack.popPose();
			}

			stack.popPose();
		}
	}

}
