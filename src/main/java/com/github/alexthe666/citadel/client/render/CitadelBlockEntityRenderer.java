package com.github.alexthe666.citadel.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;

public interface CitadelBlockEntityRenderer<T extends BlockEntity> extends BlockEntityRenderer<T, CitadelBlockEntityRenderer.State<T>> {

    @Override
    default State<T> createRenderState() {
        return new State<>();
    }

    @Override
    default void extractRenderState(T blockEntity, State<T> state, float partialTicks, Vec3 cameraPosition, ModelFeatureRenderer.CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTicks, cameraPosition, breakProgress);
        state.blockEntity = blockEntity;
        state.partialTicks = partialTicks;
    }

    @Override
    default void submit(State<T> state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        render(state.blockEntity, state.partialTicks, poseStack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY);
    }

    void render(T blockEntity, float partialTicks, PoseStack poseStack, SubmitNodeCollector collector, int light, int overlay);

    class State<T extends BlockEntity> extends BlockEntityRenderState {
        private T blockEntity;
        private float partialTicks;
    }
}
