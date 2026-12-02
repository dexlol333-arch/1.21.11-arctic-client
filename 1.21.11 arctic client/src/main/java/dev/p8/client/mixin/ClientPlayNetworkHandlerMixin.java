package dev.p8.client.mixin;

import dev.p8.client.P8Client;
import dev.p8.client.module.combat.Velocity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayNetworkHandler.class)
public abstract class ClientPlayNetworkHandlerMixin {
    /*
     * Both handlers start with NetworkThreadUtils.forceMainThread, which throws on the netty thread,
     * so RETURN is only reached on the client thread after vanilla applied the packet.
     */

    @Inject(method = "onEntityVelocityUpdate", at = @At("RETURN"))
    private void p8$velocity(EntityVelocityUpdateS2CPacket packet, CallbackInfo ci) {
        if (!P8Client.isReady()) return;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || packet.getEntityId() != mc.player.getId()) return;
        Velocity v = P8Client.modules().get(Velocity.class);
        if (v.isEnabled()) v.apply(mc.player);
    }

    @Inject(method = "onPlayerPositionLook", at = @At("RETURN"))
    private void p8$correction(PlayerPositionLookS2CPacket packet, CallbackInfo ci) {
        if (!P8Client.isReady()) return;
        P8Client.rubberband().onServerCorrection();
    }
}
