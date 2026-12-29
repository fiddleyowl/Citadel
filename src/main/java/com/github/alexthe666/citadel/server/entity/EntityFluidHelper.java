package com.github.alexthe666.citadel.server.entity;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.Blocks;

public class EntityFluidHelper {

    public static boolean isInWaterOrBubble(Entity entity) {
        return entity.isInWater() || entity.getInBlockState().is(Blocks.BUBBLE_COLUMN);
    }

    public static boolean isInWaterRainOrBubble(Entity entity) {
        return entity.isInWaterOrRain() || entity.getInBlockState().is(Blocks.BUBBLE_COLUMN);
    }
}
