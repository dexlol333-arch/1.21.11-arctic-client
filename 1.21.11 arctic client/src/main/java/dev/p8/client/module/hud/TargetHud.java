package dev.p8.client.module.hud;

import dev.p8.client.module.Category;
import dev.p8.client.module.Module;
import dev.p8.client.setting.NumberSetting;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;

import java.util.Locale;

/** Last entity you hit: name, health bar and your health lead. Hidden after the timeout. */
public final class TargetHud extends Module {
    private final NumberSetting timeout = add(new NumberSetting("Timeout", 3, 1, 10, 0.5));

    private LivingEntity target;
    private long lastHitMs;
    private float shownHealth = -1;

    public TargetHud() {
        super("TargetHUD", Category.HUD);
    }

    @Override
    public void onAttack(Entity entity) {
        if (entity instanceof LivingEntity l) {
            if (l != target) shownHealth = -1;
            target = l;
            lastHitMs = System.currentTimeMillis();
        }
    }

    @Override
    public void onRender2D(DrawContext ctx, RenderTickCounter tickCounter) {
        if (mc.player == null || mc.options.hudHidden || target == null) return;
        if (!target.isAlive() || target.isRemoved() || mc.player.squaredDistanceTo(target) > 64 * 64
                || System.currentTimeMillis() - lastHitMs > (long) (timeout.getD() * 1000)) {
            target = null;
            return;
        }
        float max = Math.max(1f, target.getMaxHealth());
        float hp = Math.max(0f, target.getHealth());
        if (shownHealth < 0) shownHealth = hp;
        shownHealth += (hp - shownHealth) * 0.15f; // ease the bar

        int w = 130, h = 34;
        int x = ctx.getScaledWindowWidth() / 2 + 14;
        int y = ctx.getScaledWindowHeight() / 2 + 14;
        ctx.fill(x, y, x + w, y + h, 0xC0101014);
        ctx.drawStrokedRectangle(x, y, w, h, 0x40FFFFFF);
        ctx.drawTextWithShadow(mc.textRenderer, target.getName().getString(), x + 5, y + 4, 0xFFFFFFFF);

        float lead = (mc.player.getHealth() + mc.player.getAbsorptionAmount()) - (hp + target.getAbsorptionAmount());
        String leadText = String.format(Locale.ROOT, "%+.1f", lead);
        int leadCol = lead >= 0 ? 0xFF55FF55 : 0xFFFF5555;
        ctx.drawTextWithShadow(mc.textRenderer, leadText, x + w - 5 - mc.textRenderer.getWidth(leadText), y + 4, leadCol);

        String hpText = String.format(Locale.ROOT, "%.1f / %.0f", hp, max);
        ctx.drawTextWithShadow(mc.textRenderer, hpText, x + 5, y + 14, 0xFFAAAAAA);

        int barX = x + 5, barY = y + 26, barW = w - 10;
        ctx.fill(barX, barY, barX + barW, barY + 4, 0xFF2A2A30);
        float f = Math.max(0f, Math.min(1f, shownHealth / max));
        int col = f > 0.5f ? 0xFF55FF55 : f > 0.25f ? 0xFFFFFF55 : 0xFFFF5555;
        ctx.fill(barX, barY, barX + Math.round(barW * f), barY + 4, col);
    }
}
