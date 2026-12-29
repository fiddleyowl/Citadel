package com.github.alexthe666.citadel.client.shader;

import com.github.alexthe666.citadel.Citadel;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.resource.GraphicsResourceAllocator;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.textures.FilterMode;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LevelTargetBundle;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.client.renderer.RenderPassLayouts;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.SubmitNodeStorage;
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher;
import net.minecraft.resources.Identifier;
import org.joml.Vector4f;

import java.util.HashMap;
import java.util.Map;

public class PostEffectRegistry {

    private static final Map<Identifier, PostEffect> postEffects = new HashMap<>();

    public static void clear(){
        for(PostEffect postEffect : postEffects.values()){
            postEffect.close();
        }
        postEffects.clear();
    }

    public static void registerEffect(Identifier resourceLocation) {
        Citadel.LOGGER.debug("PostEffectRegistry: registering effect {}", resourceLocation);
        postEffects.computeIfAbsent(resourceLocation, id -> new PostEffect());
    }

    public static RenderTarget getRenderTargetFor(Identifier resourceLocation) {
        PostEffect effect = postEffects.get(resourceLocation);
        return effect == null ? null : effect.renderTarget;
    }

    public static SubmitNodeCollector getSubmitNodeCollector(Identifier resourceLocation) {
        return postEffects.get(resourceLocation).submits;
    }

    public static void renderEffectForNextTick(Identifier resourceLocation) {
        PostEffect effect = postEffects.get(resourceLocation);
        if (effect != null) {
            effect.enabled = true;
        }
    }

    public static void processEffects(GameRenderer renderer, GraphicsResourceAllocator allocator) {
        for (Map.Entry<Identifier, PostEffect> entry : postEffects.entrySet()) {
            PostEffect effect = entry.getValue();
            if (effect.enabled) {
                effect.enabled = false;
                effect.process(entry.getKey(), renderer, allocator);
            }
        }
    }

    private static class PostEffect {
        private final SubmitNodeStorage submits = new SubmitNodeStorage();
        private RenderTarget renderTarget;
        private boolean enabled;

        private void process(Identifier id, GameRenderer renderer, GraphicsResourceAllocator allocator) {
            RenderTarget mainTarget = renderer.mainRenderTarget();
            if (renderTarget == null) {
                renderTarget = new TextureTarget(id.toString(), mainTarget.width, mainTarget.height, GpuFormat.RGBA8_UNORM, GpuFormat.D32_FLOAT);
            } else if (renderTarget.width != mainTarget.width || renderTarget.height != mainTarget.height) {
                renderTarget.resize(mainTarget.width, mainTarget.height);
            }
            RenderSystem.getDevice().createCommandEncoder().clearColorTexture(renderTarget.getColorTexture(), new Vector4f());
            renderTarget.copyDepthFrom(mainTarget);
            try (FeatureRenderDispatcher.PreparedFrame frame = renderer.featureRenderDispatcher().prepareFrame(submits);
                 RenderPass pass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(id::toString,
                         RenderPassLayouts.COLOR_DEPTH, renderTarget.getColorTextureView(), renderTarget.getDepthTextureView())) {
                RenderSystem.bindDefaultUniforms(pass);
                FeatureRenderDispatcher.renderAllFeatures(pass, frame);
            }

            PostChain postChain = Minecraft.getInstance().getShaderManager().getPostChain(id, LevelTargetBundle.MAIN_TARGETS);
            if (postChain != null) {
                postChain.process(renderTarget, allocator);
                try (RenderPass pass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(
                        () -> "Citadel effect blit", RenderPassLayouts.COLOR_ONLY, mainTarget.getColorTextureView())) {
                    pass.setPipeline(RenderSystem.getCompiledPipeline(CitadelInternalShaders.EFFECT_BLIT, pass.activeSubpass()));
                    RenderSystem.bindDefaultUniforms(pass);
                    pass.setUniform("InSampler", renderTarget.getColorTextureView(), RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST));
                    pass.draw(3, 1, 0, 0);
                }
            }
        }

        public void close() {
            if (renderTarget != null) {
                renderTarget.destroyBuffers();
            }
        }
    }
}
