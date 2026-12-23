package fr.frostbreker.twentysix.deepfreeze.init;

import fr.frostbreker.twentysix.TwentySixMod;
import net.minecraft.core.Registry;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

/**
 * Tags added by 26.4. They do not exist in 1.21.1, so they live in the twentysix namespace
 * (minecraft:face_occluding_ice_blocks becomes twentysix:face_occluding_ice_blocks, and so on).
 */
public final class ModTags {
    public static final class Blocks {
        public static final TagKey<Block> FACE_OCCLUDING_ICE_BLOCKS = tag("face_occluding_ice_blocks");
        public static final TagKey<Block> TRIGGERS_AMBIENT_ICE_BLOCK_SOUNDS = tag("triggers_ambient_ice_block_sounds");
        public static final TagKey<Block> TRIGGERS_AMBIENT_ICE_CRYSTAL_SOUNDS = tag("triggers_ambient_ice_crystal_sounds");
        public static final TagKey<Block> MELTS_ICICLE_ABOVE = tag("melts_icicle_above");
        public static final TagKey<Block> SPELEOTHEMS = tag("speleothems");
        public static final TagKey<Block> ICE_CAVE_ORE_REPLACEABLES = tag("ice_cave_ore_replaceables");
        public static final TagKey<Block> ICE_CREVASSE_REPLACEABLES = tag("ice_crevasse_replaceables");
        public static final TagKey<Block> LARGE_ICICLE_REPLACEABLE = tag("large_icicle_replaceable");
        public static final TagKey<Block> JUKEBOX_CONTAINERS = tag("jukebox_containers");

        private static TagKey<Block> tag(String name) {
            return TagKey.create(Registry.BLOCK_REGISTRY, TwentySixMod.id(name));
        }

        private Blocks() {
        }
    }

    public static final class Items {
        public static final TagKey<Item> FROSTBITE_PREFERRED_WEAPONS = TagKey.create(Registry.ITEM_REGISTRY, TwentySixMod.id("frostbite_preferred_weapons"));
        public static final TagKey<Item> JUKEBOX_CONTAINERS = TagKey.create(Registry.ITEM_REGISTRY, TwentySixMod.id("jukebox_containers"));

        private Items() {
        }
    }

    public static final class EntityTypes {
        public static final TagKey<EntityType<?>> DOES_NOT_BREAK_BRITTLE_ICE = TagKey.create(Registry.ENTITY_TYPE_REGISTRY, TwentySixMod.id("does_not_break_brittle_ice"));

        private EntityTypes() {
        }
    }

    private ModTags() {
    }
}
