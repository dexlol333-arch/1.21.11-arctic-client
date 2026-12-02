package dev.p8.client.module.utility;

import dev.p8.client.P8Client;
import dev.p8.client.mixin.MinecraftClientAccessor;
import dev.p8.client.module.Category;
import dev.p8.client.module.Module;
import dev.p8.client.setting.BoolSetting;
import dev.p8.client.setting.NumberSetting;
import dev.p8.client.util.WorldUtil;

/** Caps vanilla's right-click repeat delay (4 ticks) at the configured value. */
public final class FastPlace extends Module {
    private final NumberSetting delay = add(new NumberSetting("Delay", 1, 0, 4, 1));
    private final BoolSetting blocksOnly = add(new BoolSetting("Blocks Only", true));

    public FastPlace() {
        super("FastPlace", Category.UTILITY);
    }

    @Override
    public void onTick() {
        if (!inGame()) return;
        if (P8Client.rubberband().isBackingOff()) return;
        if (blocksOnly.on() && !WorldUtil.isPlaceableBlock(mc.player.getMainHandStack())) return;
        MinecraftClientAccessor acc = (MinecraftClientAccessor) mc;
        if (acc.p8$getItemUseCooldown() > delay.getI()) acc.p8$setItemUseCooldown(delay.getI());
    }

    @Override
    public String getSuffix() { return delay.displayValue(); }
}
