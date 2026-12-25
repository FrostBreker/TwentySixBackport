package fr.frostbreker.twentysix.wildernessbound.init;

import fr.frostbreker.twentysix.TwentySixMod;
import fr.frostbreker.twentysix.common.compat.DeferredBlock;
import fr.frostbreker.twentysix.common.compat.DeferredHolder;
import fr.frostbreker.twentysix.common.compat.DeferredItem;
import fr.frostbreker.twentysix.common.compat.DeferredRegister;
import fr.frostbreker.twentysix.common.compat.J8;
import fr.frostbreker.twentysix.wildernessbound.item.CushionItem;
import fr.frostbreker.twentysix.wildernessbound.item.PoplarBoatItem;
import fr.frostbreker.twentysix.wildernessbound.item.PoplarHangingSignItem;
import fr.frostbreker.twentysix.wildernessbound.item.PoplarSignItem;
import fr.frostbreker.twentysix.wildernessbound.item.StrawBedItem;
import net.minecraft.block.Block;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.item.Item;

import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/** Items of Wilderness Bound. */
public final class WBItems {
    private static final Set<String> NO_SIMPLE_ITEM = J8.setOf("potted_poplar_sapling", "poplar_sign", "poplar_wall_sign",
            "poplar_hanging_sign", "poplar_wall_hanging_sign", "straw_bed");
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(TwentySixMod.MOD_ID);
    /** The item of every block, in the order of registration. */
    public static final Map<DeferredBlock<?>, DeferredItem<Item>> BLOCK_ITEMS = new LinkedHashMap<>();

    static {
        for (DeferredHolder<Block, ? extends Block> entry : WBBlocks.BLOCKS.getEntries()) {
            DeferredBlock<?> block = (DeferredBlock<?>) entry;
            if (!NO_SIMPLE_ITEM.contains(block.getId().getPath())) {
                BLOCK_ITEMS.put(block, ITEMS.registerSimpleBlockItem(block));
            }
        }
    }

    public static final DeferredItem<PoplarSignItem> POPLAR_SIGN = ITEMS.register("poplar_sign", PoplarSignItem::new);
    public static final DeferredItem<PoplarHangingSignItem> POPLAR_HANGING_SIGN = ITEMS.register("poplar_hanging_sign", PoplarHangingSignItem::new);
    public static final DeferredItem<PoplarBoatItem> POPLAR_BOAT = ITEMS.register("poplar_boat", () -> new PoplarBoatItem(false));
    public static final DeferredItem<PoplarBoatItem> POPLAR_CHEST_BOAT = ITEMS.register("poplar_chest_boat", () -> new PoplarBoatItem(true));
    public static final DeferredItem<StrawBedItem> STRAW_BED = ITEMS.register("straw_bed", StrawBedItem::new);
    public static final Map<EnumDyeColor, DeferredItem<CushionItem>> CUSHIONS = new EnumMap<>(EnumDyeColor.class);

    static {
        for (EnumDyeColor color : EnumDyeColor.values()) {
            CUSHIONS.put(color, ITEMS.register(WBBlocks.name(color) + "_cushion", () -> new CushionItem(color)));
        }
    }

    private WBItems() {
    }

    public static void register() {
        ITEMS.register();
    }
}
