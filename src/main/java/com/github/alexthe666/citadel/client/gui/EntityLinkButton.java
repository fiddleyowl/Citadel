package com.github.alexthe666.citadel.client.gui;

import com.github.alexthe666.citadel.Citadel;
import com.github.alexthe666.citadel.client.gui.data.EntityLinkData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.client.gui.components.Button;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.BaseSpawner;
import org.joml.Quaternionf;
import org.joml.Vector2f;
import org.joml.Vector3f;

import java.util.HashMap;
import java.util.Map;


public class EntityLinkButton extends Button {

    private static final Map<EntityType<?>, Entity> renderedEntities = new HashMap<>();
    private static final Quaternionf ENTITY_ROTATION = (new Quaternionf()).rotationXYZ((float) Math.toRadians(30), (float) Math.toRadians(130), (float) Math.PI);
    private final EntityLinkData data;
    private final GuiBasicBook bookGUI;

    public EntityLinkButton(GuiBasicBook bookGUI, EntityLinkData linkData, int k, int l, Button.OnPress o) {
        super(k + linkData.x() - 12, l + linkData.y(), (int) (24 * linkData.scale()), (int) (24 * linkData.scale()), CommonComponents.EMPTY, o, DEFAULT_NARRATION);
        this.data = linkData;
        this.bookGUI = bookGUI;
    }

    protected void extractContents(GuiGraphicsExtractor guiGraphics) {
        int lvt_5_1_ = 0;
        int lvt_6_1_ = 30;
        float f = (float) data.scale();
        guiGraphics.pose().pushMatrix();
        guiGraphics.pose().translate(this.getX(), this.getY());
        guiGraphics.pose().scale(f, f);
        this.drawBtn(false, guiGraphics, 0, 0, lvt_5_1_, lvt_6_1_, 24, 24);
        Entity model = renderedEntities.get(data.entity());
        if (model == null) {
            Entity newEntity = data.entity().create(Minecraft.getInstance().level, EntitySpawnReason.LOAD);
            if (newEntity != null) {
                BaseSpawner.SET_DISPLAY_ENTITY_ID.process(newEntity);
                renderedEntities.put(data.entity(), newEntity);
            }
            model = renderedEntities.get(data.entity());
        }

        guiGraphics.enableScissor(4, 4, 20, 20);
        if (model != null) {
            model.tickCount = Minecraft.getInstance().player.tickCount;
            float renderScale = (float) (data.entityScale() * f * 10);
            renderEntityInInventory(guiGraphics, 11 + (int) (data.offsetX() * data.entityScale()), 22 + (int) (data.offsetY() * data.entityScale()), renderScale, ENTITY_ROTATION, model);
        }
        guiGraphics.disableScissor();
        if (this.isHovered) {
            bookGUI.setEntityTooltip(this.data.hoverText());
            lvt_5_1_ = 48;
        } else {
            lvt_5_1_ = 24;
        }
        this.drawBtn(!this.isHovered, guiGraphics, 0, 0, lvt_5_1_, lvt_6_1_, 24, 24);
        guiGraphics.pose().popMatrix();
    }

    public void drawBtn(boolean color, GuiGraphicsExtractor guiGraphics, int p_238474_2_, int p_238474_3_, int p_238474_4_, int p_238474_5_, int p_238474_6_, int p_238474_7_) {
        if (color) {
            int widgetColor = bookGUI.getWidgetColor();
            int r = (widgetColor & 0xFF0000) >> 16;
            int g = (widgetColor & 0xFF00) >> 8;
            int b = (widgetColor & 0xFF);
            BookBlit.blitWithColor(guiGraphics, bookGUI.getBookWidgetTexture(),  p_238474_2_, p_238474_3_, 0, (float) p_238474_4_, (float) p_238474_5_, p_238474_6_, p_238474_7_, 256, 256, r, g, b, 255);
        } else {
            guiGraphics.blit(GuiPipeline.TEXTURED, bookGUI.getBookWidgetTexture(), p_238474_2_, p_238474_3_, (float) p_238474_4_, (float) p_238474_5_, p_238474_6_, p_238474_7_, 256, 256);
        }
    }


    public void renderEntityInInventory(GuiGraphicsExtractor guiGraphics, int xPos, int yPos, float scale, Quaternionf rotation, Entity entity) {
        Vector2f center = guiGraphics.pose().transformPosition(xPos, yPos, new Vector2f());
        int x = Math.round(center.x);
        int y = Math.round(center.y);
        int radius = Math.max(1, Math.round(2 * scale * Math.max(entity.getBbWidth(), entity.getBbHeight())));
        guiGraphics.entity(Minecraft.getInstance().getEntityRenderDispatcher().extractEntity(entity, 1.0F), scale,
                new Vector3f(), rotation, null, x - radius, y - radius, x + radius, y + radius);
    }
}