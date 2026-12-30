package com.github.alexthe666.citadel.mixin.client;

import com.github.alexthe666.citadel.client.shader.PostEffectRegistry;
import com.mojang.blaze3d.resource.GraphicsResourceAllocator;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderer.class)
public class LevelRendererMixin {

    @Final
    @Shadow
    private GameRenderer gameRenderer;

    @Inject(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/feature/FeatureRenderDispatcher$PreparedFrame;close()V", shift = At.Shift.AFTER))
    private void citadel_renderLevel_end(GraphicsResourceAllocator allocator, boolean renderOutline, CameraRenderState camera, GpuBufferSlice fogBuffer, boolean consistentDepthRequired, CallbackInfo ci) {
        // Vanilla pops the camera rotation just before releasing the shared feature frame.
        RenderSystem.getModelViewStack().pushMatrix().mul(camera.viewRotationMatrix);
        try {
            PostEffectRegistry.processEffects(gameRenderer, allocator);
        } finally {
            RenderSystem.getModelViewStack().popMatrix();
        }
    }

    @Inject(method = "close", at = @At("TAIL"))
    private void citadel_close(CallbackInfo ci) {
        PostEffectRegistry.clear();
    }
}
