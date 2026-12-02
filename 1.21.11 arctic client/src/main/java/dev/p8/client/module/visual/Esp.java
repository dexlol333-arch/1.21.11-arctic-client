package dev.p8.client.module.visual;

import dev.p8.client.module.Category;
import dev.p8.client.module.Module;
import dev.p8.client.setting.BoolSetting;
import dev.p8.client.setting.ModeSetting;
import dev.p8.client.util.Targets;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;

/**
 * Outline ESP through vanilla's glowing-entity pass (MinecraftClient#hasOutline), visible through
 * walls. The outline colour comes from Entity#getTeamColorValue, overridden here.
 */
public final class Esp extends Module {
    private final BoolSetting players = add(new BoolSetting("Players", true));
    private final BoolSetting mobs = add(new BoolSetting("Mobs", false));
    private final BoolSetting items = add(new BoolSetting("Items", false));
    private final ModeSetting color = add(new ModeSetting("Color", "Health", "Health", "Team", "White", "Red", "Blue", "Green"));

    public Esp() {
        super("ESP", Category.VISUAL);
    }

    public boolean shouldOutline(Entity e) {
        if (mc.player == null || e == mc.player) return false;
        if (e instanceof PlayerEntity p) return players.on() && Targets.validPlayer(p);
        if (e instanceof LivingEntity l) return mobs.on() && l.isAlive();
        if (e instanceof ItemEntity) return items.on();
        return false;
    }

    /** ARGB-less RGB as vanilla expects, or null to keep the vanilla colour. */
    public Integer colorFor(Entity e) {
        if (!shouldOutline(e)) return null;
        return switch (color.get()) {
            case "Team" -> null;
            case "White" -> 0xFFFFFF;
            case "Red" -> 0xFF4040;
            case "Blue" -> 0x5A78FF;
            case "Green" -> 0x40FF60;
            default -> healthColor(e);
        };
    }

    private static Integer healthColor(Entity e) {
        if (!(e instanceof LivingEntity l)) return 0xFFFFFF;
        float max = l.getMaxHealth();
        float f = max > 0 ? Math.max(0f, Math.min(1f, l.getHealth() / max)) : 0f;
        int r = (int) (255 * (1f - f));
        int g = (int) (255 * f);
        return (r << 16) | (g << 8) | 0x30;
    }
}
