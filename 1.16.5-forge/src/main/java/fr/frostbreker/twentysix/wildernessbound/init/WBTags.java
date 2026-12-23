package fr.frostbreker.twentysix.wildernessbound.init;

import fr.frostbreker.twentysix.TwentySixMod;
import net.minecraft.util.registry.Registry;
import net.minecraft.tags.ITag;
import net.minecraft.block.Block;

/**
 * Tags of Wilderness Bound (01 §6.1).
 */
public final class WBTags {
    public static final ITag.INamedTag<Block> REQUIRED_FOR_POPLAR_LEAF_AMBIENCE = net.minecraft.tags.BlockTags.createOptional(TwentySixMod.id("required_for_poplar_leaf_ambience"));
    public static final ITag.INamedTag<net.minecraft.item.Item> MUSHROOMS = net.minecraft.tags.ItemTags.createOptional(TwentySixMod.id("mushrooms"));
    public static final ITag.INamedTag<Block> POPLAR_LOGS = net.minecraft.tags.BlockTags.createOptional(TwentySixMod.id("poplar_logs"));

    private WBTags() {
    }
}
