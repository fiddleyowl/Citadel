package com.github.alexthe666.citadel.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.OrderedSubmitNodeCollector;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.util.ARGB;

import java.util.Arrays;

/**
 * Captures already transformed vertices before another entity or particle changes the model pose.
 * A submission may be drawn more than once by the translucent passes.
 */
public class GeometryBuffer implements VertexConsumer, SubmitNodeCollector.CustomGeometryRenderer {
    private static final int STRIDE = 15;
    private int[] vertices = new int[4 * STRIDE];
    private int offset = -STRIDE;

    public static VertexConsumer submit(OrderedSubmitNodeCollector collector, RenderType type) {
        GeometryBuffer geometry = new GeometryBuffer();
        collector.submitCustomGeometry(new PoseStack(), type, geometry);
        return geometry;
    }

    @Override
    public VertexConsumer addVertex(float x, float y, float z) {
        offset += STRIDE;
        if (offset == vertices.length) {
            vertices = Arrays.copyOf(vertices, vertices.length * 2);
        }
        vertices[offset] = Float.floatToRawIntBits(x);
        vertices[offset + 1] = Float.floatToRawIntBits(y);
        vertices[offset + 2] = Float.floatToRawIntBits(z);
        return this;
    }

    @Override
    public VertexConsumer setColor(int red, int green, int blue, int alpha) {
        return setColor(ARGB.color(alpha, red, green, blue));
    }

    @Override
    public VertexConsumer setColor(int color) {
        vertices[offset + 3] = color;
        return this;
    }

    @Override
    public VertexConsumer setUv(float u, float v) {
        vertices[offset + 4] = Float.floatToRawIntBits(u);
        vertices[offset + 5] = Float.floatToRawIntBits(v);
        return this;
    }

    @Override
    public VertexConsumer setUv1(int u, int v) {
        vertices[offset + 6] = u & 65535 | v << 16;
        return this;
    }

    @Override
    public VertexConsumer setUv2(int u, int v) {
        vertices[offset + 7] = u & 65535 | v << 16;
        return this;
    }

    @Override
    public VertexConsumer setNormal(float x, float y, float z) {
        vertices[offset + 8] = Float.floatToRawIntBits(x);
        vertices[offset + 9] = Float.floatToRawIntBits(y);
        vertices[offset + 10] = Float.floatToRawIntBits(z);
        return this;
    }

    @Override
    public VertexConsumer setUv3(float u, float v) {
        vertices[offset + 11] = Float.floatToRawIntBits(u);
        vertices[offset + 12] = Float.floatToRawIntBits(v);
        vertices[offset + 14] |= 1;
        return this;
    }

    @Override
    public VertexConsumer setLineWidth(float width) {
        vertices[offset + 13] = Float.floatToRawIntBits(width);
        vertices[offset + 14] |= 2;
        return this;
    }

    private float value(int index) {
        return Float.intBitsToFloat(vertices[index]);
    }

    @Override
    public void render(PoseStack.Pose pose, VertexConsumer buffer) {
        for (int i = 0; i <= offset; i += STRIDE) {
            buffer.addVertex(value(i), value(i + 1), value(i + 2), vertices[i + 3], value(i + 4), value(i + 5),
                    vertices[i + 6], vertices[i + 7], value(i + 8), value(i + 9), value(i + 10));
            if ((vertices[i + 14] & 1) != 0) {
                buffer.setUv3(value(i + 11), value(i + 12));
            }
            if ((vertices[i + 14] & 2) != 0) {
                buffer.setLineWidth(value(i + 13));
            }
        }
    }
}
