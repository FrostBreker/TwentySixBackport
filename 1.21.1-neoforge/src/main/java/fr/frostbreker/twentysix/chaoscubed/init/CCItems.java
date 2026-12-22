package fr.frostbreker.twentysix.chaoscubed.init;

import fr.frostbreker.twentysix.TwentySixMod;
import fr.frostbreker.twentysix.chaoscubed.item.SulfurCubeBucketItem;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.BlockItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.JukeboxSong;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.component.CustomData;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Items of Chaos Cubed: one block item per block, plus the items of later phases.
 */
public final class CCItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(TwentySixMod.MOD_ID);

    /** Block items in registration order (Creative tab). */
    public static final Map<DeferredBlock<?>, DeferredItem<BlockItem>> BLOCK_ITEMS = new LinkedHashMap<>();

    static {
        for (var entry : CCBlocks.BLOCKS.getEntries()) {
            @SuppressWarnings("unchecked")
            DeferredBlock<?> block = (DeferredBlock<?>) entry;
            BLOCK_ITEMS.put(block, ITEMS.registerSimpleBlockItem(block));
        }
    }

    /** 03 §6.6: a mob bucket without fluid (26.x MobBucketItem with Fluids.EMPTY). */
    public static final DeferredItem<SulfurCubeBucketItem> SULFUR_CUBE_BUCKET = ITEMS.registerItem("sulfur_cube_bucket",
            props -> new SulfurCubeBucketItem(CCEntities.SULFUR_CUBE.get(), props),
            new Item.Properties().stacksTo(1).component(DataComponents.BUCKET_ENTITY_DATA, CustomData.EMPTY));

    /** 05 §1: Bounce (data-driven jukebox song twentysix:bounce, 234 s, comparator 8). */
    public static final ResourceKey<JukeboxSong> BOUNCE_SONG = ResourceKey.create(Registries.JUKEBOX_SONG, TwentySixMod.id("bounce"));
    public static final DeferredItem<Item> MUSIC_DISC_BOUNCE = ITEMS.registerSimpleItem("music_disc_bounce",
            new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON).jukeboxPlayable(BOUNCE_SONG));

    /** Dedicated 26.x egg texture: neutral (white) tint like the Frostbite egg. */
    public static final DeferredItem<DeferredSpawnEggItem> SULFUR_CUBE_SPAWN_EGG = ITEMS.registerItem("sulfur_cube_spawn_egg",
            props -> new DeferredSpawnEggItem(CCEntities.SULFUR_CUBE, 0xFFFFFF, 0xFFFFFF, props));

    private CCItems() {
    }

    public static void register(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
    }
}
