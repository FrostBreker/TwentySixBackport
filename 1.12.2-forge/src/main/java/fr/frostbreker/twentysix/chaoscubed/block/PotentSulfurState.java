package fr.frostbreker.twentysix.chaoscubed.block;

import net.minecraft.util.IStringSerializable;
import java.util.Locale;

/** What potent sulfur does: nothing, gas, or a geyser. */
public enum PotentSulfurState implements IStringSerializable {
    DRY, WET, DORMANT, ERUPTING, CONTINUOUS;

    @Override
    public String getName() {
        return this.name().toLowerCase(Locale.ROOT);
    }
}
