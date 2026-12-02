package dev.p8.client.mixin;

import net.minecraft.client.option.SimpleOption;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(SimpleOption.class)
public interface SimpleOptionAccessor {
    /** yarn 1.21.11: private T value. Writing it bypasses the option validator (used by Fullbright gamma). */
    @Accessor("value")
    void p8$setRawValue(Object value);
}
