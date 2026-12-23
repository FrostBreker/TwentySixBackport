package fr.frostbreker.twentysix.deepfreeze.init;

import fr.frostbreker.twentysix.TwentySixMod;
import net.minecraft.util.registry.Registry;
import net.minecraft.tags.ITag;
import net.minecraft.entity.EntityType;
import net.minecraft.item.Item;
import net.minecraft.block.Block;

/**
 * Tags added by 26.4. They do not exist in 1.21.1, so they live in the twentysix namespace
 * (minecraft:face_occluding_ice_blocks becomes twentysix:face_occluding_ice_blocks, and so on).
 */
public final class ModTags {
    public static final class Blocks {
        public static final ITag.INamedTag<Block> FACE_OCCLUDING_ICE_BLOCKS = tag("face_occluding_ice_blocks");
        public static final ITag.INamedTag<Block> TRIGGERS_AMBIENT_ICE_BLOCK_SOUNDS = tag("triggers_ambient_ice_block_sounds");
        public static final ITag.INamedTag<Block> TRIGGERS_AMBIENT_ICE_CRYSTAL_SOUNDS = tag("triggers_ambient_ice_crystal_sounds");
        public static final ITag.INamedTag<Block> MELTS_ICICLE_ABOVE = tag("melts_icicle_above");
        public static final ITag.INamedTag<Block> SPELEOTHEMS = tag("speleothems");
        public static final ITag.INamedTag<Block> ICE_CAVE_ORE_REPLACEABLES = tag("ice_cave_ore_replaceables");
        public static final ITag.INamedTag<Block> ICE_CREVASSE_REPLACEABLES = tag("ice_crevasse_replaceables");
        public static final ITag.INamedTag<Block> LARGE_ICICLE_REPLACEABLE = tag("large_icicle_replaceable");
        public static final ITag.INamedTag<Block> JUKEBOX_CONTAINERS = tag("jukebox_containers");

        private static ITag.INamedTag<Block> tag(String name) {
            return net.minecraft.tags.BlockTags.createOptional(TwentySixMod.id(name));
        }

        private Blocks() {
        }
    }

    public static final class Items {
        public static final ITag.INamedTag<Item> FROSTBITE_PREFERRED_WEAPONS = net.minecraft.tags.ItemTags.createOptional(TwentySixMod.id("frostbite_preferred_weapons"));
        public static final ITag.INamedTag<Item> JUKEBOX_CONTAINERS = net.minecraft.tags.ItemTags.createOptional(TwentySixMod.id("jukebox_containers"));

        private Items() {
        }
    }

    public static final class EntityTypes {
        public static final ITag.INamedTag<EntityType<?>> DOES_NOT_BREAK_BRITTLE_ICE = net.minecraft.tags.EntityTypeTags.createOptional(TwentySixMod.id("does_not_break_brittle_ice"));

        private EntityTypes() {
        }
    }

    private ModTags() {
    }
}
