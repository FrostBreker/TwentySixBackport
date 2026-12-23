package fr.frostbreker.twentysix.deepfreeze.init;

import fr.frostbreker.twentysix.TwentySixMod;
import fr.frostbreker.twentysix.common.compat.DeferredBlock;
import fr.frostbreker.twentysix.common.compat.DeferredHolder;
import fr.frostbreker.twentysix.common.compat.DeferredItem;
import fr.frostbreker.twentysix.common.compat.DeferredRegister;
import fr.frostbreker.twentysix.common.item.ModRecord;
import fr.frostbreker.twentysix.common.item.ModSpawnEgg;
import fr.frostbreker.twentysix.deepfreeze.item.IceBallItem;
import net.minecraft.block.Block;
import net.minecraft.item.Item;

import java.util.LinkedHashMap;
import java.util.Map;

/** Items of the Deep Freeze. */
public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(TwentySixMod.MOD_ID);
    /** The item of every block, in the order of registration. */
    public static final Map<DeferredBlock<?>, DeferredItem<Item>> BLOCK_ITEMS = new LinkedHashMap<>();

    static {
        for (DeferredHolder<Block, ? extends Block> entry : ModBlocks.BLOCKS.getEntries()) {
            DeferredBlock<?> block = (DeferredBlock<?>) entry;
            BLOCK_ITEMS.put(block, ITEMS.registerSimpleBlockItem(block));
        }
    }

    public static final DeferredItem<IceBallItem> ICE_BALL = ITEMS.register("ice_ball", IceBallItem::new);
    public static final DeferredItem<ModSpawnEgg> FROSTBITE_SPAWN_EGG = ITEMS.register("frostbite_spawn_egg",
            () -> new ModSpawnEgg(TwentySixMod.id("frostbite")));
    public static final DeferredItem<ModRecord> MUSIC_DISC_FLURRY = ITEMS.register("music_disc_flurry",
            () -> new ModRecord("flurry", ModSounds.MUSIC_DISC_FLURRY.get()));

    private ModItems() {
    }

    public static void register() {
        ITEMS.register();
    }
}
