package dev.p8.client.util;

import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/** Minecraft convention: yaw 0 = +Z (south), yaw 90 = -X (west); pitch +90 = straight down. Degrees. */
public final class Rotations {
    private Rotations() { }

    /** {yaw, pitch} needed to look from eye at target. */
    public static float[] toward(Vec3d eye, Vec3d target) {
        double dx = target.x - eye.x;
        double dy = target.y - eye.y;
        double dz = target.z - eye.z;
        double horiz = Math.sqrt(dx * dx + dz * dz);
        float yaw = (float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0);
        float pitch = (float) -Math.toDegrees(Math.atan2(dy, horiz));
        return new float[]{MathHelper.wrapDegrees(yaw), MathHelper.clamp(pitch, -90f, 90f)};
    }

    /** Signed shortest yaw difference target - current, in (-180, 180]. */
    public static float yawDelta(float current, float target) {
        return MathHelper.wrapDegrees(target - current);
    }

    /** Angular distance between the current view and a target rotation. */
    public static float angleTo(float yaw, float pitch, float[] target) {
        float dy = yawDelta(yaw, target[0]);
        float dp = target[1] - pitch;
        return (float) Math.sqrt(dy * dy + dp * dp);
    }

    /**
     * Smallest rotation step a real mouse can produce at the current sensitivity
     * (vanilla Mouse#updateMouse: f = sens*0.6+0.2; step = f^3 * 8 * 0.15 degrees per pixel).
     */
    public static double mouseStep() {
        MinecraftClient mc = MinecraftClient.getInstance();
        double sens = mc.options.getMouseSensitivity().getValue();
        double f = sens * 0.6 + 0.2;
        return f * f * f * 8.0 * 0.15;
    }

    /** Rounds a rotation delta to whole mouse steps so applied changes match what mouse input could produce. */
    public static float snapToMouse(float delta) {
        double step = mouseStep();
        if (step <= 0) return delta;
        return (float) (Math.round(delta / step) * step);
    }
}
