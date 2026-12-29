package com.github.alexthe666.citadel.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.particle.ParticleGroup;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.state.level.ParticleGroupRenderState;

import java.util.ArrayList;
import java.util.List;

public abstract class CitadelParticle extends Particle {
    public static final ParticleRenderType GROUP = new ParticleRenderType("citadel:custom", "CIT");
    protected float rCol = 1.0F;
    protected float gCol = 1.0F;
    protected float bCol = 1.0F;
    protected float alpha = 1.0F;
    protected float roll;
    protected float oRoll;

    protected CitadelParticle(ClientLevel level, double x, double y, double z) {
        super(level, x, y, z);
    }

    protected CitadelParticle(ClientLevel level, double x, double y, double z, double xd, double yd, double zd) {
        super(level, x, y, z, xd, yd, zd);
    }

    public void setColor(float red, float green, float blue) {
        this.rCol = red;
        this.gCol = green;
        this.bCol = blue;
    }

    protected void setAlpha(float alpha) {
        this.alpha = alpha;
    }

    @Override
    public ParticleRenderType getGroup() {
        return GROUP;
    }

    public boolean shouldCull() {
        return true;
    }

    public abstract void extract(Frame frame, Camera camera, float partialTick);

    public static class Group extends ParticleGroup<CitadelParticle> {
        public Group(ParticleEngine engine) {
            super(engine);
        }

        @Override
        public ParticleGroupRenderState extractRenderState(Frustum frustum, Camera camera, float partialTick) {
            Frame frame = new Frame();
            for (CitadelParticle particle : particles) {
                if (!particle.shouldCull() || frustum.isVisible(particle.getBoundingBox())) {
                    particle.extract(frame, camera, partialTick);
                }
            }
            return frame;
        }
    }

    public static class Frame implements ParticleGroupRenderState {
        private final List<ParticleGroupRenderState> draws = new ArrayList<>();
        private final PoseStack poseStack = new PoseStack();

        public VertexConsumer getBuffer(RenderType type) {
            GeometryBuffer geometry = new GeometryBuffer();
            draws.add((collector, camera) -> collector.submitCustomGeometry(poseStack, type, geometry));
            return geometry;
        }

        public void add(ParticleGroupRenderState draw) {
            draws.add(draw);
        }

        @Override
        public void submit(SubmitNodeCollector collector, CameraRenderState camera) {
            for (ParticleGroupRenderState draw : draws) {
                draw.submit(collector, camera);
            }
        }
    }
}
