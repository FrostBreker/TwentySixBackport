package fr.frostbreker.twentysix.chaoscubed.init;

import fr.frostbreker.twentysix.TwentySixMod;
import net.minecraft.util.registry.Registry;
import net.minecraft.tags.ITag;
import net.minecraft.entity.EntityType;
import net.minecraft.item.Item;
import net.minecraft.block.Block;

/**
 * Tags new in 26.2 (01 §7.1), in the twentysix namespace.
 */
public final class CCTags {
    public static final ITag.INamedTag<Block> SULFUR_SPIKE_REPLACEABLE_BLOCKS = block("sulfur_spike_replaceable_blocks");
    public static final ITag.INamedTag<Block> CAUSES_PERIODIC_GEYSER_ERUPTIONS = block("causes_periodic_geyser_eruptions");
    public static final ITag.INamedTag<Block> CAUSES_CONTINUOUS_GEYSER_ERUPTIONS = block("causes_continuous_geyser_eruptions");
    public static final ITag.INamedTag<Block> SUPPRESSES_BOUNCE = block("suppresses_bounce");
    public static final ITag.INamedTag<EntityType<?>> NOT_AFFECTED_BY_GEYSERS = net.minecraft.tags.EntityTypeTags.createOptional(TwentySixMod.id("not_affected_by_geysers"));

    public static final ITag.INamedTag<Item> SULFUR_CUBE_SWALLOWABLE = item("sulfur_cube_swallowable");
    public static final ITag.INamedTag<Item> SULFUR_CUBE_FOOD = item("sulfur_cube_food");

    private CCTags() {
    }

    public static ITag.INamedTag<Item> item(String name) {
        return net.minecraft.tags.ItemTags.createOptional(TwentySixMod.id(name));
    }

    private static ITag.INamedTag<Block> block(String name) {
        return net.minecraft.tags.BlockTags.createOptional(TwentySixMod.id(name));
    }
}
