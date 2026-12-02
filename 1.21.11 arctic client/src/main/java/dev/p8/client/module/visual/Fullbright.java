package dev.p8.client.module.visual;

import dev.p8.client.mixin.SimpleOptionAccessor;
import dev.p8.client.module.Category;
import dev.p8.client.module.Module;
import dev.p8.client.setting.ModeSetting;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;

/**
 * Gamma: writes gamma=16 straight into the option, bypassing its 0..1 validator. Original value is
 * restored on disable and before options are saved at shutdown.
 * Night Vision: a client-only infinite effect; the server does not know about it.
 */
public final class Fullbright extends Module {
    private final ModeSetting mode = add(new ModeSetting("Mode", "Gamma", "Gamma", "Night Vision"));

    private Double savedGamma;
    private boolean addedEffect;
    private String appliedMode;

    public Fullbright() {
        super("Fullbright", Category.VISUAL);
    }

    @Override
    public void onTick() {
        // Applied from the tick so a profile loaded before the world exists still takes effect.
        if (appliedMode != null && !appliedMode.equals(mode.get())) restore();
        if (mode.is("Gamma")) {
            if (savedGamma == null && mc.options != null) {
                savedGamma = mc.options.getGamma().getValue();
                ((SimpleOptionAccessor) (Object) mc.options.getGamma()).p8$setRawValue(16.0);
                appliedMode = "Gamma";
            }
        } else if (inGame()) {
            if (!mc.player.hasStatusEffect(StatusEffects.NIGHT_VISION)) {
                mc.player.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, StatusEffectInstance.INFINITE, 0, false, false, false));
                addedEffect = true;
            }
            appliedMode = "Night Vision";
        }
    }

    @Override
    protected void onDisable() {
        restore();
    }

    private void restore() {
        if (savedGamma != null && mc.options != null) {
            ((SimpleOptionAccessor) (Object) mc.options.getGamma()).p8$setRawValue(savedGamma);
        }
        savedGamma = null;
        if (addedEffect && mc.player != null) mc.player.removeStatusEffect(StatusEffects.NIGHT_VISION);
        addedEffect = false;
        appliedMode = null;
    }

    @Override
    public String getSuffix() { return mode.get(); }
}
