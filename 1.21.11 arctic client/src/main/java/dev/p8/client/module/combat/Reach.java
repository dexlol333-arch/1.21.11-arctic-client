package dev.p8.client.module.combat;

import dev.p8.client.module.Category;
import dev.p8.client.module.Module;
import dev.p8.client.setting.NumberSetting;

/**
 * Raises the client's entity interaction range (vanilla survival default 3.0). The server validates
 * every attack against its own range check; hits beyond what the server accepts are dropped there.
 */
public final class Reach extends Module {
    private final NumberSetting range = add(new NumberSetting("Range", 3.2, 3.0, 6.0, 0.05));

    public Reach() {
        super("Reach", Category.COMBAT);
    }

    public double range() { return range.getD(); }

    @Override
    public String getSuffix() { return range.displayValue(); }
}
