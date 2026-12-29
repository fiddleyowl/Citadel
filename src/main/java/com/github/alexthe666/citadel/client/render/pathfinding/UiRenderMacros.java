package com.github.alexthe666.citadel.client.render.pathfinding;

import com.mojang.blaze3d.vertex.*;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.util.ARGB;
import org.joml.Vector3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

/**
 * Our replacement for GuiComponent.
 * TODO: move to shared lib
 * FIXME::Not test in 1.21
 */
public class UiRenderMacros {
    public static final double HALF_BIAS = 0.5;

    public static void drawLineRectGradient(final GuiGraphicsExtractor ps,
                                            final int x,
                                            final int y,
                                            final int w,
                                            final int h,
                                            final int argbColorStart,
                                            final int argbColorEnd) {
        drawLineRectGradient(ps, x, y, w, h, argbColorStart, argbColorEnd, 1);
    }

    public static void drawLineRectGradient(final GuiGraphicsExtractor ps,
                                            final int x,
                                            final int y,
                                            final int w,
                                            final int h,
                                            final int argbColorStart,
                                            final int argbColorEnd,
                                            final int lineWidth) {
        drawLineRectGradient(ps,
                x,
                y,
                w,
                h,
                (argbColorStart >> 16) & 0xff,
                (argbColorEnd >> 16) & 0xff,
                (argbColorStart >> 8) & 0xff,
                (argbColorEnd >> 8) & 0xff,
                argbColorStart & 0xff,
                argbColorEnd & 0xff,
                (argbColorStart >> 24) & 0xff,
                (argbColorEnd >> 24) & 0xff,
                lineWidth);
    }

    public static void drawLineRectGradient(final GuiGraphicsExtractor ps,
                                            final int x,
                                            final int y,
                                            final int w,
                                            final int h,
                                            final int redStart,
                                            final int redEnd,
                                            final int greenStart,
                                            final int greenEnd,
                                            final int blueStart,
                                            final int blueEnd,
                                            final int alphaStart,
                                            final int alphaEnd,
                                            final int lineWidth) {
        if (lineWidth < 1 || (alphaStart == 0 && alphaEnd == 0)) {
            return;
        }

        final int start = ARGB.color(alphaStart, redStart, greenStart, blueStart);
        final int end = ARGB.color(alphaEnd, redEnd, greenEnd, blueEnd);
        ps.fill(x, y, x + w, y + lineWidth, start);
        ps.fill(x, y + h - lineWidth, x + w, y + h, end);
        ps.fillGradient(x, y + lineWidth, x + lineWidth, y + h - lineWidth, start, end);
        ps.fillGradient(x + w - lineWidth, y + lineWidth, x + w, y + h - lineWidth, start, end);
    }

    public static void drawLineRect(final GuiGraphicsExtractor ps, final int x, final int y, final int w, final int h, final int argbColor) {
        drawLineRect(ps, x, y, w, h, argbColor, 1);
    }

    public static void drawLineRect(final GuiGraphicsExtractor ps,
                                    final int x,
                                    final int y,
                                    final int w,
                                    final int h,
                                    final int argbColor,
                                    final int lineWidth) {
        drawLineRect(ps,
                x,
                y,
                w,
                h,
                (argbColor >> 16) & 0xff,
                (argbColor >> 8) & 0xff,
                argbColor & 0xff,
                (argbColor >> 24) & 0xff,
                lineWidth);
    }

    public static void drawLineRect(final GuiGraphicsExtractor ps,
                                    final int x,
                                    final int y,
                                    final int w,
                                    final int h,
                                    final int red,
                                    final int green,
                                    final int blue,
                                    final int alpha,
                                    final int lineWidth) {
        if (lineWidth < 1 || alpha == 0) {
            return;
        }

        final int color = ARGB.color(alpha, red, green, blue);
        drawLineRectGradient(ps, x, y, w, h, color, color, lineWidth);
    }

    public static void fill(final GuiGraphicsExtractor ps, final int x, final int y, final int w, final int h, final int argbColor) {
        fill(ps, x, y, w, h, (argbColor >> 16) & 0xff, (argbColor >> 8) & 0xff, argbColor & 0xff, (argbColor >> 24) & 0xff);
    }

    public static void fill(final GuiGraphicsExtractor ps,
                            final int x,
                            final int y,
                            final int w,
                            final int h,
                            final int red,
                            final int green,
                            final int blue,
                            final int alpha) {
        if (alpha == 0) {
            return;
        }

        ps.fill(x, y, x + w, y + h, ARGB.color(alpha, red, green, blue));
    }


