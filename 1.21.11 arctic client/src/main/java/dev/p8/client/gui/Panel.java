package dev.p8.client.gui;

import dev.p8.client.input.Keys;
import dev.p8.client.module.Category;
import dev.p8.client.module.Module;
import dev.p8.client.setting.BoolSetting;
import dev.p8.client.setting.ModeSetting;
import dev.p8.client.setting.NumberSetting;
import dev.p8.client.setting.Setting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;

import java.util.*;

final class Panel {
    static final int WIDTH = 112;
    static final int HEADER = 20;
    private static final int ROW = 16;
    private static final int SROW = 13;
    private static final int SLIDER_ROW = 17;

    private static final int BG = 0xB8121218;
    private static final int OUTLINE = 0x40FFFFFF;
    private static final int TEXT_ON = 0xFFFFFFFF;
    private static final int TEXT_OFF = 0xFF8E8EA0;
    private static final int ACCENT = 0xFF8C8CFF;

    private enum Kind { MODULE, BOOL, NUMBER, MODE, BIND }

    private record Hit(Kind kind, int x1, int y1, int x2, int y2, Module module, Setting<?> setting) { }

    private final Category category;
    private final PanelState state;
    private final List<Module> modules;
    private final Set<Module> expanded = new HashSet<>();
    private final Map<Module, Float> expandAnim = new HashMap<>();
    private final List<Hit> hits = new ArrayList<>();
    private float openAnim;
    private NumberSetting draggingSlider;
    private int sliderX1, sliderX2;
    private Module listening;

    Panel(Category category, PanelState state, List<Module> modules) {
        this.category = category;
        this.state = state;
        this.modules = modules;
        this.openAnim = state.open ? 1f : 0f;
    }

    PanelState state() { return state; }

    boolean isListening() { return listening != null; }
    String listeningName() { return listening == null ? "" : listening.getName(); }

    void finishListening(int key) {
        if (listening != null) listening.setKey(key);
        listening = null;
    }

    void cancelListening() { listening = null; }

    boolean overHeader(double mx, double my) {
        return !hidden && Draw.inside(mx, my, state.x, state.y, state.x + WIDTH, state.y + HEADER);
    }

    boolean overCollapse(double mx, double my) {
        return Draw.inside(mx, my, state.x + WIDTH - 20, state.y, state.x + WIDTH, state.y + HEADER);
    }

    private boolean hidden;

    void render(DrawContext ctx, int mx, int my, float dt, String query) {
        hits.clear();
        TextRenderer tr = MinecraftClient.getInstance().textRenderer;
        List<Module> visible = new ArrayList<>();
        for (Module m : modules) if (query.isEmpty() || m.getName().toLowerCase(Locale.ROOT).contains(query)) visible.add(m);
        hidden = !query.isEmpty() && visible.isEmpty();
        if (hidden) return;

        boolean open = state.open || !query.isEmpty();
        openAnim = Draw.approach(openAnim, open ? 1f : 0f, dt, 14f);
        for (Module m : modules) {
            float cur = expandAnim.getOrDefault(m, 0f);
            expandAnim.put(m, Draw.approach(cur, expanded.contains(m) ? 1f : 0f, dt, 16f));
        }

        int content = 0;
        for (Module m : visible) content += ROW + Math.round(expandAnim.get(m) * settingsHeight(m));
        int bodyH = Math.round(openAnim * (content + 4));
        int x = state.x, y = state.y;
        int bottom = y + HEADER + bodyH;

        Draw.roundRect(ctx, x, y, x + WIDTH, bottom, BG);
        Draw.roundOutline(ctx, x, y, x + WIDTH, bottom, OUTLINE);
        ctx.drawTextWithShadow(tr, category.displayName, x + 9, y + 6, TEXT_ON);
        ctx.drawTextWithShadow(tr, state.open ? "-" : "+", x + WIDTH - 12, y + 6, TEXT_ON);
        if (bodyH <= 0) return;

        ctx.enableScissor(x, y + HEADER, x + WIDTH, bottom);
        int ry = y + HEADER;
        for (Module m : visible) {
            boolean hover = Draw.inside(mx, my, x, ry, x + WIDTH, ry + ROW);
            if (hover) ctx.fill(x + 1, ry, x + WIDTH - 1, ry + ROW, 0x18FFFFFF);
            ctx.drawTextWithShadow(tr, m.getName(), x + 9, ry + 4, m.isEnabled() ? TEXT_ON : TEXT_OFF);
            ctx.drawTextWithShadow(tr, expanded.contains(m) ? "v" : ">", x + WIDTH - 12, ry + 4, TEXT_OFF);
            hits.add(new Hit(Kind.MODULE, x, ry, x + WIDTH, ry + ROW, m, null));
            ry += ROW;

            float a = expandAnim.get(m);
            if (a > 0f) {
                int full = settingsHeight(m);
                int shown = Math.round(a * full);
                ctx.fill(x + 5, ry, x + 6, ry + shown, 0x30FFFFFF);
                ctx.enableScissor(x, ry, x + WIDTH, Math.min(ry + shown, bottom));
                int sy = ry;
                int firstHit = hits.size();
                for (Setting<?> s : m.getSettings()) {
                    if (!s.isVisible()) continue;
                    sy = drawSetting(ctx, tr, m, s, x, sy, mx, my);
                }
                String bind = listening == m ? "..." : Keys.name(m.getKey());
                ctx.drawTextWithShadow(tr, "Bind", x + 10, sy + 2, TEXT_OFF);
                ctx.drawTextWithShadow(tr, bind, x + WIDTH - 9 - tr.getWidth(bind), sy + 2, ACCENT);
                hits.add(new Hit(Kind.BIND, x, sy, x + WIDTH, sy + SROW, m, null));
                ctx.disableScissor();
                // Rows still hidden by the expand animation are not clickable yet.
                int limit = ry + shown;
                hits.subList(firstHit, hits.size()).removeIf(h -> h.y2 > limit);
                ry += shown;
            }
        }
        ctx.disableScissor();
    }

