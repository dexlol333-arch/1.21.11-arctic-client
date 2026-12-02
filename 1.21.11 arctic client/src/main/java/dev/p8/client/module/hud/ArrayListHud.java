package dev.p8.client.module.hud;

import dev.p8.client.P8Client;
import dev.p8.client.module.Category;
import dev.p8.client.module.Module;
import dev.p8.client.setting.BoolSetting;
import dev.p8.client.setting.ModeSetting;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Enabled modules, top-right, longest first. */
public final class ArrayListHud extends Module {
    private final ModeSetting color = add(new ModeSetting("Color", "Blue", "Blue", "Rainbow", "White"));
    private final BoolSetting suffixes = add(new BoolSetting("Suffixes", true));
    private final BoolSetting background = add(new BoolSetting("Background", false));

    public ArrayListHud() {
        super("ArrayList", Category.HUD);
        setEnabled(true);
    }

    @Override
    protected void onEnable() { }

    @Override
    public void onRender2D(DrawContext ctx, RenderTickCounter tickCounter) {
        if (mc.options.hudHidden || mc.textRenderer == null) return;
        List<String[]> lines = new ArrayList<>();
        for (Module m : P8Client.modules().all()) {
            if (!m.isEnabled() || m.isHiddenFromList()) continue;
            String suffix = suffixes.on() ? m.getSuffix() : null;
            lines.add(new String[]{m.getName(), suffix});
        }
        lines.sort(Comparator.comparingInt((String[] l) -> -width(l)));

        int screenW = ctx.getScaledWindowWidth();
        int y = 2;
        long t = System.currentTimeMillis();
        for (int i = 0; i < lines.size(); i++) {
            String[] l = lines.get(i);
            int w = width(l);
            int x = screenW - w - 2;
            if (background.on()) ctx.fill(x - 2, y - 1, screenW, y + mc.textRenderer.fontHeight + 1, 0x80000000);
            int col = switch (color.get()) {
                case "Rainbow" -> 0xFF000000 | (Color.HSBtoRGB(((t / 20 + i * 12L) % 360) / 360f, 0.55f, 1f) & 0xFFFFFF);
                case "White" -> 0xFFFFFFFF;
                default -> 0xFF8C8CFF;
            };
            ctx.drawTextWithShadow(mc.textRenderer, l[0], x, y, col);
            if (l[1] != null) {
                ctx.drawTextWithShadow(mc.textRenderer, l[1], x + mc.textRenderer.getWidth(l[0] + " "), y, 0xFFAAAAAA);
            }
            y += mc.textRenderer.fontHeight + 2;
        }
    }

    private int width(String[] l) {
        return mc.textRenderer.getWidth(l[1] == null ? l[0] : l[0] + " " + l[1]);
    }
}