    public static void fillGradient(final GuiGraphicsExtractor ps,
                                    final int x,
                                    final int y,
                                    final int w,
                                    final int h,
                                    final int argbColorStart,
                                    final int argbColorEnd) {
        fillGradient(ps,
                x,
                y,
                w,
                h,
                (argbColorStart >> 16) & 0xff,
                (argbColorEnd >> 16) & 0xff,
                (argbColorStart >> 8) & 0xff,
                (argbColorEnd >> 8) & 0xff,
                argbColorStart & 0xff,
                argbColorEnd & 0xff,
                (argbColorStart >> 24) & 0xff,
                (argbColorEnd >> 24) & 0xff);
    }

    public static void fillGradient(final GuiGraphicsExtractor ps,
                                    final int x,
                                    final int y,
                                    final int w,
                                    final int h,
                                    final int redStart,
                                    final int redEnd,
                                    final int greenStart,
                                    final int greenEnd,
                                    final int blueStart,
                                    final int blueEnd,
                                    final int alphaStart,
                                    final int alphaEnd) {
        if (alphaStart == 0 && alphaEnd == 0) {
            return;
        }

        ps.fillGradient(x, y, x + w, y + h, ARGB.color(alphaStart, redStart, greenStart, blueStart), ARGB.color(alphaEnd, redEnd, greenEnd, blueEnd));
    }

    public static void hLine(final GuiGraphicsExtractor ps, final int x, final int xEnd, final int y, final int argbColor) {
        line(ps, x, y, xEnd, y, (argbColor >> 16) & 0xff, (argbColor >> 8) & 0xff, argbColor & 0xff, (argbColor >> 24) & 0xff);
    }

    public static void hLine(final GuiGraphicsExtractor ps,
                             final int x,
                             final int xEnd,
                             final int y,
                             final int red,
                             final int green,
                             final int blue,
                             final int alpha) {
        line(ps, x, y, xEnd, y, red, green, blue, alpha);
    }

    public static void vLine(final GuiGraphicsExtractor ps, final int x, final int y, final int yEnd, final int argbColor) {
        line(ps, x, y, x, yEnd, (argbColor >> 16) & 0xff, (argbColor >> 8) & 0xff, argbColor & 0xff, (argbColor >> 24) & 0xff);
    }

    public static void vLine(final GuiGraphicsExtractor ps,
                             final int x,
                             final int y,
                             final int yEnd,
                             final int red,
                             final int green,
                             final int blue,
                             final int alpha) {
        line(ps, x, y, x, yEnd, red, green, blue, alpha);
    }

    public static void line(final GuiGraphicsExtractor ps, final int x, final int y, final int xEnd, final int yEnd, final int argbColor) {
        line(ps, x, y, xEnd, yEnd, (argbColor >> 16) & 0xff, (argbColor >> 8) & 0xff, argbColor & 0xff, (argbColor >> 24) & 0xff);
    }

    public static void line(final GuiGraphicsExtractor ps,
                            final int x,
                            final int y,
                            final int xEnd,
                            final int yEnd,
                            final int red,
                            final int green,
                            final int blue,
                            final int alpha) {
        if (alpha == 0) {
            return;
        }

        ps.pose().pushMatrix();
        ps.pose().translate(x, y);
        ps.pose().rotate((float) Math.atan2(yEnd - y, xEnd - x));
        ps.fill(0, 0, (int) Math.round(Math.hypot(xEnd - x, yEnd - y)), 1, ARGB.color(alpha, red, green, blue));
        ps.pose().popMatrix();
    }

    public static void blit(final GuiGraphicsExtractor ps, final Identifier rl, final int x, final int y, final int w, final int h) {
        blit(ps, rl, x, y, w, h, 0.0f, 0.0f, 1.0f, 1.0f);
    }

    public static void blit(final GuiGraphicsExtractor ps,
                            final Identifier rl,
                            final int x,
                            final int y,
                            final int w,
                            final int h,
                            final int u,
                            final int v,
                            final int mapW,
                            final int mapH) {
        blit(ps, rl, x, y, w, h, (float) u / mapW, (float) v / mapH, (float) (u + w) / mapW, (float) (v + h) / mapH);
    }

    public static void blit(final GuiGraphicsExtractor ps,
                            final Identifier rl,
                            final int x,
                            final int y,
                            final int w,
                            final int h,
                            final int u,
                            final int v,
                            final int uW,
                            final int vH,
                            final int mapW,
                            final int mapH) {
        blit(ps, rl, x, y, w, h, (float) u / mapW, (float) v / mapH, (float) (u + uW) / mapW, (float) (v + vH) / mapH);
    }

    public static void blit(final GuiGraphicsExtractor ps,
                            final Identifier rl,
                            final int x,
                            final int y,
                            final int w,
                            final int h,
                            final float uMin,
                            final float vMin,
                            final float uMax,
                            final float vMax) {
        ps.blit(rl, x, y, x + w, y + h, uMin, uMax, vMin, vMax);
    }

