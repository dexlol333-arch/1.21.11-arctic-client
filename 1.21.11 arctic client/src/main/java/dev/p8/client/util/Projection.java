package dev.p8.client.util;

import dev.p8.client.mixin.GameRendererAccessor;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector4f;

/**
 * World-to-screen using the camera's rotation and the game's own FOV and projection.
 * Coordinate system: world space -> camera-relative -> view (camera rotation conjugate) -> clip.
 * Not included: view bobbing and hurt tilt, which vanilla applies on top of the projection; with
 * view bobbing on, projected points drift by a few pixels while walking.
 */
public final class Projection {
    private final Matrix4f viewProj = new Matrix4f();
    private Vec3d camPos = Vec3d.ZERO;
    private int width;
    private int height;
    private boolean valid;

    /** Call once per frame before projecting. Returns false if the camera is not ready. */
    public boolean update(float tickProgress) {
        MinecraftClient mc = MinecraftClient.getInstance();
        Camera camera = mc.gameRenderer.getCamera();
        if (camera == null || !camera.isReady()) { valid = false; return false; }
        float fov = ((GameRendererAccessor) mc.gameRenderer).p8$getFov(camera, tickProgress, true);
        if (!Float.isFinite(fov) || fov <= 1f || fov >= 179f) { valid = false; return false; }
        Matrix4f proj = mc.gameRenderer.getBasicProjectionMatrix(fov);
        Quaternionf inv = camera.getRotation().conjugate(new Quaternionf());
        viewProj.set(proj).rotate(inv);
        camPos = camera.getCameraPos();
        width = mc.getWindow().getScaledWidth();
        height = mc.getWindow().getScaledHeight();
        valid = width > 0 && height > 0;
        return valid;
    }

    /** Scaled-GUI coordinates {x, y}, or null when the point is behind the camera. */
    public double[] project(Vec3d world) {
        if (!valid) return null;
        Vector4f v = new Vector4f(
                (float) (world.x - camPos.x),
                (float) (world.y - camPos.y),
                (float) (world.z - camPos.z),
                1f);
        viewProj.transform(v);
        if (v.w <= 0.05f) return null;
        double nx = v.x / v.w;
        double ny = v.y / v.w;
        double sx = (nx * 0.5 + 0.5) * width;
        double sy = (1.0 - (ny * 0.5 + 0.5)) * height;
        if (!Double.isFinite(sx) || !Double.isFinite(sy)) return null;
        return new double[]{sx, sy};
    }
}
