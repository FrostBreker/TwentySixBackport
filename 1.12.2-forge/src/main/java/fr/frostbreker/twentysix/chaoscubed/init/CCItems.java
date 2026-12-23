package fr.frostbreker.twentysix.chaoscubed.init;

import fr.frostbreker.twentysix.TwentySixMod;
import fr.frostbreker.twentysix.chaoscubed.item.SulfurCubeBucketItem;
import fr.frostbreker.twentysix.common.compat.DeferredBlock;
import fr.frostbreker.twentysix.common.compat.DeferredHolder;
import fr.frostbreker.twentysix.common.compat.DeferredItem;
import fr.frostbreker.twentysix.common.compat.DeferredRegister;
import fr.frostbreker.twentysix.common.item.ModRecord;
import fr.frostbreker.twentysix.common.item.ModSpawnEgg;
import net.minecraft.block.Block;
import net.minecraft.item.Item;

import java.util.LinkedHashMap;
import java.util.Map;

/** Items of Chaos Cubed. */
public final class CCItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(TwentySixMod.MOD_ID);
    /** The item of every block, in the order of registration. */
    public static final Map<DeferredBlock<?>, DeferredItem<Item>> BLOCK_ITEMS = new LinkedHashMap<>();

    static {
        for (DeferredHolder<Block, ? extends Block> entry : CCBlocks.BLOCKS.getEntries()) {
            DeferredBlock<?> block = (DeferredBlock<?>) entry;
            BLOCK_ITEMS.put(block, ITEMS.registerSimpleBlockItem(block));
        }
    }

    public static final DeferredItem<SulfurCubeBucketItem> SULFUR_CUBE_BUCKET = ITEMS.register("sulfur_cube_bucket", SulfurCubeBucketItem::new);
    public static final DeferredItem<ModRecord> MUSIC_DISC_BOUNCE = ITEMS.register("music_disc_bounce",
            () -> new ModRecord("bounce", CCSounds.MUSIC_DISC_BOUNCE.get()));
    public static final DeferredItem<ModSpawnEgg> SULFUR_CUBE_SPAWN_EGG = ITEMS.register("sulfur_cube_spawn_egg",
            () -> new ModSpawnEgg(TwentySixMod.id("sulfur_cube")));

    private CCItems() {
    }

    public static void register() {
        ITEMS.register();
    }
}
