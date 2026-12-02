package dev.p8.client.module.combat;

import dev.p8.client.module.Category;
import dev.p8.client.module.Module;
import dev.p8.client.setting.NumberSetting;
import dev.p8.client.util.Rng;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.math.Vec3d;

/**
 * Scales the velocity the server just set on the local player (EntityVelocityUpdateS2CPacket).
 * Explosion knockback (ExplosionS2CPacket) is not handled. Movement is server-authoritative:
 * the server may correct you if it disagrees with the reduced knockback.
 */
public final class Velocity extends Module {
    private final NumberSetting horizontal = add(new NumberSetting("Horizontal", 85, 0, 100, 1));
    private final NumberSetting vertical = add(new NumberSetting("Vertical", 100, 0, 100, 1));
    private final NumberSetting chance = add(new NumberSetting("Chance", 100, 0, 100, 1));

    public Velocity() {
        super("Velocity", Category.COMBAT);
    }

    public void apply(ClientPlayerEntity player) {
        if (!Rng.chance(chance.getD())) return;
        Vec3d v = player.getVelocity();
        double h = horizontal.getD() / 100.0;
        double y = vertical.getD() / 100.0;
        player.setVelocity(v.x * h, v.y * y, v.z * h);
    }

    @Override
    public String getSuffix() { return horizontal.getI() + "%"; }
}