    private int drawSetting(DrawContext ctx, TextRenderer tr, Module m, Setting<?> s, int x, int sy, int mx, int my) {
        if (s instanceof BoolSetting b) {
            ctx.drawTextWithShadow(tr, b.getName(), x + 10, sy + 2, TEXT_OFF);
            int bx = x + WIDTH - 16;
            ctx.fill(bx, sy + 2, bx + 8, sy + 10, 0xFF2A2A34);
            if (b.on()) ctx.fill(bx + 1, sy + 3, bx + 7, sy + 9, ACCENT);
            hits.add(new Hit(Kind.BOOL, x, sy, x + WIDTH, sy + SROW, m, s));
            return sy + SROW;
        }
        if (s instanceof NumberSetting n) {
            ctx.drawTextWithShadow(tr, n.getName(), x + 10, sy + 2, TEXT_OFF);
            String v = n.displayValue();
            ctx.drawTextWithShadow(tr, v, x + WIDTH - 9 - tr.getWidth(v), sy + 2, TEXT_ON);
            int sx1 = x + 10, sx2 = x + WIDTH - 9;
            int barY = sy + 12;
            ctx.fill(sx1, barY, sx2, barY + 2, 0xFF2A2A34);
            ctx.fill(sx1, barY, sx1 + (int) Math.round((sx2 - sx1) * n.fraction()), barY + 2, ACCENT);
            hits.add(new Hit(Kind.NUMBER, x, sy, x + WIDTH, sy + SLIDER_ROW, m, s));
            return sy + SLIDER_ROW;
        }
        if (s instanceof ModeSetting md) {
            ctx.drawTextWithShadow(tr, md.getName(), x + 10, sy + 2, TEXT_OFF);
            String v = md.get();
            ctx.drawTextWithShadow(tr, v, x + WIDTH - 9 - tr.getWidth(v), sy + 2, ACCENT);
            hits.add(new Hit(Kind.MODE, x, sy, x + WIDTH, sy + SROW, m, s));
            return sy + SROW;
        }
        return sy;
    }

    private int settingsHeight(Module m) {
        int h = SROW; // bind row
        for (Setting<?> s : m.getSettings()) {
            if (!s.isVisible()) continue;
            h += s instanceof NumberSetting ? SLIDER_ROW : SROW;
        }
        return h;
    }

    boolean mouseClicked(double mx, double my, int button, String query) {
        if (hidden) return false;
        for (Hit h : hits) {
            if (!Draw.inside(mx, my, h.x1, h.y1, h.x2, h.y2)) continue;
            switch (h.kind) {
                case MODULE -> {
                    if (button == 0) h.module.toggle();
                    else if (button == 1) {
                        if (!expanded.add(h.module)) expanded.remove(h.module);
                    }
                }
                case BOOL -> { if (button == 0) ((BoolSetting) h.setting).toggle(); }
                case MODE -> ((ModeSetting) h.setting).cycle(button != 1);
                case NUMBER -> {
                    if (button == 0) {
                        draggingSlider = (NumberSetting) h.setting;
                        sliderX1 = h.x1 + 10;
                        sliderX2 = h.x2 - 9;
                        mouseDragged(mx);
                    }
                }
                case BIND -> { if (button == 0) listening = h.module; }
            }
            return true;
        }
        // Swallow clicks on the panel body so they don't fall through to panels underneath.
        return !hits.isEmpty() && Draw.inside(mx, my, state.x, state.y, state.x + WIDTH, hits.get(hits.size() - 1).y2);
    }

    boolean mouseDragged(double mx) {
        if (draggingSlider == null) return false;
        draggingSlider.setFraction((mx - sliderX1) / (double) Math.max(1, sliderX2 - sliderX1));
        return true;
    }

    void mouseReleased() {
        draggingSlider = null;
    }
}
