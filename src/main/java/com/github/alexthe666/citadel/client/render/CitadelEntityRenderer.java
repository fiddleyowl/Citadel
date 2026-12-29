package com.github.alexthe666.citadel.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;

public abstract class CitadelEntityRenderer<T extends Entity> extends EntityRenderer<T, CitadelEntityRenderer.State<T>> {

    protected CitadelEntityRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public State<T> createRenderState() {
        return new State<>();
    }

    @Override
    public void extractRenderState(T entity, State<T> state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.entity = entity;
        state.yaw = Mth.lerp(partialTicks, entity.yRotO, entity.getYRot());
    }

    public abstract Identifier getTextureLocation(T entity);

    public static <E extends Entity, S extends EntityRenderState> void submitPassenger(EntityRenderer<? super E, S> renderer, E entity, float yaw, float partialTicks, PoseStack poseStack, SubmitNodeCollector collector, int light) {
        S state = renderer.createRenderState(entity, partialTicks);
        state.lightCoords = light;
        if (state instanceof State<?> passenger) {
            passenger.yaw = yaw;
        }
        renderer.submit(state, poseStack, collector, Minecraft.getInstance().gameRenderer.gameRenderState().levelRenderState.cameraRenderState);
    }

    public static class State<T extends Entity> extends EntityRenderState {
        public T entity;
        public float yaw;
    }
}