    /**
     * Draws texture without scaling so one texel is one pixel, using repeatable texture center.
     * TODO: Nightenom - rework to better algoritm from pgr, also texture extensions?
     *
     * @param ps            MatrixStack
     * @param rl            image ResLoc
     * @param x             start target coords [pixels]
     * @param y             start target coords [pixels]
     * @param width         target rendering box [pixels]
     * @param height        target rendering box [pixels]
     * @param u             texture start offset [texels]
     * @param v             texture start offset [texels]
     * @param uWidth        texture rendering box [texels]
     * @param vHeight       texture rendering box [texels]
     * @param textureWidth  texture file size [texels]
     * @param textureHeight texture file size [texels]
     * @param uRepeat       offset relative to u, v [texels], smaller than uWidth
     * @param vRepeat       offset relative to u, v [texels], smaller than vHeight
     * @param repeatWidth   size of repeatable box in texture [texels], smaller than or equal uWidth - uRepeat
     * @param repeatHeight  size of repeatable box in texture [texels], smaller than or equal vHeight - vRepeat
     */
    protected static void blitRepeatable(final GuiGraphicsExtractor ps,
                                         final Identifier rl,
                                         final int x, final int y,
                                         final int width, final int height,
                                         final int u, final int v,
                                         final int uWidth, final int vHeight,
                                         final int textureWidth, final int textureHeight,
                                         final int uRepeat, final int vRepeat,
                                         final int repeatWidth, final int repeatHeight) {
        if (uRepeat < 0 || vRepeat < 0 || uRepeat >= uWidth || vRepeat >= vHeight || repeatWidth < 1 || repeatHeight < 1
                || repeatWidth > uWidth - uRepeat || repeatHeight > vHeight - vRepeat) {
            throw new IllegalArgumentException("Repeatable box is outside of texture box");
        }

        final int repeatCountX = Math.max(1, Math.max(0, width - (uWidth - repeatWidth)) / repeatWidth);
        final int repeatCountY = Math.max(1, Math.max(0, height - (vHeight - repeatHeight)) / repeatHeight);

        // main
        for (int i = 0; i < repeatCountX; i++) {
            final int uAdjust = i == 0 ? 0 : uRepeat;
            final int xStart = x + uAdjust + i * repeatWidth;
            final int w = Math.min(repeatWidth + uRepeat - uAdjust, width - (uWidth - uRepeat - repeatWidth));
            final float minU = (float) (u + uAdjust) / textureWidth;
            final float maxU = (float) (u + uAdjust + w) / textureWidth;

            for (int j = 0; j < repeatCountY; j++) {
                final int vAdjust = j == 0 ? 0 : vRepeat;
                final int yStart = y + vAdjust + j * repeatHeight;
                final int h = Math.min(repeatHeight + vRepeat - vAdjust, height - (vHeight - vRepeat - repeatHeight));
                final float minV = (float) (v + vAdjust) / textureHeight;
                final float maxV = (float) (v + vAdjust + h) / textureHeight;

                ps.blit(rl, xStart, yStart, xStart + w, yStart + h, minU, maxU, minV, maxV);
            }
        }

        final int xEnd = x + Math.min(uRepeat + repeatCountX * repeatWidth, width - (uWidth - uRepeat - repeatWidth));
        final int yEnd = y + Math.min(vRepeat + repeatCountY * repeatHeight, height - (vHeight - vRepeat - repeatHeight));
        final int uLeft = width - (xEnd - x);
        final int vLeft = height - (yEnd - y);
        final float restMinU = (float) (u + uWidth - uLeft) / textureWidth;
        final float restMaxU = (float) (u + uWidth) / textureWidth;
        final float restMinV = (float) (v + vHeight - vLeft) / textureHeight;
        final float restMaxV = (float) (v + vHeight) / textureHeight;

        // bot border
        for (int i = 0; i < repeatCountX; i++) {
            final int uAdjust = i == 0 ? 0 : uRepeat;
            final int xStart = x + uAdjust + i * repeatWidth;
            final int w = Math.min(repeatWidth + uRepeat - uAdjust, width - uLeft);
            final float minU = (float) (u + uAdjust) / textureWidth;
            final float maxU = (float) (u + uAdjust + w) / textureWidth;

            ps.blit(rl, xStart, yEnd, xStart + w, yEnd + vLeft, minU, maxU, restMinV, restMaxV);
        }

        // left border
        for (int j = 0; j < repeatCountY; j++) {
            final int vAdjust = j == 0 ? 0 : vRepeat;
            final int yStart = y + vAdjust + j * repeatHeight;
            final int h = Math.min(repeatHeight + vRepeat - vAdjust, height - vLeft);
            float minV = (float) (v + vAdjust) / textureHeight;
            float maxV = (float) (v + vAdjust + h) / textureHeight;

            ps.blit(rl, xEnd, yStart, xEnd + uLeft, yStart + h, restMinU, restMaxU, minV, maxV);
        }

        // bot left corner
        ps.blit(rl, xEnd, yEnd, xEnd + uLeft, yEnd + vLeft, restMinU, restMaxU, restMinV, restMaxV);
    }

