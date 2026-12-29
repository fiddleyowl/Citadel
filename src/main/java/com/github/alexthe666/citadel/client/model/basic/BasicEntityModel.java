package com.github.alexthe666.citadel.client.model.basic;

import com.github.alexthe666.citadel.client.event.EventLivingRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;

import java.util.List;
import java.util.Map;
import java.util.function.Function;

public abstract class BasicEntityModel<T extends Entity> extends EntityModel<EntityRenderState> {
    public float attackTime;
    public boolean riding;
    public boolean young;
    public int textureWidth = 64;
    public int textureHeight = 32;

    protected BasicEntityModel() {
        this(RenderTypes::entityCutout);
    }

    protected BasicEntityModel(Function<Identifier, RenderType> p_102613_) {
        super(new ModelPart(List.of(), Map.of()), p_102613_);
    }


    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLightIn, int packedOverlayIn, int color) {
        this.parts().forEach((part) -> part.render(poseStack, vertexConsumer, packedLightIn, packedOverlayIn, color));
    }

    public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLightIn, int packedOverlayIn) {
        this.renderToBuffer(poseStack, vertexConsumer, packedLightIn, packedOverlayIn, -1);
    }

    public abstract Iterable<BasicModelPart> parts();

    public void copyPropertiesTo(BasicEntityModel<?> otherModel) {
        otherModel.attackTime = this.attackTime;
        otherModel.riding = this.riding;
        otherModel.young = this.young;
    }

    @Override
    @SuppressWarnings("unchecked")
    public void setupAnim(EntityRenderState state) {
        LivingEntity entity = state.getRenderData(EventLivingRenderer.ENTITY);
        if (entity != null && state instanceof LivingEntityRenderState living) {
            young = living.isBaby;
            riding = entity.isPassenger() && entity.getVehicle().shouldRiderSit();
            attackTime = entity.getSwingAnimation(state.partialTick);
            prepareMobModel((T) entity, living.walkAnimationPos, living.walkAnimationSpeed, state.partialTick);
            setupAnim((T) entity, living.walkAnimationPos, living.walkAnimationSpeed, state.ageInTicks, living.yRot, living.xRot);
        }
    }

    public abstract void setupAnim(T p_102618_, float p_102619_, float p_102620_, float p_102621_, float p_102622_, float p_102623_);

    public void prepareMobModel(T p_102614_, float p_102615_, float p_102616_, float p_102617_) {
    }
}