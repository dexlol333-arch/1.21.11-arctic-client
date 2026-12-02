package dev.p8.client.module.combat;

import dev.p8.client.module.Category;
import dev.p8.client.module.Module;
import dev.p8.client.setting.BoolSetting;
import dev.p8.client.setting.NumberSetting;
import dev.p8.client.util.Rng;
import dev.p8.client.util.Rotations;
import dev.p8.client.util.Targets;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/**
 * Per-frame smoothing toward the nearest player in the FOV cone. Speed is degrees per second at
 * full error; the step shrinks as the crosshair approaches the target (exponential ease).
 * No visibility check: it will pull toward players behind walls inside the cone.
 */
public final class AimAssist extends Module {
    private final NumberSetting range = add(new NumberSetting("Range", 4.5, 3.0, 8.0, 0.1));
    private final NumberSetting fov = add(new NumberSetting("FOV", 70, 10, 180, 5));
    private final NumberSetting speed = add(new NumberSetting("Speed", 120, 10, 600, 10));
    private final BoolSetting vertical = add(new BoolSetting("Vertical", false));
    private final BoolSetting onlyClicking = add(new BoolSetting("Only Clicking", true));
    private final BoolSetting mouseSnap = add(new BoolSetting("Mouse Steps", true));

    private long lastFrame;
    private float yawCarry;
    private float pitchCarry;

    public AimAssist() {
        super("AimAssist", Category.COMBAT);
    }

    @Override
    protected void onEnable() {
        lastFrame = 0;
        yawCarry = pitchCarry = 0;
    }

    @Override
    public void onRender2D(DrawContext context, RenderTickCounter tickCounter) {
        long now = System.nanoTime();
        double dt = lastFrame == 0 ? 0 : Math.min(0.1, (now - lastFrame) / 1e9);
        lastFrame = now;
        if (dt <= 0 || !inGame() || mc.currentScreen != null || !mc.isWindowFocused()) return;
        if (onlyClicking.on() && !mc.options.attackKey.isPressed()) return;

        PlayerEntity target = Targets.closestInView(range.getD(), fov.getD());
        if (target == null) return;

        float tick = tickCounter.getTickProgress(true);
        Vec3d aim = target.getLerpedPos(tick).add(0, target.getHeight() * 0.6, 0);
        float[] want = Rotations.toward(mc.player.getEyePos(), aim);
        float yawErr = Rotations.yawDelta(mc.player.getYaw(), want[0]);
        float pitchErr = want[1] - mc.player.getPitch();

        double maxStep = speed.getD() * dt * Rng.between(0.85, 1.15);
        float yawStep = (float) MathHelper.clamp(yawErr * Math.min(1.0, dt * 8.0), -maxStep, maxStep) + yawCarry;
        float pitchStep = vertical.on()
                ? (float) MathHelper.clamp(pitchErr * Math.min(1.0, dt * 6.0), -maxStep * 0.5, maxStep * 0.5) + pitchCarry
                : 0f;

        if (mouseSnap.on()) {
            float y = Rotations.snapToMouse(yawStep);
            float p = Rotations.snapToMouse(pitchStep);
            yawCarry = yawStep - y;     // keep the remainder so slow speeds still move
            pitchCarry = pitchStep - p;
            yawStep = y;
            pitchStep = p;
        } else {
            yawCarry = pitchCarry = 0;
        }
        if (yawStep != 0) mc.player.setYaw(mc.player.getYaw() + yawStep);
        if (pitchStep != 0) mc.player.setPitch(MathHelper.clamp(mc.player.getPitch() + pitchStep, -90f, 90f));
    }

    @Override
    public String getSuffix() { return String.valueOf(fov.getI()); }
}