    public static void populateFillTriangles(final Matrix4f m,
                                             final BufferBuilder buffer,
                                             final int x,
                                             final int y,
                                             final int w,
                                             final int h,
                                             final int red,
                                             final int green,
                                             final int blue,
                                             final int alpha) {
        buffer.addVertex(m, x, y, 0).setColor(red, green, blue, alpha);
        buffer.addVertex(m, x, y + h, 0).setColor(red, green, blue, alpha);
        buffer.addVertex(m, x + w, y, 0).setColor(red, green, blue, alpha);
        buffer.addVertex(m, x + w, y, 0).setColor(red, green, blue, alpha);
        buffer.addVertex(m, x, y + h, 0).setColor(red, green, blue, alpha);
        buffer.addVertex(m, x + w, y + h, 0).setColor(red, green, blue, alpha);
    }

    public static void populateFillGradientTriangles(final Matrix4f m,
                                                     final BufferBuilder buffer,
                                                     final int x,
                                                     final int y,
                                                     final int w,
                                                     final int h,
                                                     final int redStart,
                                                     final int redEnd,
                                                     final int greenStart,
                                                     final int greenEnd,
                                                     final int blueStart,
                                                     final int blueEnd,
                                                     final int alphaStart,
                                                     final int alphaEnd) {
        buffer.addVertex(m, x, y, 0).setColor(redStart, greenStart, blueStart, alphaStart);
        buffer.addVertex(m, x, y + h, 0).setColor(redEnd, greenEnd, blueEnd, alphaEnd);
        buffer.addVertex(m, x + w, y, 0).setColor(redStart, greenStart, blueStart, alphaStart);
        buffer.addVertex(m, x + w, y, 0).setColor(redStart, greenStart, blueStart, alphaStart);
        buffer.addVertex(m, x, y + h, 0).setColor(redEnd, greenEnd, blueEnd, alphaEnd);
        buffer.addVertex(m, x + w, y + h, 0).setColor(redEnd, greenEnd, blueEnd, alphaEnd);
    }

    public static void populateBlitTriangles(final BufferBuilder buffer,
                                             final Matrix4f mat,
                                             final float xStart,
                                             final float xEnd,
                                             final float yStart,
                                             final float yEnd,
                                             final float uMin,
                                             final float uMax,
                                             final float vMin,
                                             final float vMax) {
        buffer.addVertex(mat, xStart, yStart, 0).setUv(uMin, vMin);
        buffer.addVertex(mat, xStart, yEnd, 0).setUv(uMin, vMax);
        buffer.addVertex(mat, xEnd, yStart, 0).setUv(uMax, vMin);
        buffer.addVertex(mat, xEnd, yStart, 0).setUv(uMax, vMin);
        buffer.addVertex(mat, xStart, yEnd, 0).setUv(uMin, vMax);
        buffer.addVertex(mat, xEnd, yEnd, 0).setUv(uMax, vMax);
    }

    /**
     * Render an entity on a GUI.
     *
     * @param poseStack GUI extractor
     * @param x         horizontal center position
     * @param y         vertical bottom position
     * @param scale     scaling factor
     * @param headYaw   adjusts look rotation
     * @param yaw       adjusts body rotation
     * @param pitch     adjusts look rotation
     * @param entity    the entity to render
     */
    public static void drawEntity(final GuiGraphicsExtractor poseStack, final int x, final int y, final double scale,
                                  final float headYaw, final float yaw, final float pitch, final Entity entity) {
        final EntityRenderState state = Minecraft.getInstance().getEntityRenderDispatcher().extractEntity(entity, 1.0F);
        if (state instanceof LivingEntityRenderState living) {
            living.bodyRot = 180.0F + yaw;
            living.yRot = headYaw - yaw;
            living.xRot = -pitch;
        }
        final Quaternionf pitchRotation = Axis.XP.rotationDegrees(pitch);
        final Quaternionf rotation = Axis.ZP.rotationDegrees(180.0F).mul(pitchRotation);
        final int radius = (int) Math.ceil(Math.max(entity.getBbWidth(), entity.getBbHeight()) * scale);
        poseStack.entity(state, (float) scale, new Vector3f(), rotation, pitchRotation, x - radius, y - radius, x + radius, y + radius);
    }
}
