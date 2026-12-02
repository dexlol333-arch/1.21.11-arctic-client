package dev.p8.client.gui;

import dev.p8.client.P8Client;
import dev.p8.client.module.Category;
import dev.p8.client.module.client.ClickGuiModule;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Category panels in the style of the reference screenshot: dark translucent rounded panels,
 * title with a collapse "-", module rows with a ">" expander, inline settings.
 * Left click toggles / edits, right click expands a module, drag headers to move panels,
 * type anywhere to search, Esc closes (or cancels a pending keybind).
 */
public final class ClickGuiScreen extends Screen {
    private final List<Panel> panels = new ArrayList<>();
    private final StringBuilder search = new StringBuilder();
    private Panel dragging;
    private double dragOffX, dragOffY;
    private long lastFrame;

    public ClickGuiScreen() {
        super(Text.literal("P8 ClickGUI"));
        for (Category c : Category.values()) {
            panels.add(new Panel(c, P8Client.config().panel(c), P8Client.modules().byCategory(c)));
        }
    }

    @Override
    public boolean shouldPause() { return false; }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
        // Intentionally empty: drawing our own dim layer avoids vanilla's once-per-frame blur.
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float deltaTicks) {
        long now = System.nanoTime();
        float dt = lastFrame == 0 ? 0f : Math.min(0.1f, (now - lastFrame) / 1e9f);
        lastFrame = now;

        if (P8Client.modules().get(ClickGuiModule.class).darken()) {
            ctx.fill(0, 0, width, height, 0x70000000);
        }
        String query = search.toString().toLowerCase(Locale.ROOT);
        for (Panel p : panels) p.render(ctx, mouseX, mouseY, dt, query);
        drawSearch(ctx);
        for (Panel p : panels) {
            if (p.isListening()) {
                String hint = "Press a key for " + p.listeningName() + " (Esc: cancel, Del: none)";
                int w = textRenderer.getWidth(hint);
                ctx.fill(width / 2 - w / 2 - 4, height - 22, width / 2 + w / 2 + 4, height - 8, 0xD0101014);
                ctx.drawTextWithShadow(textRenderer, hint, width / 2 - w / 2, height - 19, 0xFFFFFFFF);
            }
        }
    }

    private void drawSearch(DrawContext ctx) {
        int w = 150, h = 14;
        int x = width / 2 - w / 2, y = 4;
        Draw.roundRect(ctx, x, y, x + w, y + h, 0xC0101014);
        Draw.roundOutline(ctx, x, y, x + w, y + h, 0x50FFFFFF);
        boolean empty = search.isEmpty();
        String s = empty ? "Search..." : search.toString();
        boolean caret = !empty && (System.currentTimeMillis() / 500) % 2 == 0;
        ctx.drawTextWithShadow(textRenderer, s + (caret ? "_" : ""), x + 5, y + 3, empty ? 0xFF707080 : 0xFFFFFFFF);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        double mx = click.x(), my = click.y();
        int button = click.button();
        for (Panel p : panels) {
            if (p.isListening()) {
                // Mouse buttons 3+ can be bound; left/right click cancels listening.
                if (button >= 2) p.finishListening(dev.p8.client.input.Keys.MOUSE_BASE - button);
                else p.cancelListening();
                return true;
            }
        }
        // Top-most panel first (last rendered).
        for (int i = panels.size() - 1; i >= 0; i--) {
            Panel p = panels.get(i);
            if (p.overHeader(mx, my)) {
                if (button == 0 && p.overCollapse(mx, my)) {
                    p.state().open = !p.state().open;
                } else if (button == 0) {
                    dragging = p;
                    dragOffX = mx - p.state().x;
                    dragOffY = my - p.state().y;
                    panels.remove(i);
                    panels.add(p); // bring to front
                } else if (button == 1) {
                    p.state().open = !p.state().open;
                }
                return true;
            }
            if (p.mouseClicked(mx, my, button, search.toString().toLowerCase(Locale.ROOT))) return true;
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean mouseReleased(Click click) {
        dragging = null;
        for (Panel p : panels) p.mouseReleased();
        return super.mouseReleased(click);
    }

    @Override
    public boolean mouseDragged(Click click, double offsetX, double offsetY) {
        if (dragging != null) {
            dragging.state().x = (int) Math.max(0, Math.min(width - Panel.WIDTH, click.x() - dragOffX));
            dragging.state().y = (int) Math.max(0, Math.min(height - Panel.HEADER, click.y() - dragOffY));
            return true;
        }
        for (Panel p : panels) if (p.mouseDragged(click.x())) return true;
        return super.mouseDragged(click, offsetX, offsetY);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        int dy = (int) Math.round(verticalAmount * 12);
        for (Panel p : panels) p.state().y += dy;
        return true;
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        int key = input.key();
        for (Panel p : panels) {
            if (p.isListening()) {
                if (key == GLFW.GLFW_KEY_ESCAPE) p.cancelListening();
                else if (key == GLFW.GLFW_KEY_DELETE || key == GLFW.GLFW_KEY_BACKSPACE) p.finishListening(dev.p8.client.input.Keys.NONE);
                else p.finishListening(key);
                return true;
            }
        }
        if (key == GLFW.GLFW_KEY_BACKSPACE && !search.isEmpty()) {
            search.setLength(search.length() - 1);
            return true;
        }
        if (key == GLFW.GLFW_KEY_ESCAPE && !search.isEmpty()) {
            search.setLength(0);
            return true;
        }
        return super.keyPressed(input);
    }

    @Override
    public boolean charTyped(CharInput input) {
        for (Panel p : panels) if (p.isListening()) return true;
        int cp = input.codepoint();
        if (search.length() < 24 && (Character.isLetterOrDigit(cp) || cp == ' ')) {
            search.appendCodePoint(cp);
            return true;
        }
        return super.charTyped(input);
    }

    @Override
    public void close() {
        String err = P8Client.config().saveActive();
        if (err != null) P8Client.LOG.error("Saving profile on GUI close failed: {}", err);
        super.close();
    }

}
