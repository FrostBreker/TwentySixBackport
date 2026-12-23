package fr.frostbreker.twentysix.wildernessbound.init;

import fr.frostbreker.twentysix.common.compat.Tag;
import net.minecraft.block.Block;
import net.minecraft.item.Item;

/**
 * Tags of Wilderness Bound (01 §6.1).
 */
public final class WBTags {
    public static final Tag<Block> REQUIRED_FOR_POPLAR_LEAF_AMBIENCE = Tag.block("required_for_poplar_leaf_ambience");
    public static final Tag<Item> MUSHROOMS = Tag.item("mushrooms");
    public static final Tag<Block> POPLAR_LOGS = Tag.block("poplar_logs");

    private WBTags() {
    }
}
