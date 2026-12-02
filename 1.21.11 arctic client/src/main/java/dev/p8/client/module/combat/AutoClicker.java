package dev.p8.client.module.combat;

import dev.p8.client.mixin.MinecraftClientAccessor;
import dev.p8.client.module.Category;
import dev.p8.client.module.Module;
import dev.p8.client.setting.BoolSetting;
import dev.p8.client.setting.ModeSetting;
import dev.p8.client.setting.NumberSetting;
import dev.p8.client.util.Rng;
import net.minecraft.util.hit.HitResult;

/**
 * Clicks through vanilla MinecraftClient#doAttack, so swing, attack packet and miss handling are
 * exactly what a real left click does. Ticks run at 20 Hz, so at most one click is issued per tick.
 * Cooldown mode waits for the 1.9+ attack charge instead of spamming (spam does reduced damage).
 */
public final class AutoClicker extends Module {
    private final ModeSetting mode = add(new ModeSetting("Mode", "Cooldown", "Cooldown", "CPS"));
    private final NumberSetting charge = add(new NumberSetting("Charge", 0.95, 0.5, 1.0, 0.01).visibleWhen(() -> mode.is("Cooldown")));
    private final NumberSetting minCps = add(new NumberSetting("Min CPS", 8, 1, 20, 1).visibleWhen(() -> mode.is("CPS")));
    private final NumberSetting maxCps = add(new NumberSetting("Max CPS", 12, 1, 20, 1).visibleWhen(() -> mode.is("CPS")));
    private final BoolSetting onlyEntities = add(new BoolSetting("Only Entities", true));
    private final BoolSetting holdToClick = add(new BoolSetting("Hold Attack Key", true));

    private long nextClickNanos;

    public AutoClicker() {
        super("AutoClicker", Category.COMBAT);
    }

    @Override
    protected void onEnable() {
        nextClickNanos = 0;
    }

    @Override
    public void onTick() {
        if (!inGame() || mc.currentScreen != null) return;
        if (holdToClick.on() && !mc.options.attackKey.isPressed()) return;
        if (mc.player.isUsingItem()) return;
        HitResult hit = mc.crosshairTarget;
        boolean onEntity = hit != null && hit.getType() == HitResult.Type.ENTITY;
        // Never interfere with mining: holding attack on a block is vanilla block breaking.
        if (hit != null && hit.getType() == HitResult.Type.BLOCK) return;
        if (onlyEntities.on() && !onEntity) return;

        if (mode.is("Cooldown")) {
            if (mc.player.getAttackCooldownProgress(0f) >= charge.getF()) click();
            return;
        }
        long now = System.nanoTime();
        if (now < nextClickNanos) return;
        click();
        double cps = Rng.between(minCps.getD(), maxCps.getD());
        long interval = (long) (1_000_000_000L / Math.max(1.0, cps));
        // Schedule from max(now, previous) so a lag spike doesn't trigger a burst of catch-up clicks.
        nextClickNanos = Math.max(now, nextClickNanos) + interval;
    }

    private void click() {
        ((MinecraftClientAccessor) mc).p8$doAttack();
    }

    @Override
    public String getSuffix() {
        return mode.is("Cooldown") ? "Cooldown" : minCps.getI() + "-" + maxCps.getI();
    }
}
