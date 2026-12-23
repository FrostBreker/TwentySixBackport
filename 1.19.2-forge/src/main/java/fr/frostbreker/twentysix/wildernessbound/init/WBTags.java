package fr.frostbreker.twentysix.wildernessbound.init;

import fr.frostbreker.twentysix.TwentySixMod;
import net.minecraft.core.Registry;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;

/**
 * Tags of Wilderness Bound (01 §6.1).
 */
public final class WBTags {
    public static final TagKey<Block> REQUIRED_FOR_POPLAR_LEAF_AMBIENCE = TagKey.create(Registry.BLOCK_REGISTRY,
            TwentySixMod.id("required_for_poplar_leaf_ambience"));
    public static final TagKey<net.minecraft.world.item.Item> MUSHROOMS = TagKey.create(Registry.ITEM_REGISTRY, TwentySixMod.id("mushrooms"));
    public static final TagKey<Block> POPLAR_LOGS = TagKey.create(Registry.BLOCK_REGISTRY, TwentySixMod.id("poplar_logs"));

    private WBTags() {
    }
}
