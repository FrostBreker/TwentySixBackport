package fr.frostbreker.twentysix.chaoscubed.init;

import fr.frostbreker.twentysix.TwentySixMod;
import fr.frostbreker.twentysix.chaoscubed.item.SulfurCubeBucketItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.eventbus.api.IEventBus;
import fr.frostbreker.twentysix.common.compat.DeferredBlock;
import fr.frostbreker.twentysix.common.compat.DeferredItem;
import fr.frostbreker.twentysix.common.compat.DeferredRegister;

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
            props -> new SulfurCubeBucketItem(CCEntities.SULFUR_CUBE, props),
            fr.frostbreker.twentysix.common.TwentySixCreativeTab.itemProperties().stacksTo(1));

    /** 05 §1: Bounce (data-driven jukebox song twentysix:bounce, 234 s, comparator 8). */
    public static final DeferredItem<net.minecraft.world.item.RecordItem> MUSIC_DISC_BOUNCE = ITEMS.registerItem("music_disc_bounce",
            props -> new net.minecraft.world.item.RecordItem(8, CCSounds.MUSIC_DISC_BOUNCE, props, 234 * 20),
            fr.frostbreker.twentysix.common.TwentySixCreativeTab.itemProperties().stacksTo(1).rarity(Rarity.RARE));

    /** Dedicated 26.x egg texture: neutral (white) tint like the Frostbite egg. */
    public static final DeferredItem<ForgeSpawnEggItem> SULFUR_CUBE_SPAWN_EGG = ITEMS.registerItem("sulfur_cube_spawn_egg",
            props -> new ForgeSpawnEggItem(CCEntities.SULFUR_CUBE, 0xFFFFFF, 0xFFFFFF, props));

    private CCItems() {
    }

    public static void register(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
    }
}
