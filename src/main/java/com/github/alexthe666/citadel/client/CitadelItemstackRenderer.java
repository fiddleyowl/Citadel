package com.github.alexthe666.citadel.client;

import com.github.alexthe666.citadel.Citadel;
import com.github.alexthe666.citadel.item.component.CustomRenderDisplay;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.util.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Hud;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.data.AtlasIds;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Vector3f;
import org.joml.Vector3fc;

import java.util.List;
import java.util.function.Consumer;
import java.util.Random;

public class CitadelItemstackRenderer implements SpecialModelRenderer<CitadelItemstackRenderer.RenderState> {

    public record RenderState(ItemStack stack, ItemStackRenderState displayedItem) {
    }

    private final ItemDisplayContext displayContext;

    private static final Identifier DEFAULT_ICON_TEXTURE = Identifier.parse("citadel:textures/gui/book/icon_default.png");

    private static List<Holder.Reference<MobEffect>> mobEffectList = null;

    public CitadelItemstackRenderer(ItemDisplayContext displayContext) {
        this.displayContext = displayContext;
    }

    @Override
    public void getExtents(Consumer<Vector3fc> output) {
        output.accept(new Vector3f(0, 0, 0));
        output.accept(new Vector3f(1, 1, 1));
    }

    @Override
    public RenderState extractArgument(ItemStack stack) {
        ItemStackRenderState displayedItem = new ItemStackRenderState();
        if (stack.getItem() == Citadel.FANCY_ITEM.get()) {
            Minecraft minecraft = Minecraft.getInstance();
            int id = minecraft.player == null ? 0 : minecraft.player.getId();
            CustomRenderDisplay display = stack.getOrDefault(Citadel.CUSTOM_RENDER_DISPLAY, CustomRenderDisplay.defaultDisplay());
            minecraft.getItemModelResolver().updateForTopItem(displayedItem, display.itemStack(), displayContext, minecraft.level, null, id);
        }
        return new RenderState(stack.copy(), displayedItem);
    }

    @Override
    public void submit(RenderState state, PoseStack poseStack, SubmitNodeCollector buffer, int packedLight, int packedOverlay, boolean hasFoil, int outlineColor) {
        ItemStack stack = state.stack();
        float partialTicks = Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaTicks();
        float ticksExisted = Util.getMillis() / 50F + partialTicks;
        if (stack.getItem() == Citadel.FANCY_ITEM.get()) {
            Random random = new Random();
            boolean animateAnyways = false;

            CustomRenderDisplay display = stack.getOrDefault(Citadel.CUSTOM_RENDER_DISPLAY, CustomRenderDisplay.defaultDisplay());

            if (!stack.has(Citadel.CUSTOM_RENDER_DISPLAY)) {
                animateAnyways = true;
            }

            poseStack.pushPose();
            poseStack.translate(0.5F, 0.5f, 0.5f);
            if(display.shake()) {
                poseStack.translate((random.nextFloat() - 0.5F) * 0.1F, (random.nextFloat() - 0.5F) * 0.1F, (random.nextFloat() - 0.5F) * 0.1F);
            }
            if(animateAnyways || display.bob()){
                poseStack.translate(0, 0.05F + 0.1F * Mth.sin(0.3F * ticksExisted), 0);
            }
            if(display.spin()){
                poseStack.rotate(Axis.YP.rotationDegrees(6 * ticksExisted));
            }
            if(animateAnyways || display.zoom()) {
                float scale = (float) (1F + 0.15F * (Math.sin(ticksExisted * 0.3F) + 1F));
                poseStack.scale(scale, scale, scale);
            }
            if(display.scale() != 1.0F){
                float scale = display.scale();
                poseStack.scale(scale, scale, scale);
            }
            state.displayedItem().submit(poseStack, buffer, packedLight, packedOverlay, outlineColor);
            poseStack.popPose();
        }
        if (stack.getItem() == Citadel.EFFECT_ITEM.get()) {
            Holder<MobEffect> effect;

            if (stack.has(Citadel.DISPLAY_EFFECT)) {
                effect = BuiltInRegistries.MOB_EFFECT.getOrThrow(stack.get(Citadel.DISPLAY_EFFECT));
            } else {
                if (mobEffectList == null) {
                    mobEffectList = BuiltInRegistries.MOB_EFFECT.listElements().toList();
                }
                int size = mobEffectList.size();
                int time = (int) (Util.getMillis() / 500);
                effect = mobEffectList.get(time % size);
                if (effect == null) {
                    effect = MobEffects.SPEED;
                }
            }

            TextureAtlasSprite sprite = Minecraft.getInstance().getAtlasManager().getAtlasOrThrow(AtlasIds.GUI).getSprite(Hud.getMobEffectSprite(effect));
            renderIcon(poseStack, buffer, packedLight, sprite.atlasLocation(), sprite.getU0(), sprite.getV0(), sprite.getU1(), sprite.getV1());
        }
        if (stack.getItem() == Citadel.ICON_ITEM.get()) {
            Identifier texture = stack.getOrDefault(Citadel.ICON_LOCATION, DEFAULT_ICON_TEXTURE);
            renderIcon(poseStack, buffer, packedLight, texture, 0, 0, 1, 1);
        }
    }

    private void renderIcon(PoseStack poseStack, SubmitNodeCollector buffer, int packedLight, Identifier texture, float u0, float v0, float u1, float v1) {
        poseStack.pushPose();
        poseStack.translate(0, 0, 0.5F);
        buffer.submitCustomGeometry(poseStack, RenderTypes.text(texture), (pose, vertices) -> {
            vertices.addVertex(pose, 1, 1, 0).setUv(u1, v0).setColor(-1).setLight(packedLight);
            vertices.addVertex(pose, 0, 1, 0).setUv(u0, v0).setColor(-1).setLight(packedLight);
            vertices.addVertex(pose, 0, 0, 0).setUv(u0, v1).setColor(-1).setLight(packedLight);
            vertices.addVertex(pose, 1, 0, 0).setUv(u1, v1).setColor(-1).setLight(packedLight);
        });
        poseStack.popPose();
    }
}
