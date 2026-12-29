package com.github.alexthe666.citadel.client.render.pathfinding;

import com.github.alexthe666.citadel.Citadel;
import com.github.alexthe666.citadel.server.entity.pathfinding.raycoms.MNode;
import net.minecraft.client.Minecraft;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.gizmos.TextGizmo;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

import java.util.ConcurrentModificationException;
import java.util.HashSet;
import java.util.Set;

public class PathfindingDebugRenderer {
    /**
     * Set of visited nodes.
     */
    public static Set<MNode> lastDebugNodesVisited = new HashSet<>();

    /**
     * Set of not visited nodes.
     */
    public static Set<MNode> lastDebugNodesNotVisited = new HashSet<>();

    /**
     * Set of nodes that belong to the chosen path.
     */
    public static Set<MNode> lastDebugNodesPath = new HashSet<>();

    /**
     * Render debugging information for the pathfinding system.
     *
     * @param ctx rendering context
     */
    public static void render(final WorldEventContext ctx) {
        try {
            for (final MNode n : lastDebugNodesVisited) {
                debugDrawNode(n, 0xffff0000, ctx);
            }

            for (final MNode n : lastDebugNodesNotVisited) {
                debugDrawNode(n, 0xff0000ff, ctx);
            }

            for (final MNode n : lastDebugNodesPath) {
                if (n.isReachedByWorker()) {
                    debugDrawNode(n, 0xffff6600, ctx);
                } else {
                    debugDrawNode(n, 0xff00ff00, ctx);
                }
            }
        } catch (final ConcurrentModificationException exc) {
            Citadel.LOGGER.catching(exc);
        }
    }

    private static void debugDrawNode(final MNode n, final int argbColor, final WorldEventContext ctx) {
        final Vec3 center = Vec3.atCenterOf(n.pos);
        final Entity entity = Minecraft.getInstance().getCameraEntity();
        if (entity != null && n.pos.closerThan(entity.blockPosition(), 5d)) {
            renderDebugText(n, ctx);
        }
        WorldRenderMacros.renderBox(AABB.ofSize(center, 0.25D, 0.25D, 0.25D), argbColor);
        if (n.parent != null) {
            Gizmos.line(center, Vec3.atCenterOf(n.parent.pos), 0xffbfbfbf);
        }
    }

    private static void renderDebugText(@NotNull final MNode n, final WorldEventContext ctx) {
        final String s1 = String.format("F: %.3f [%d]", n.getCost(), n.getCounterAdded());
        final String s2 = String.format("G: %.3f [%d]", n.getScore(), n.getCounterVisited());
        final Vec3 center = Vec3.atCenterOf(n.pos);
        Gizmos.billboardText(s1, center.add(0, 0.46D, 0), TextGizmo.Style.whiteAndCentered());
        Gizmos.billboardText(s2, center.add(0, 0.34D, 0), TextGizmo.Style.whiteAndCentered());
    }
}