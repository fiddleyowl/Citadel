package com.github.alexthe666.citadel.client.rewards;

import com.github.alexthe666.citadel.CitadelConstants;
import com.github.alexthe666.citadel.ClientProxy;
import com.github.alexthe666.citadel.client.shader.CitadelShaderRenderTypes;
import com.github.alexthe666.citadel.client.shader.PostEffectRegistry;
import com.github.alexthe666.citadel.client.texture.CitadelTextureManager;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;

public class SpaceStationPatreonRenderer extends CitadelPatreonRenderer {


    private static final Identifier CITADEL_TEXTURE = Identifier.fromNamespaceAndPath("citadel", "textures/patreon/citadel_model.png");
    private static final Identifier CITADEL_LIGHTS_TEXTURE = Identifier.fromNamespaceAndPath("citadel", "textures/patreon/citadel_model_glow.png");
    private final Identifier resourceLocation;
    private int[] colors;

    public SpaceStationPatreonRenderer(Identifier resourceLocation, int[] colors) {
        this.resourceLocation = resourceLocation;
        this.colors = colors;
    }


    @Override
    public void render(PoseStack matrixStackIn, SubmitNodeCollector buffer, int light, float partialTick, LivingEntity entity, float distanceIn, float rotateSpeed, float rotateHeight) {
        float tick = entity.tickCount + partialTick;
        float bob = (float) (Math.sin(tick * 0.1F) * 1 * 0.05F - 1 * 0.05F);
        float scale = 0.4F;
        float rotation = Mth.wrapDegrees((tick * rotateSpeed) % 360);
        matrixStackIn.pushPose();
        matrixStackIn.rotate(Axis.YP.rotationDegrees(rotation));
        matrixStackIn.translate(0, entity.getBbHeight() + bob + (rotateHeight - 1F), entity.getBbWidth() * distanceIn);
        matrixStackIn.pushPose();
        matrixStackIn.rotate(Axis.XP.rotationDegrees(75));
        matrixStackIn.scale(scale, scale, scale);
        matrixStackIn.rotate(Axis.XP.rotationDegrees(90));
        matrixStackIn.rotate(Axis.YP.rotationDegrees(rotation * 10));
        ClientProxy.CITADEL_MODEL.resetToDefaultPose();
        if(CitadelConstants.debugShaders()){
            PostEffectRegistry.renderEffectForNextTick(ClientProxy.RAINBOW_AURA_POST_SHADER);
            PostEffectRegistry.getSubmitNodeCollector(ClientProxy.RAINBOW_AURA_POST_SHADER).submitModel(ClientProxy.CITADEL_MODEL, new EntityRenderState(), matrixStackIn, CitadelShaderRenderTypes.getRainbowAura(CITADEL_TEXTURE), light, OverlayTexture.NO_OVERLAY, 0);
        }else{
            buffer.submitModel(ClientProxy.CITADEL_MODEL, new EntityRenderState(), matrixStackIn, RenderTypes.entityCutout(CitadelTextureManager.getColorMappedTexture(resourceLocation, CITADEL_TEXTURE, colors)), light, OverlayTexture.NO_OVERLAY, 0);
            buffer.submitModel(ClientProxy.CITADEL_MODEL, new EntityRenderState(), matrixStackIn, RenderTypes.eyes(CITADEL_LIGHTS_TEXTURE), light, OverlayTexture.NO_OVERLAY, 0);
        }
        matrixStackIn.popPose();
        matrixStackIn.popPose();
    }
}
