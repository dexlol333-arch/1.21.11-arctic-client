package dev.p8.client.mixin;

import dev.p8.client.P8Client;
import dev.p8.client.module.combat.Hitboxes;
import dev.p8.client.module.visual.Esp;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class EntityMixin {
    /**
     * Hitboxes: the crosshair entity raycast expands each candidate box by getTargetingMargin(),
     * so raising it only changes client-side targeting, not the entity's real box.
     */
    @Inject(method = "getTargetingMargin", at = @At("RETURN"), cancellable = true)
    private void p8$targetingMargin(CallbackInfoReturnable<Float> cir) {
        if (!P8Client.isReady()) return;
        Hitboxes hb = P8Client.modules().get(Hitboxes.class);
        if (!hb.isEnabled()) return;
        Entity self = (Entity) (Object) this;
        if (hb.appliesTo(self)) cir.setReturnValue(cir.getReturnValueF() + hb.expand());
    }

    /** ESP outline colour. */
    @Inject(method = "getTeamColorValue", at = @At("RETURN"), cancellable = true)
    private void p8$teamColor(CallbackInfoReturnable<Integer> cir) {
        if (!P8Client.isReady()) return;
        Esp esp = P8Client.modules().get(Esp.class);
        if (!esp.isEnabled()) return;
        Entity self = (Entity) (Object) this;
        Integer color = esp.colorFor(self);
        if (color != null) cir.setReturnValue(color);
    }
}
