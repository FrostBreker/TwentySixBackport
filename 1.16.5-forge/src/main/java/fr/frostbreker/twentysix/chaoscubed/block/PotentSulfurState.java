package fr.frostbreker.twentysix.chaoscubed.block;

import net.minecraft.util.IStringSerializable;

/**
 * State of potent sulfur (26.2 block state property potent_sulfur_state).
 */
public enum PotentSulfurState implements IStringSerializable {
    DRY("dry"),
    WET("wet"),
    DORMANT("dormant"),
    ERUPTING("erupting"),
    CONTINUOUS("continuous");

    private final String name;

    PotentSulfurState(String name) {
        this.name = name;
    }

    @Override
    public String toString() {
        return this.name;
    }

    @Override
    public String getSerializedName() {
        return this.name;
    }
}
