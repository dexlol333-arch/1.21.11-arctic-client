package dev.p8.client.module.utility;

import dev.p8.client.module.Category;
import dev.p8.client.module.Module;
import dev.p8.client.setting.NumberSetting;
import dev.p8.client.util.Rng;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.Items;

/**
 * 1.21.11 swords cannot block, so this is the shield version of block-hitting: after a hit it holds
 * use for a few ticks so an offhand shield raises between swings. Does nothing without a shield in
 * the offhand. A raised shield blocks your own attacks, so keep hold ticks below your swing rhythm.
 */
public final class BlockHit extends Module {
    private final NumberSetting minTicks = add(new NumberSetting("Min Ticks", 3, 1, 10, 1));
    private final NumberSetting maxTicks = add(new NumberSetting("Max Ticks", 5, 1, 10, 1));
    private final NumberSetting chance = add(new NumberSetting("Chance", 100, 0, 100, 1));

    private int holdTicks;
    private boolean forcing;

    public BlockHit() {
        super("BlockHit", Category.UTILITY);
    }

    @Override
    public void onAttack(Entity target) {
        if (!inGame() || !(target instanceof LivingEntity)) return;
        if (!mc.player.getOffHandStack().isOf(Items.SHIELD)) return;
        if (!Rng.chance(chance.getD())) return;
        // Starts next tick: the attack this tick must go out before the shield comes up.
        holdTicks = Rng.between(minTicks.getI(), maxTicks.getI());
    }

    @Override
    public void onTick() {
        if (!inGame()) return;
        if (holdTicks > 0) {
            mc.options.useKey.setPressed(true);
            forcing = true;
            holdTicks--;
        } else if (forcing) {
            forcing = false;
            KeyBinding.updatePressedStates();
        }
    }

    @Override
    protected void onDisable() {
        holdTicks = 0;
        if (forcing && mc.options != null) KeyBinding.updatePressedStates();
        forcing = false;
    }

    @Override
    public String getSuffix() { return "Shield"; }
}
