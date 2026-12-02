package dev.p8.client.module.movement;

import dev.p8.client.module.Category;
import dev.p8.client.module.Module;
import dev.p8.client.setting.NumberSetting;
import dev.p8.client.util.Rng;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;

/**
 * After a sprint hit, releases forward (and sprint) for a few ticks so the next hit starts a fresh
 * sprint and gets sprint knockback again.
 */
public final class WTap extends Module {
    private final NumberSetting minTicks = add(new NumberSetting("Min Ticks", 1, 1, 6, 1));
    private final NumberSetting maxTicks = add(new NumberSetting("Max Ticks", 2, 1, 6, 1));
    private final NumberSetting chance = add(new NumberSetting("Chance", 100, 0, 100, 1));

    private int releaseTicks;
    private boolean holding;

    public WTap() {
        super("WTap", Category.MOVEMENT);
    }

    public boolean isSuppressing() { return isEnabled() && releaseTicks > 0; }

    @Override
    public void onAttack(Entity target) {
        if (!inGame() || !(target instanceof LivingEntity)) return;
        if (!mc.player.isSprinting() || !Rng.chance(chance.getD())) return;
        releaseTicks = Rng.between(minTicks.getI(), maxTicks.getI());
    }

    @Override
    public void onTick() {
        if (!inGame()) return;
        if (releaseTicks > 0) {
            mc.options.forwardKey.setPressed(false);
            mc.options.sprintKey.setPressed(false);
            holding = true;
            releaseTicks--;
        } else if (holding) {
            holding = false;
            KeyBinding.updatePressedStates(); // back to the physical key state
        }
    }

    @Override
    protected void onDisable() {
        releaseTicks = 0;
        if (holding && mc.options != null) KeyBinding.updatePressedStates();
        holding = false;
    }
}
