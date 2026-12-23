package fr.frostbreker.twentysix.deepfreeze.init;

import fr.frostbreker.twentysix.common.compat.Tag;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.item.Item;

/**
 * Tags added by 26.4. They do not exist in 1.21.1, so they live in the twentysix namespace
 * (minecraft:face_occluding_ice_blocks becomes twentysix:face_occluding_ice_blocks, and so on).
 */
public final class ModTags {
    public static final class Blocks {
        public static final Tag<Block> FACE_OCCLUDING_ICE_BLOCKS = tag("face_occluding_ice_blocks");
        public static final Tag<Block> TRIGGERS_AMBIENT_ICE_BLOCK_SOUNDS = tag("triggers_ambient_ice_block_sounds");
        public static final Tag<Block> TRIGGERS_AMBIENT_ICE_CRYSTAL_SOUNDS = tag("triggers_ambient_ice_crystal_sounds");
        public static final Tag<Block> MELTS_ICICLE_ABOVE = tag("melts_icicle_above");
        public static final Tag<Block> SPELEOTHEMS = tag("speleothems");
        public static final Tag<Block> ICE_CAVE_ORE_REPLACEABLES = tag("ice_cave_ore_replaceables");
        public static final Tag<Block> ICE_CREVASSE_REPLACEABLES = tag("ice_crevasse_replaceables");
        public static final Tag<Block> LARGE_ICICLE_REPLACEABLE = tag("large_icicle_replaceable");
        public static final Tag<Block> JUKEBOX_CONTAINERS = tag("jukebox_containers");

        private static Tag<Block> tag(String name) {
            return Tag.block(name);
        }

        private Blocks() {
        }
    }

    public static final class Items {
        public static final Tag<Item> FROSTBITE_PREFERRED_WEAPONS = Tag.item("frostbite_preferred_weapons");
        public static final Tag<Item> JUKEBOX_CONTAINERS = Tag.item("jukebox_containers");

        private Items() {
        }
    }

    public static final class EntityTypes {
        public static final Tag<Entity> DOES_NOT_BREAK_BRITTLE_ICE = Tag.entity("does_not_break_brittle_ice");

        private EntityTypes() {
        }
    }

    private ModTags() {
    }
}
