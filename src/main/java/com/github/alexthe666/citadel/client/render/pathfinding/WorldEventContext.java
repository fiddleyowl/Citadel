package com.github.alexthe666.citadel.client.render.pathfinding;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.event.ExtractLevelRenderStateEvent;

public class WorldEventContext {
    public static final WorldEventContext INSTANCE = new WorldEventContext();

    private WorldEventContext()
    {
        // singleton
    }

    public float partialTicks;
    public ClientLevel clientLevel;
    public LocalPlayer clientPlayer;
    public ItemStack mainHandItem;


    /**
     * In chunks
     */
    int clientRenderDist;

    public void renderWorldLastEvent(final ExtractLevelRenderStateEvent event)
    {
        partialTicks = event.getDeltaTracker().getGameTimeDeltaTicks();
        clientLevel = event.getLevel();
        clientPlayer = Minecraft.getInstance().player;
        if (clientPlayer == null) {
            return;
        }
        mainHandItem = clientPlayer.getMainHandItem();
        clientRenderDist = Minecraft.getInstance().options.renderDistance().get();
        PathfindingDebugRenderer.render(this);
    }
}
