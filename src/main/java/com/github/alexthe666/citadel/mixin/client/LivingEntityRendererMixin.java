package com.github.alexthe666.citadel.mixin.client;

import com.github.alexthe666.citadel.CitadelConstants;
import com.github.alexthe666.citadel.client.event.EventLivingRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import net.neoforged.neoforge.common.NeoForge;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.LivingEntity;

@Mixin(LivingEntityRenderer.class)
public class LivingEntityRendererMixin<T extends LivingEntity> {

    @Shadow
    protected EntityModel model;

    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;F)V", at = @At("TAIL"))
    private void citadel_extractEntity(T entity, LivingEntityRenderState state, float partialTicks, CallbackInfo ci) {
        state.setRenderData(EventLivingRenderer.ENTITY, entity);
    }

    @Inject(
            method = "setupRotations",
            remap = CitadelConstants.REMAPREFS,
            at = @At(value = "RETURN")
    )
    protected void citadel_setupRotations(LivingEntityRenderState state, PoseStack poseStack, float yBodyRot, float scale, CallbackInfo ci) {
        LivingEntity entity = state.getRenderData(EventLivingRenderer.ENTITY);
        if (entity == null) return;
        EventLivingRenderer.SetupRotations event = new EventLivingRenderer.SetupRotations(entity, model, poseStack, yBodyRot, state.partialTick);
        NeoForge.EVENT_BUS.post(event);

    }

    @Inject(
            method = "submit(Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V",
            remap = CitadelConstants.REMAPREFS,
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/model/EntityModel;setupAnim(Ljava/lang/Object;)V",
                    shift = At.Shift.BEFORE
            )
    )
    protected void citadel_render_setupAnim_before(LivingEntityRenderState state, PoseStack poseStack, SubmitNodeCollector bufferSource, CameraRenderState camera, CallbackInfo ci) {
        LivingEntity livingEntity = state.getRenderData(EventLivingRenderer.ENTITY);
        if (livingEntity == null) return;
        EventLivingRenderer.PreSetupAnimations event = new EventLivingRenderer.PreSetupAnimations(livingEntity, model, poseStack, state.bodyRot, state.partialTick, bufferSource, state.lightCoords);
        NeoForge.EVENT_BUS.post(event);
    }

    @Inject(
            method = "submit(Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V",
            remap = true,

            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/model/EntityModel;setupAnim(Ljava/lang/Object;)V",
                    shift = At.Shift.AFTER
            )
    )
    protected void citadel_render_setupAnim_after(LivingEntityRenderState state, PoseStack poseStack, SubmitNodeCollector bufferSource, CameraRenderState camera, CallbackInfo ci) {
        LivingEntity livingEntity = state.getRenderData(EventLivingRenderer.ENTITY);
        if (livingEntity == null) return;
        EventLivingRenderer.PostSetupAnimations event = new EventLivingRenderer.PostSetupAnimations(livingEntity, model, poseStack, state.bodyRot, state.partialTick, bufferSource, state.lightCoords);
        NeoForge.EVENT_BUS.post(event);
    }

    @Inject(
            method = {"submit(Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V"},
            remap = CitadelConstants.REMAPREFS,
            at = @At(value = "TAIL")
    )
    protected void citadel_render_renderToBuffer(LivingEntityRenderState state, PoseStack poseStack, SubmitNodeCollector bufferSource, CameraRenderState camera, CallbackInfo ci) {
        LivingEntity livingEntity = state.getRenderData(EventLivingRenderer.ENTITY);
        if (livingEntity == null) return;
        EventLivingRenderer.PostRenderModel event = new EventLivingRenderer.PostRenderModel(livingEntity, model, poseStack, state.bodyRot, state.partialTick, bufferSource, state.lightCoords);
        NeoForge.EVENT_BUS.post(event);
    }
}
