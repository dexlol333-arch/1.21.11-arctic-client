package dev.p8.client.module.movement;

import dev.p8.client.P8Client;
import dev.p8.client.module.Category;
import dev.p8.client.module.Module;
import net.minecraft.client.option.KeyBinding;

/**
 * Holds the vanilla sprint key, so all vanilla sprint conditions (hunger, blindness, using items,
 * sneaking) still apply. Requires the sprint key in "Hold" mode; with "Toggle" sprint set in
 * Controls, setPressed toggles instead of holding.
 */
public final class Sprint extends Module {
    public Sprint() {
        super("Sprint", Category.MOVEMENT);
    }

    @Override
    public void onTick() {
        if (!inGame()) return;
        if (P8Client.modules().get(WTap.class).isSuppressing()) return;
        mc.options.sprintKey.setPressed(true);
    }

    @Override
    protected void onDisable() {
        if (mc.options != null) KeyBinding.updatePressedStates();
    }
}
