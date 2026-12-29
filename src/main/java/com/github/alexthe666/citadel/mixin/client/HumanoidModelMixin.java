package com.github.alexthe666.citadel.mixin.client;

import com.github.alexthe666.citadel.CitadelConstants;
import com.github.alexthe666.citadel.client.event.EventPosePlayerHand;
import net.minecraft.client.model.HumanoidModel;
import com.github.alexthe666.citadel.client.event.EventLivingRenderer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.common.NeoForge;
import net.minecraft.util.TriState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HumanoidModel.class)
public abstract class HumanoidModelMixin {

    @Inject(at = @At("HEAD"), remap = CitadelConstants.REMAPREFS, method = "poseRightArm", cancellable = true)
    private void citadel_poseRightArm(HumanoidRenderState state, CallbackInfo ci) {
        LivingEntity entity = state.getRenderData(EventLivingRenderer.ENTITY);
        if (entity == null) return;
        EventPosePlayerHand event = new EventPosePlayerHand(entity, (HumanoidModel) (Object) this, false);
        NeoForge.EVENT_BUS.post(event);
        if (event.getResult() == TriState.TRUE) {
            ci.cancel();
        }
    }


    @Inject(at = @At("HEAD"), remap = CitadelConstants.REMAPREFS, method = "poseLeftArm", cancellable = true)
    private void citadel_poseLeftArm(HumanoidRenderState state, CallbackInfo ci) {
        LivingEntity entity = state.getRenderData(EventLivingRenderer.ENTITY);
        if (entity == null) return;
        EventPosePlayerHand event = new EventPosePlayerHand(entity, (HumanoidModel) (Object) this, true);
        NeoForge.EVENT_BUS.post(event);
        if (event.getResult() == TriState.TRUE) {
            ci.cancel();
        }
    }
}
