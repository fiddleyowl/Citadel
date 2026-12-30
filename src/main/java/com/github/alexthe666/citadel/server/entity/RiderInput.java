package com.github.alexthe666.citadel.server.entity;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.entity.player.Player;

public final class RiderInput {

    private RiderInput() {
    }

    // The old riding packet sent each axis after LivingEntity applied its input damping.
    private static float axis(boolean positive, boolean negative) {
        return positive == negative ? 0.0F : positive ? 0.98F : -0.98F;
    }

    public static float forward(Player player) {
        if (player instanceof ServerPlayer serverPlayer) {
            Input input = serverPlayer.getLastClientInput();
            return axis(input.forward(), input.backward());
        }
        return player.zza;
    }

    public static float sideways(Player player) {
        if (player instanceof ServerPlayer serverPlayer) {
            Input input = serverPlayer.getLastClientInput();
            return axis(input.left(), input.right());
        }
        return player.xxa;
    }

    public static boolean isMoving(Player player) {
        return forward(player) != 0 || sideways(player) != 0;
    }
}
