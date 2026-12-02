package dev.p8.client.module.hud;

import dev.p8.client.module.Category;
import dev.p8.client.module.Module;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.effect.StatusEffectInstance;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Active effects, bottom-right: name, level and remaining time. */
public final class PotionsHud extends Module {
    public PotionsHud() {
        super("Potions", Category.HUD);
    }

    @Override
    public void onRender2D(DrawContext ctx, RenderTickCounter tickCounter) {
        if (mc.player == null || mc.options.hudHidden) return;
        List<StatusEffectInstance> effects = new ArrayList<>(mc.player.getStatusEffects());
        effects.sort(Comparator.comparingInt(StatusEffectInstance::getDuration));
        int y = ctx.getScaledWindowHeight() - 12;
        int right = ctx.getScaledWindowWidth() - 2;
        for (StatusEffectInstance e : effects) {
            String name = e.getEffectType().value().getName().getString();
            if (e.getAmplifier() > 0) name += " " + roman(e.getAmplifier() + 1);
            String time = e.isInfinite() ? "**:**" : format(e.getDuration());
            String full = name + " " + time;
            int x = right - mc.textRenderer.getWidth(full);
            int col = 0xFF000000 | (e.getEffectType().value().getColor() & 0xFFFFFF);
            ctx.drawTextWithShadow(mc.textRenderer, name, x, y, col);
            ctx.drawTextWithShadow(mc.textRenderer, time, x + mc.textRenderer.getWidth(name + " "), y, 0xFFAAAAAA);
            y -= mc.textRenderer.fontHeight + 2;
        }
    }

    private static String format(int ticks) {
        int s = Math.max(0, ticks) / 20;
        return (s / 60) + ":" + String.format("%02d", s % 60);
    }

    private static String roman(int n) {
        String[] r = {"", "I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X"};
        return n >= 0 && n < r.length ? r[n] : String.valueOf(n);
    }
}
