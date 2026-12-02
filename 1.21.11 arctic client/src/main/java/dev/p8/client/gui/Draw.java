package dev.p8.client.gui;

import net.minecraft.client.gui.DrawContext;

/** Rounded-rectangle helpers built from non-overlapping fills (overlap would double translucent alpha). */
public final class Draw {
    private Draw() { }

    /** Radius-2 rounded rectangle, coordinates are exclusive on x2/y2 like DrawContext#fill. */
    public static void roundRect(DrawContext ctx, int x1, int y1, int x2, int y2, int color) {
        if (x2 - x1 < 5 || y2 - y1 < 5) { ctx.fill(x1, y1, x2, y2, color); return; }
        ctx.fill(x1 + 2, y1, x2 - 2, y2, color);
        ctx.fill(x1, y1 + 2, x1 + 1, y2 - 2, color);
        ctx.fill(x1 + 1, y1 + 1, x1 + 2, y2 - 1, color);
        ctx.fill(x2 - 1, y1 + 2, x2, y2 - 2, color);
        ctx.fill(x2 - 2, y1 + 1, x2 - 1, y2 - 1, color);
    }

    public static void roundOutline(DrawContext ctx, int x1, int y1, int x2, int y2, int color) {
        if (x2 - x1 < 5 || y2 - y1 < 5) return;
        ctx.fill(x1 + 2, y1, x2 - 2, y1 + 1, color);
        ctx.fill(x1 + 2, y2 - 1, x2 - 2, y2, color);
        ctx.fill(x1, y1 + 2, x1 + 1, y2 - 2, color);
        ctx.fill(x2 - 1, y1 + 2, x2, y2 - 2, color);
        ctx.fill(x1 + 1, y1 + 1, x1 + 2, y1 + 2, color);
        ctx.fill(x2 - 2, y1 + 1, x2 - 1, y1 + 2, color);
        ctx.fill(x1 + 1, y2 - 2, x1 + 2, y2 - 1, color);
        ctx.fill(x2 - 2, y2 - 2, x2 - 1, y2 - 1, color);
    }

    /** Frame-rate independent approach of current toward target. */
    public static float approach(float current, float target, float dt, float speed) {
        float k = 1f - (float) Math.exp(-speed * dt);
        float next = current + (target - current) * k;
        return Math.abs(next - target) < 0.002f ? target : next;
    }

    public static boolean inside(double mx, double my, int x1, int y1, int x2, int y2) {
        return mx >= x1 && mx < x2 && my >= y1 && my < y2;
    }
}
