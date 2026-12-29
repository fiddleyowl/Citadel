package com.github.alexthe666.citadel.mixin.client;

import com.github.alexthe666.citadel.CitadelConstants;
import com.github.alexthe666.citadel.client.event.EventRenderSplashText;
import net.neoforged.neoforge.common.NeoForge;
import net.minecraft.util.TriState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import net.minecraft.client.gui.components.SplashRenderer;

@Mixin(SplashRenderer.class)
public class SplashRendererMixin {

    @Mutable
    @Shadow
    @Final
    private Component splash;

    @Inject(method = "extractRenderState", remap = CitadelConstants.REMAPREFS, at = @At("HEAD"), cancellable = true)
    protected void citadel_preRenderSplashText(GuiGraphicsExtractor guiGraphics, int width, Font font, float alpha, CallbackInfo ci) {
        guiGraphics.pose().pushMatrix();
        guiGraphics.pose().translate(width / 2.0F + 123.0F, 69.0F);
        EventRenderSplashText.Pre event = new EventRenderSplashText.Pre(splash.getString(), guiGraphics, Minecraft.getInstance().getDeltaTracker().getRealtimeDeltaTicks(), 16776960);
        NeoForge.EVENT_BUS.post(event);

        if (event.getResult() == TriState.TRUE) {
            splash = Component.literal(event.getSplashText()).withColor(event.getSplashTextColor());
            float phase = 1.8F - Mth.abs(Mth.sin((float)(Util.getMillis() % 1000L) / 1000.0F * (float) (Math.PI * 2)) * 0.1F);
            float scale = phase * 100.0F / (font.width(splash) + 32);
            guiGraphics.pose().rotate((float) (-Math.PI / 9));
            guiGraphics.pose().scale(scale, scale);
            guiGraphics.centeredText(font, splash, 0, -8, (event.getSplashTextColor() & 0xFFFFFF) | Math.round(alpha * 255) << 24);
            citadel_postRenderSplashText(guiGraphics, width, font, alpha, ci);
            ci.cancel();
        }
        guiGraphics.pose().popMatrix();
    }

    @Inject(method = "extractRenderState", remap = CitadelConstants.REMAPREFS, at = @At("TAIL"))
    protected void citadel_postRenderSplashText(GuiGraphicsExtractor guiGraphics, int width, Font font, float alpha, CallbackInfo ci) {
        EventRenderSplashText.Post event = new EventRenderSplashText.Post(splash.getString(), guiGraphics, Minecraft.getInstance().getDeltaTracker().getRealtimeDeltaTicks());
        NeoForge.EVENT_BUS.post(event);
    }
}
