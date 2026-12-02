package dev.p8.client.module.client;

import dev.p8.client.command.CommandManager;
import dev.p8.client.module.Category;
import dev.p8.client.module.Module;
import dev.p8.client.setting.BoolSetting;
import dev.p8.client.setting.NumberSetting;

/**
 * Settings for the rubberband guard. When the server corrects your position {@code threshold} times
 * within {@code window} ticks, Scaffold, BridgeAssist placement and FastPlace pause for
 * {@code backoff} ticks. Any single correction gives a short pause.
 * Enabled by default.
 */
public final class AntiRubberband extends Module {
    private final NumberSetting threshold = add(new NumberSetting("Threshold", 2, 1, 10, 1));
    private final NumberSetting window = add(new NumberSetting("Window", 40, 10, 200, 5));
    private final NumberSetting backoff = add(new NumberSetting("Backoff", 40, 5, 200, 5));
    private final NumberSetting shortPause = add(new NumberSetting("Short Pause", 6, 0, 40, 1));
    private final BoolSetting notify = add(new BoolSetting("Notify", true));

    private long lastNotify;

    public AntiRubberband() {
        super("AntiRubberband", Category.CLIENT);
        setEnabled(true);
    }

    public int threshold() { return threshold.getI(); }
    public int windowTicks() { return window.getI(); }
    public int backoffTicks() { return backoff.getI(); }
    public int shortPauseTicks() { return shortPause.getI(); }
    public boolean notify() { return notify.on(); }

    public void notifyBackoff(int corrections, long ticks) {
        long now = System.currentTimeMillis();
        if (now - lastNotify < 3000) return;
        lastNotify = now;
        CommandManager.err("Server corrected you " + corrections + "x; pausing placement for " + ticks + " ticks");
    }
}
