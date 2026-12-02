package dev.p8.client.module.hud;

import dev.p8.client.module.Category;
import dev.p8.client.module.Module;
import dev.p8.client.setting.BoolSetting;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.render.RenderTickCounter;

import java.util.Locale;

/** FPS, coordinates and ping, top-left. */
public final class InfoHud extends Module {
    private final BoolSetting fps = add(new BoolSetting("FPS", true));
    private final BoolSetting coords = add(new BoolSetting("Coords", true));
    private final BoolSetting ping = add(new BoolSetting("Ping", true));

    public InfoHud() {
        super("Info", Category.HUD);
        setEnabled(true);
    }

    @Override
    public void onRender2D(DrawContext ctx, RenderTickCounter tickCounter) {
        if (mc.options.hudHidden) return;
        int y = 2;
        int line = mc.textRenderer.fontHeight + 2;
        if (fps.on()) { row(ctx, "FPS", String.valueOf(mc.getCurrentFps()), y); y += line; }
        if (coords.on() && mc.player != null) {
            String xyz = String.format(Locale.ROOT, "%.0f %.0f %.0f", mc.player.getX(), mc.player.getY(), mc.player.getZ());
            row(ctx, "XYZ", xyz, y);
            y += line;
        }
        if (ping.on() && mc.player != null && mc.getNetworkHandler() != null) {
            PlayerListEntry e = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
            row(ctx, "Ping", e == null ? "?" : e.getLatency() + " ms", y);
        }
    }

    private void row(DrawContext ctx, String label, String value, int y) {
        ctx.drawTextWithShadow(mc.textRenderer, label, 2, y, 0xFFAAAAAA);
        ctx.drawTextWithShadow(mc.textRenderer, value, 2 + mc.textRenderer.getWidth(label + " "), y, 0xFF8C8CFF);
    }
}
