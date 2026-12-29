package com.github.alexthe666.citadel.client.gui;

import com.github.alexthe666.citadel.ClientProxy;
import com.github.alexthe666.citadel.client.rewards.CitadelCapes;
import com.github.alexthe666.citadel.server.entity.CitadelEntityData;
import com.github.alexthe666.citadel.server.message.PropertiesMessage;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import org.joml.Vector3f;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsSubScreen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import org.joml.Quaternionf;

import javax.annotation.Nullable;

public class GuiCitadelCapesConfig extends OptionsSubScreen {

    @Nullable
    private String capeType;
    private Button button;


    public GuiCitadelCapesConfig(Screen parentScreenIn, Options gameSettingsIn) {
        super(parentScreenIn, gameSettingsIn, Component.translatable("citadel.gui.capes"));
        CompoundTag tag = CitadelEntityData.getOrCreateCitadelTag(Minecraft.getInstance().player);
        capeType = tag.contains("CitadelCapeType") && !tag.getStringOr("CitadelCapeType", "").isEmpty() ? tag.getStringOr("CitadelCapeType", "") : null;
    }


    public void extractRenderState(GuiGraphicsExtractor guiGraphics) {
        guiGraphics.centeredText(this.font, this.title, this.width / 2, 20, 0xFFFFFFFF);
        super.extractRenderState(guiGraphics);
        int i = this.width / 2;
        int j = this.height / 6;
        guiGraphics.pose().pushMatrix();
        renderBackwardsEntity(guiGraphics, i, j + 144, 60, 0, 0, Minecraft.getInstance().player);
        guiGraphics.pose().popMatrix();
    }

    public static void renderBackwardsEntity(GuiGraphicsExtractor guiGraphics, int x, int y, int size, float angleXComponent, float angleYComponent, LivingEntity entity) {
        LivingEntityRenderState state = (LivingEntityRenderState) Minecraft.getInstance().getEntityRenderDispatcher().extractEntity(entity, 1.0F);
        state.setRenderData(ClientProxy.HIDE_FOLLOWER, true);
        state.yRot = angleXComponent * 20.0F;
        state.xRot = -angleYComponent * 20.0F;
        state.bodyRot = 180.0F + angleXComponent * 20.0F;
        Quaternionf quaternion1 = Axis.XP.rotationDegrees(angleYComponent * 20.0F);
        Quaternionf quaternion = Axis.ZP.rotationDegrees(180.0F).mul(quaternion1).mul(Axis.YP.rotationDegrees(180.0F));
        guiGraphics.entity(state, size, new Vector3f(), quaternion, quaternion1.conjugate(), x - size, y - 2 * size, x + size, y + 2 * size);
    }


    protected void init() {
        super.init();
        int i = this.width / 2;
        int j = this.height / 6;
        Button doneButton = Button.builder(CommonComponents.GUI_DONE, (p_213079_1_) -> this.minecraft.gui.setScreen(this.lastScreen)).size(200, 20).pos(i - 100, j + 160).build();
        this.addRenderableWidget(doneButton);
        button = Button.builder(getTypeText(), (p_213079_1_) -> {
            CitadelCapes.Cape nextCape = CitadelCapes.getNextCape(capeType, Minecraft.getInstance().player.getUUID());
            this.capeType = nextCape == null ? null : nextCape.getIdentifier();
            CompoundTag tag = CitadelEntityData.getOrCreateCitadelTag(Minecraft.getInstance().player);
            if (capeType == null) {
                tag.putString("CitadelCapeType", "");
                tag.putBoolean("CitadelCapeDisabled", true);
            } else {
                tag.putString("CitadelCapeType", capeType);
                tag.putBoolean("CitadelCapeDisabled", false);
            }
            CitadelEntityData.setCitadelTag(Minecraft.getInstance().player, tag);
            ClientPacketDistributor.sendToServer(new PropertiesMessage("CitadelTagUpdate", tag, Minecraft.getInstance().player.getId()));
            button.setMessage(getTypeText());
        }).size(200, 20).pos(i - 100, j).build();
        this.addRenderableWidget(button);

    }

    @Override
    protected void addOptions() {

    }

    private Component getTypeText() {
        Component suffix;

        if (capeType == null) {
            suffix = Component.translatable("citadel.gui.no_cape");
        } else {

            CitadelCapes.Cape cape = CitadelCapes.getById(capeType);
            if (cape == null) {
                suffix = Component.translatable("citadel.gui.no_cape");
            } else {
                suffix = Component.translatable("cape." + cape.getIdentifier());
            }
        }
        return Component.translatable("citadel.gui.cape_type").append(" ").append(suffix);
    }
}
