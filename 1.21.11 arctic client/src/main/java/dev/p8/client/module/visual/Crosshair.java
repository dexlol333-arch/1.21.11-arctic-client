package dev.p8.client.module.visual;

import dev.p8.client.module.Category;
import dev.p8.client.module.Module;
import dev.p8.client.setting.BoolSetting;
import dev.p8.client.setting.ModeSetting;
import dev.p8.client.setting.NumberSetting;
import net.minecraft.client.gui.DrawContext;

/** Replaces the vanilla first-person crosshair (InGameHud#renderCrosshair is cancelled). */
public final class Crosshair extends Module {
    private final NumberSetting gap = add(new NumberSetting("Gap", 2, 0, 10, 1));
    private final NumberSetting length = add(new NumberSetting("Length", 4, 1, 15, 1));
    private final NumberSetting thickness = add(new NumberSetting("Thickness", 1, 1, 4, 1));
    private final BoolSetting dot = add(new BoolSetting("Dot", false));
    private final BoolSetting outline = add(new BoolSetting("Outline", true));
    private final ModeSetting color = add(new ModeSetting("Color", "White", "White", "Green", "Cyan", "Red", "Yellow"));

    public Crosshair() {
        super("Crosshair", Category.VISUAL);
    }

    /** Keep vanilla in third person and while the debug crosshair is wanted. */
    public boolean replacesVanilla() {
        return mc.options.getPerspective().isFirstPerson();
    }

    public void draw(DrawContext ctx) {
        int cx = ctx.getScaledWindowWidth() / 2;
        int cy = ctx.getScaledWindowHeight() / 2;
        int g = gap.getI();
        int l = length.getI();
        int t = thickness.getI();
        int col = switch (color.get()) {
            case "Green" -> 0xFF40FF60;
            case "Cyan" -> 0xFF40E0FF;
            case "Red" -> 0xFFFF4040;
            case "Yellow" -> 0xFFFFE040;
            default -> 0xFFFFFFFF;
        };
        int half = t / 2;
        // left, right, up, down arms as {x1, y1, x2, y2}
        int[][] arms = {
                {cx - g - l, cy - half, cx - g, cy - half + t},
                {cx + g + 1, cy - half, cx + g + 1 + l, cy - half + t},
                {cx - half, cy - g - l, cx - half + t, cy - g},
                {cx - half, cy + g + 1, cx - half + t, cy + g + 1 + l},
        };
        if (outline.on()) {
            for (int[] a : arms) ctx.fill(a[0] - 1, a[1] - 1, a[2] + 1, a[3] + 1, 0xC0000000);
            if (dot.on()) ctx.fill(cx - half - 1, cy - half - 1, cx - half + t + 1, cy - half + t + 1, 0xC0000000);
        }
        for (int[] a : arms) ctx.fill(a[0], a[1], a[2], a[3], col);
        if (dot.on()) ctx.fill(cx - half, cy - half, cx - half + t, cy - half + t, col);
    }
}
