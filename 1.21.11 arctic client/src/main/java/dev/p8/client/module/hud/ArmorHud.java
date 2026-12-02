package dev.p8.client.module.hud;

import dev.p8.client.module.Category;
import dev.p8.client.module.Module;
import dev.p8.client.setting.BoolSetting;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;

/** Worn armour above the hotbar, right of centre, with durability %. */
public final class ArmorHud extends Module {
    private static final EquipmentSlot[] SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
    private final BoolSetting durability = add(new BoolSetting("Durability", true));

    public ArmorHud() {
        super("Armor", Category.HUD);
    }

    @Override
    public void onRender2D(DrawContext ctx, RenderTickCounter tickCounter) {
        if (mc.player == null || mc.options.hudHidden) return;
        int x = ctx.getScaledWindowWidth() / 2 + 12;
        int y = ctx.getScaledWindowHeight() - 56;
        if (mc.player.isCreative()) y += 14; // no health/food rows in creative
        for (EquipmentSlot slot : SLOTS) {
            ItemStack s = mc.player.getEquippedStack(slot);
            if (!s.isEmpty()) {
                ctx.drawItem(s, x, y);
                if (durability.on() && s.isDamageable() && s.getMaxDamage() > 0) {
                    int pct = Math.round(100f * (s.getMaxDamage() - s.getDamage()) / s.getMaxDamage());
                    int col = pct > 50 ? 0xFF55FF55 : pct > 20 ? 0xFFFFFF55 : 0xFFFF5555;
                    String txt = String.valueOf(pct);
                    ctx.drawTextWithShadow(mc.textRenderer, txt, x + 8 - mc.textRenderer.getWidth(txt) / 2, y - 9, col);
                }
            }
            x += 18;
        }
    }
}
