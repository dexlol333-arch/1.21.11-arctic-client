package dev.p8.client.module.visual;

import dev.p8.client.module.Category;
import dev.p8.client.module.Module;
import dev.p8.client.setting.BoolSetting;
import dev.p8.client.setting.NumberSetting;
import dev.p8.client.util.Projection;
import dev.p8.client.util.Targets;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.util.math.Vec3d;

import java.util.Locale;

/**
 * 2D nametags drawn on the HUD layer above each player, projected with the game's own FOV.
 * Drawn on top of everything (visible through walls). Vanilla tags are left as they are.
 */
public final class Nametags extends Module {
    private final NumberSetting range = add(new NumberSetting("Range", 64, 8, 256, 8));
    private final NumberSetting scale = add(new NumberSetting("Scale", 1.0, 0.5, 2.0, 0.1));
    private final BoolSetting health = add(new BoolSetting("Health", true));
    private final BoolSetting distance = add(new BoolSetting("Distance", true));
    private final BoolSetting ping = add(new BoolSetting("Ping", false));

    private final Projection projection = new Projection();

    public Nametags() {
        super("Nametags", Category.VISUAL);
    }

    @Override
    public void onRender2D(DrawContext ctx, RenderTickCounter tickCounter) {
        if (!inGame() || mc.options.hudHidden) return;
        float tick = tickCounter.getTickProgress(true);
        if (!projection.update(tick)) return;
        double rangeSq = range.getD() * range.getD();
        float s = scale.getF();

        for (AbstractClientPlayerEntity p : mc.world.getPlayers()) {
            if (!Targets.validPlayer(p) || mc.player.squaredDistanceTo(p) > rangeSq) continue;
            Vec3d head = p.getLerpedPos(tick).add(0, p.getHeight() + 0.35, 0);
            double[] sp = projection.project(head);
            if (sp == null) continue;

            String text = buildText(p);
            int w = mc.textRenderer.getWidth(text);
            ctx.getMatrices().pushMatrix();
            ctx.getMatrices().translate((float) sp[0], (float) sp[1]);
            ctx.getMatrices().scale(s, s);
            int x = -w / 2;
            int y = -mc.textRenderer.fontHeight;
            ctx.fill(x - 2, y - 2, x + w + 2, y + mc.textRenderer.fontHeight + 1, 0x90000000);
            ctx.drawTextWithShadow(mc.textRenderer, text, x, y, 0xFFFFFFFF);
            ctx.getMatrices().popMatrix();
        }
    }

    private String buildText(AbstractClientPlayerEntity p) {
        StringBuilder sb = new StringBuilder(p.getName().getString());
        if (health.on()) {
            float hp = p.getHealth() + p.getAbsorptionAmount();
            String c = hp >= 14 ? "§a" : hp >= 7 ? "§e" : "§c";
            sb.append(' ').append(c).append(String.format(Locale.ROOT, "%.1f", hp)).append("§r");
        }
        if (distance.on()) {
            sb.append(" §7").append(String.format(Locale.ROOT, "%.0fm", mc.player.distanceTo(p))).append("§r");
        }
        if (ping.on() && mc.getNetworkHandler() != null) {
            PlayerListEntry e = mc.getNetworkHandler().getPlayerListEntry(p.getUuid());
            if (e != null) sb.append(" §8").append(e.getLatency()).append("ms");
        }
        return sb.toString();
    }
}
