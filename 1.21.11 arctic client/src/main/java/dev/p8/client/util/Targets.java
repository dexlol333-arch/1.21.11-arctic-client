package dev.p8.client.util;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;

public final class Targets {
    private Targets() { }

    /** Another living, visible, non-spectator player in the world. */
    public static boolean validPlayer(PlayerEntity p) {
        MinecraftClient mc = MinecraftClient.getInstance();
        return p != null && p != mc.player && p.isAlive() && !p.isRemoved() && !p.isSpectator()
                && Float.isFinite(p.getHealth()) && p.getHealth() > 0f;
    }

    /** Nearest valid player within range and within fov (full cone, degrees) of the current view. */
    public static PlayerEntity closestInView(double range, double fovDegrees) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.world == null) return null;
        PlayerEntity best = null;
        double bestScore = Double.MAX_VALUE;
        double rangeSq = range * range;
        for (AbstractClientPlayerEntity p : mc.world.getPlayers()) {
            if (!validPlayer(p)) continue;
            if (mc.player.squaredDistanceTo(p) > rangeSq) continue;
            float[] rot = Rotations.toward(mc.player.getEyePos(), p.getBoundingBox().getCenter());
            float angle = Rotations.angleTo(mc.player.getYaw(), mc.player.getPitch(), rot);
            if (angle > fovDegrees / 2.0) continue;
            if (angle < bestScore) {
                bestScore = angle;
                best = p;
            }
        }
        return best;
    }
}
