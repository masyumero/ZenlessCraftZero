package io.github.masyumero.zenlesscraftzero.client;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;

import java.util.HashMap;
import java.util.Map;

public class ZCZClientUtil {

    private static final int RADIAL_PROGRESS_SEGMENTS = 36;
    private static final Map<ResourceLocation, RenderType> SEE_THROUGH_TEXTURE_TYPES = new HashMap<>();

    public static MultiBufferSource.BufferSource bufferSource() {
        return Minecraft.getInstance().renderBuffers().bufferSource();
    }

    public static VertexConsumer getBuffer(RenderType type) {
        return bufferSource().getBuffer(type);
    }

    public static void drawTexture(PoseStack poseStack, MultiBufferSource.BufferSource buffer, ResourceLocation texture, float width, float height, int color) {
        drawTextureClippedHorizontally(poseStack, buffer, texture, width, height, color, 1.0F);
    }

    public static void drawTextureClippedHorizontally(PoseStack poseStack, MultiBufferSource.BufferSource buffer, ResourceLocation texture, float width, float height, int color, float uMax) {
        drawTextureSegmentHorizontally(poseStack, buffer, texture, width, height, color, 0.0F, uMax);
    }

    public static void drawTextureSegmentHorizontally(PoseStack poseStack, MultiBufferSource.BufferSource buffer, ResourceLocation texture, float width, float height, int color, float uMin, float uMax) {
        Matrix4f matrix = poseStack.last().pose();

        VertexConsumer consumer = getBuffer(seeThroughTexture(texture));
        float r = ((color >> 16) & 0xFF) / 255.0F;
        float g = ((color >> 8) & 0xFF) / 255.0F;
        float b = (color & 0xFF) / 255.0F;
        float a = ((color >>> 24) & 0xFF) / 255.0F;
        drawTextureVertex(consumer, matrix, width, height, r, g, b, a, uMin, 1.0F);
        drawTextureVertex(consumer, matrix, width, height, r, g, b, a, uMax, 1.0F);
        drawTextureVertex(consumer, matrix, width, height, r, g, b, a, uMax, 0.0F);
        drawTextureVertex(consumer, matrix, width, height, r, g, b, a, uMin, 0.0F);
    }

    public static void drawTextureRadialProgress(PoseStack poseStack, MultiBufferSource.BufferSource buffer, ResourceLocation texture, float width, float height, int color, float centerU, float centerV, float radius, float progress) {
        float clampedProgress = Math.max(0.0F, Math.min(progress, 1.0F));
        if (clampedProgress == 0.0F) {
            return;
        }

        Matrix4f matrix = poseStack.last().pose();
        VertexConsumer consumer = getBuffer(seeThroughTexture(texture));
        int segments = Math.max(1, (int) Math.ceil(clampedProgress * RADIAL_PROGRESS_SEGMENTS));
        float angleStep = (float) (Math.PI * 2.0 * clampedProgress / segments);
        float angle = (float) (-Math.PI / 2.0);
        float r = ((color >> 16) & 0xFF) / 255.0F;
        float g = ((color >> 8) & 0xFF) / 255.0F;
        float b = (color & 0xFF) / 255.0F;
        float a = ((color >>> 24) & 0xFF) / 255.0F;

        for (int i = 0; i < segments; i++) {
            float nextAngle = angle + angleStep;
            float startU = centerU + radius * (float) Math.cos(angle);
            float startV = centerV + radius * (float) Math.sin(angle);
            float endU = centerU + radius * (float) Math.cos(nextAngle);
            float endV = centerV + radius * (float) Math.sin(nextAngle);

            drawTextureVertex(consumer, matrix, width, height, r, g, b, a, centerU, centerV);
            drawTextureVertex(consumer, matrix, width, height, r, g, b, a, endU, endV);
            drawTextureVertex(consumer, matrix, width, height, r, g, b, a, startU, startV);
            drawTextureVertex(consumer, matrix, width, height, r, g, b, a, startU, startV);
            angle = nextAngle;
        }
    }

    private static void drawTextureVertex(VertexConsumer consumer, Matrix4f matrix, float width, float height, float r, float g, float b, float a, float u, float v) {
        float x = -width / 2 + width * u;
        float y = height / 2 - height * v;

        consumer.vertex(matrix, x, y, 0)
                .color(r, g, b, a).uv(u, v)
                .overlayCoords(OverlayTexture.NO_OVERLAY)
                .uv2(LightTexture.FULL_BRIGHT)
                .normal(0, 0, 1).endVertex();
    }

    private static RenderType seeThroughTexture(ResourceLocation texture) {
        return SEE_THROUGH_TEXTURE_TYPES.computeIfAbsent(texture, location ->
                RenderType.create(
                        "zenless_craft_zero_see_through_" + location.toDebugFileName(),
                        DefaultVertexFormat.NEW_ENTITY,
                        VertexFormat.Mode.QUADS,
                        256,
                        true,
                        true,
                        RenderType.CompositeState.builder()
                                .setShaderState(RenderStateShard.RENDERTYPE_ENTITY_TRANSLUCENT_SHADER)
                                .setTextureState(new RenderStateShard.TextureStateShard(location, false, false))
                                .setTransparencyState(RenderStateShard.TRANSLUCENT_TRANSPARENCY)
                                .setDepthTestState(RenderStateShard.NO_DEPTH_TEST)
                                .setCullState(RenderStateShard.NO_CULL)
                                .setWriteMaskState(RenderStateShard.COLOR_WRITE)
                                .setLightmapState(RenderStateShard.LIGHTMAP)
                                .setOverlayState(RenderStateShard.OVERLAY)
                                .createCompositeState(true)
                )
        );
    }
}
