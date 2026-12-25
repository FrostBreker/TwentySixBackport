package fr.frostbreker.twentysix.wildernessbound.init;

import fr.frostbreker.twentysix.TwentySixMod;
import fr.frostbreker.twentysix.common.compat.DeferredBlock;
import fr.frostbreker.twentysix.common.compat.DeferredItem;
import fr.frostbreker.twentysix.common.compat.DeferredRegister;
import fr.frostbreker.twentysix.common.compat.J8;
import fr.frostbreker.twentysix.wildernessbound.item.CushionItem;
import fr.frostbreker.twentysix.wildernessbound.item.PoplarBoatItem;
import fr.frostbreker.twentysix.wildernessbound.sign.HangingSignItem;
import net.minecraft.item.BedItem;
import net.minecraft.item.BlockItem;
import net.minecraft.item.DyeColor;
import net.minecraft.item.SignItem;
import net.minecraftforge.eventbus.api.IEventBus;

import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * Items of Wilderness Bound: block items, then the items of later phases.
 */
public final class WBItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(TwentySixMod.MOD_ID);

    /** Blocks without an item (pot, wall signs) or with their own item class (signs, straw bed). */
    private static final Set<String> NO_SIMPLE_ITEM = J8.setOf("potted_poplar_sapling", "poplar_sign", "poplar_wall_sign",
            "poplar_hanging_sign", "poplar_wall_hanging_sign", "straw_bed");

    /** Block items in registration order (Creative tab). */
    public static final Map<DeferredBlock<?>, DeferredItem<BlockItem>> BLOCK_ITEMS = new LinkedHashMap<>();

    static {
        for (var entry : WBBlocks.BLOCKS.getEntries()) {
            @SuppressWarnings("unchecked")
            DeferredBlock<?> block = (DeferredBlock<?>) entry;
            if (!NO_SIMPLE_ITEM.contains(block.getId().getPath())) {
                BLOCK_ITEMS.put(block, ITEMS.registerSimpleBlockItem(block));
            }
        }
    }

    public static final DeferredItem<SignItem> POPLAR_SIGN = ITEMS.registerItem("poplar_sign",
            props -> new SignItem(props.stacksTo(16), WBBlocks.POPLAR_SIGN.get(), WBBlocks.POPLAR_WALL_SIGN.get()));
    public static final DeferredItem<HangingSignItem> POPLAR_HANGING_SIGN = ITEMS.registerItem("poplar_hanging_sign",
            props -> new HangingSignItem(WBBlocks.POPLAR_HANGING_SIGN.get(), WBBlocks.POPLAR_WALL_HANGING_SIGN.get(), props.stacksTo(16)));
    public static final DeferredItem<PoplarBoatItem> POPLAR_BOAT = ITEMS.registerItem("poplar_boat",
            props -> new PoplarBoatItem(false, props.stacksTo(1)));
    public static final DeferredItem<PoplarBoatItem> POPLAR_CHEST_BOAT = ITEMS.registerItem("poplar_chest_boat",
            props -> new PoplarBoatItem(true, props.stacksTo(1)));
    public static final DeferredItem<BedItem> STRAW_BED = ITEMS.registerItem("straw_bed",
            props -> new BedItem(WBBlocks.STRAW_BED.get(), props.stacksTo(16)));
    /** 03 §2: one cushion item per color, stack 16. */
    public static final Map<DyeColor, DeferredItem<CushionItem>> CUSHIONS = new EnumMap<>(DyeColor.class);

    static {
        for (DyeColor color : DyeColor.values()) {
            CUSHIONS.put(color, ITEMS.registerItem(color.getName() + "_cushion", props -> new CushionItem(color, props.stacksTo(16))));
        }
    }

    private WBItems() {
    }

    public static void register(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
    }
}
