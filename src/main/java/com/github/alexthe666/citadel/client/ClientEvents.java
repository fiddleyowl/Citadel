package com.github.alexthe666.citadel.client;

import com.github.alexthe666.citadel.Citadel;
import com.github.alexthe666.citadel.client.event.EventLivingRenderer;
import com.github.alexthe666.citadel.client.render.CitadelLecternRenderer;
import com.github.alexthe666.citadel.client.render.CitadelParticle;
import com.github.alexthe666.citadel.client.gui.GuiBasicBook;
import com.google.common.reflect.TypeToken;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.client.event.RegisterParticleGroupsEvent;
import net.neoforged.neoforge.client.event.RegisterPictureInPictureRenderersEvent;
import com.github.alexthe666.citadel.server.block.CitadelLecternBlockEntity;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.client.renderstate.RegisterRenderStateModifiersEvent;
import net.neoforged.neoforge.registries.RegisterEvent;
import com.github.alexthe666.citadel.client.shader.CitadelInternalShaders;
import net.minecraft.client.renderer.RenderPassLayouts;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent;

@EventBusSubscriber(value = Dist.CLIENT)
public class ClientEvents {
    @SubscribeEvent
    public static void registerRenderStates(RegisterRenderStateModifiersEvent event) {
        event.registerEntityModifier(new TypeToken<LivingEntityRenderer<LivingEntity, LivingEntityRenderState, ?>>() {},
                (entity, state) -> state.setRenderData(EventLivingRenderer.ENTITY, entity));
    }

    @SubscribeEvent
    public static void registerParticleGroups(RegisterParticleGroupsEvent event) {
        event.register(CitadelParticle.GROUP, CitadelParticle.Group::new);
    }

    @SubscribeEvent
    public static void registerBookModels(RegisterPictureInPictureRenderersEvent event) {
        event.register(GuiBasicBook.TabulaState.class, GuiBasicBook.TabulaRenderer::new);
    }

    @SubscribeEvent
    public static void registerRenderers(RegisterEvent event) {
        event.register(ClientRegistries.ITEM_MODEL_TYPE, Identifier.parse("citadel:custom_render"), () -> CitadelItemRenderProperties.CODEC);
        if (event.getRegistryKey().equals(ClientRegistries.BLOCK_ENTITY_RENDERER)) {
            event.register(ClientRegistries.BLOCK_ENTITY_RENDERER, BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(Citadel.LECTERN_BE.get()),
                    () -> (BlockEntityRendererProvider<CitadelLecternBlockEntity, CitadelLecternRenderer.State>) CitadelLecternRenderer::new);
        }
    }

    @SubscribeEvent
    public static void registerShaders(final RegisterRenderPipelinesEvent e) {
        e.registerStaticPipeline(CitadelInternalShaders.getRenderTypeRainbowAura(), RenderPassLayouts.COLOR_DEPTH);
        e.registerStaticPipeline(CitadelInternalShaders.EFFECT_BLIT, RenderPassLayouts.COLOR_ONLY);
    }
}
