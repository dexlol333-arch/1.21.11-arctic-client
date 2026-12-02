package dev.p8.client.module.combat;

import dev.p8.client.module.Category;
import dev.p8.client.module.Module;
import dev.p8.client.setting.BoolSetting;
import dev.p8.client.setting.NumberSetting;
import dev.p8.client.util.Targets;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;

public final class Hitboxes extends Module {
    private final NumberSetting expand = add(new NumberSetting("Expand", 0.15, 0.0, 1.0, 0.05));
    private final BoolSetting mobs = add(new BoolSetting("Mobs", false));

    public Hitboxes() {
        super("Hitboxes", Category.COMBAT);
    }

    public float expand() { return expand.getF(); }

    public boolean appliesTo(Entity e) {
        if (e instanceof PlayerEntity p) return Targets.validPlayer(p);
        return mobs.on() && e instanceof LivingEntity && e.isAlive();
    }

    @Override
    public String getSuffix() { return expand.displayValue(); }
}
