package com.github.alexthe666.citadel.client;

import com.github.alexthe666.citadel.Citadel;
import com.github.alexthe666.citadel.client.render.CitadelLecternRenderer;
import com.github.alexthe666.citadel.client.gui.GuiBasicBook;
import net.neoforged.neoforge.client.event.RegisterPictureInPictureRenderersEvent;
import com.github.alexthe666.citadel.server.block.CitadelLecternBlockEntity;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.registries.RegisterEvent;
import com.github.alexthe666.citadel.client.shader.CitadelInternalShaders;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;

@EventBusSubscriber(value = Dist.CLIENT)
public class ClientEvents {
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
    public static void registerShaders(final RegisterShadersEvent e) {
        try {
            e.registerShader(new ShaderInstance(e.getResourceProvider(), Identifier.parse("citadel:rendertype_rainbow_aura"), DefaultVertexFormat.POSITION_TEX_COLOR), CitadelInternalShaders::setRenderTypeRainbowAura);
        } catch (Exception exception) {
            exception.printStackTrace();
        }
    }
}
