package com.github.alexthe666.citadel.client.render;

import com.github.alexthe666.citadel.client.event.EventLivingRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ArmedModel;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.ArmedEntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public abstract class CitadelMobRenderer<T extends Mob, M extends EntityModel<? super CitadelMobRenderer.State<T>>>
        extends MobRenderer<T, CitadelMobRenderer.State<T>, M> {

    protected CitadelMobRenderer(EntityRendererProvider.Context context, M model, float shadow) {
        super(context, model, shadow);
    }

    @Override
    public State<T> createRenderState() {
        return new State<>();
    }

    @Override
    public void extractRenderState(T entity, State<T> state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        if (model instanceof ArmedModel<?>) {
            ArmedEntityRenderState.extractArmedEntityRenderState(entity, state, itemModelResolver, partialTicks);
        }
    }

    @Override
    public Identifier getTextureLocation(State<T> state) {
        return getTextureLocation(state.entity());
    }

    public abstract Identifier getTextureLocation(T entity);

    @Override
    protected void scale(State<T> state, PoseStack poseStack) {
        scale(state.entity(), poseStack, state.partialTick);
    }

    protected void scale(T entity, PoseStack poseStack, float partialTicks) {
    }

    public static void submitItem(LivingEntity entity, ItemStack stack, ItemDisplayContext context, PoseStack poseStack, SubmitNodeCollector collector, int light) {
        if (!stack.isEmpty()) {
            ItemStackRenderState item = new ItemStackRenderState();
            Minecraft.getInstance().getItemModelResolver().updateForLiving(item, stack, context, entity);
            item.submit(poseStack, collector, light, OverlayTexture.NO_OVERLAY, 0);
        }
    }

    public static class State<T extends LivingEntity> extends ArmedEntityRenderState {
        // The living render state modifier sets this key for both vanilla and Citadel models.
        @SuppressWarnings("unchecked")
        public T entity() {
            return (T) getRenderData(EventLivingRenderer.ENTITY);
        }
    }
}
