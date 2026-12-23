package fr.frostbreker.twentysix.chaoscubed.init;

import fr.frostbreker.twentysix.common.compat.Tag;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.item.Item;

/**
 * Tags new in 26.2 (01 §7.1), in the twentysix namespace.
 */
public final class CCTags {
    public static final Tag<Block> SULFUR_SPIKE_REPLACEABLE_BLOCKS = block("sulfur_spike_replaceable_blocks");
    public static final Tag<Block> CAUSES_PERIODIC_GEYSER_ERUPTIONS = block("causes_periodic_geyser_eruptions");
    public static final Tag<Block> CAUSES_CONTINUOUS_GEYSER_ERUPTIONS = block("causes_continuous_geyser_eruptions");
    public static final Tag<Block> SUPPRESSES_BOUNCE = block("suppresses_bounce");
    public static final Tag<Entity> NOT_AFFECTED_BY_GEYSERS = Tag.entity("not_affected_by_geysers");

    public static final Tag<Item> SULFUR_CUBE_SWALLOWABLE = item("sulfur_cube_swallowable");
    public static final Tag<Item> SULFUR_CUBE_FOOD = item("sulfur_cube_food");

    private CCTags() {
    }

    public static Tag<Item> item(String name) {
        return Tag.item(name);
    }

    private static Tag<Block> block(String name) {
        return Tag.block(name);
    }
}
