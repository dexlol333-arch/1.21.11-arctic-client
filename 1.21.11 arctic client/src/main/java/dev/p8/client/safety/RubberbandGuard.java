package dev.p8.client.safety;

import dev.p8.client.P8Client;
import dev.p8.client.module.client.AntiRubberband;
import net.minecraft.client.MinecraftClient;

/**
 * Tracks server position corrections (PlayerPositionLookS2CPacket). The server sends one on join,
 * respawn, dimension change and /tp too, so a single correction is not proof of a flag: modules only
 * back off after several corrections inside a short window, or for a short pause after any one.
 *
 * 2b2t's exact movement/placement thresholds are not public; this guard reacts to what the server
 * actually does instead of assuming numbers.
 */
public final class RubberbandGuard {
    private long tick;
    private long lastCorrectionTick = Long.MIN_VALUE / 2;
    private int recentCorrections;
    private long windowStartTick;
    private long backoffUntilTick = Long.MIN_VALUE / 2;
    private int totalCorrections;

    public void tick() {
        tick++;
    }

    public void onServerCorrection() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null) return;
        AntiRubberband cfg = P8Client.modules().get(AntiRubberband.class);
        totalCorrections++;
        lastCorrectionTick = tick;
        if (tick - windowStartTick > cfg.windowTicks()) {
            windowStartTick = tick;
            recentCorrections = 0;
        }
        recentCorrections++;
        if (!cfg.isEnabled()) return;
        long pause = recentCorrections >= cfg.threshold() ? cfg.backoffTicks() : cfg.shortPauseTicks();
        backoffUntilTick = Math.max(backoffUntilTick, tick + pause);
        if (recentCorrections >= cfg.threshold() && cfg.notify()) {
            cfg.notifyBackoff(recentCorrections, pause);
        }
    }

    /** True while movement/placement modules should hold off. */
    public boolean isBackingOff() {
        return tick < backoffUntilTick;
    }

    public long ticksSinceCorrection() { return tick - lastCorrectionTick; }
    public int totalCorrections() { return totalCorrections; }
}
