package fr.frostbreker.twentysix.deepfreeze.init;

import fr.frostbreker.twentysix.TwentySixMod;
import fr.frostbreker.twentysix.deepfreeze.item.IceBallItem;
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
            fr.frostbreker.twentysix.common.TwentySixCreativeTab.itemProperties().stacksTo(16));

    // Dedicated 26.x texture (item/generated): white colors keep it untinted.
    public static final DeferredItem<ForgeSpawnEggItem> FROSTBITE_SPAWN_EGG = ITEMS.registerItem("frostbite_spawn_egg",
            props -> new ForgeSpawnEggItem(ModEntities.FROSTBITE, 0xFFFFFF, 0xFFFFFF, props));

    /** 03 §4: Flurry (data-driven jukebox song twentysix:flurry, 154 s, comparator 7). */
    public static final DeferredItem<net.minecraft.world.item.RecordItem> MUSIC_DISC_FLURRY = ITEMS.registerItem("music_disc_flurry",
            props -> new net.minecraft.world.item.RecordItem(7, ModSounds.MUSIC_DISC_FLURRY, props, 154 * 20),
            fr.frostbreker.twentysix.common.TwentySixCreativeTab.itemProperties().stacksTo(1).rarity(Rarity.RARE));

    private ModItems() {
    }

    public static void register(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
    }
}
