package fr.frostbreker.twentysix.deepfreeze.init;

import fr.frostbreker.twentysix.TwentySixMod;
import fr.frostbreker.twentysix.deepfreeze.item.IceBallItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.JukeboxSong;
import net.minecraft.world.item.Rarity;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Items of Deep Freeze: one block item per block, plus the items of later phases.
 */
public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(TwentySixMod.MOD_ID);

    /** Block items in registration order (used for the Creative tab). */
    public static final Map<DeferredBlock<?>, DeferredItem<BlockItem>> BLOCK_ITEMS = new LinkedHashMap<>();

    static {
        for (var entry : ModBlocks.BLOCKS.getEntries()) {
            @SuppressWarnings("unchecked")
            DeferredBlock<?> block = (DeferredBlock<?>) entry;
            BLOCK_ITEMS.put(block, ITEMS.registerSimpleBlockItem(block));
        }
    }

    public static final DeferredItem<IceBallItem> ICE_BALL = ITEMS.registerItem("ice_ball", IceBallItem::new,
            new Item.Properties().stacksTo(16));

    // Dedicated 26.x texture (item/generated): white colors keep it untinted.
    public static final DeferredItem<DeferredSpawnEggItem> FROSTBITE_SPAWN_EGG = ITEMS.registerItem("frostbite_spawn_egg",
            props -> new DeferredSpawnEggItem(ModEntities.FROSTBITE, 0xFFFFFF, 0xFFFFFF, props));

    /** 03 §4: Flurry (data-driven jukebox song twentysix:flurry, 154 s, comparator 7). */
    public static final ResourceKey<JukeboxSong> FLURRY_SONG = ResourceKey.create(Registries.JUKEBOX_SONG, TwentySixMod.id("flurry"));
    public static final DeferredItem<Item> MUSIC_DISC_FLURRY = ITEMS.registerSimpleItem("music_disc_flurry",
            new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON).jukeboxPlayable(FLURRY_SONG));

    private ModItems() {
    }

    public static void register(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
    }
}
