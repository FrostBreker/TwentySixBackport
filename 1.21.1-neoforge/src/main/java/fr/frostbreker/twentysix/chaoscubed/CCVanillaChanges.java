package fr.frostbreker.twentysix.chaoscubed;

import com.google.common.collect.ImmutableList;
import fr.frostbreker.twentysix.chaoscubed.init.CCBlocks;
import fr.frostbreker.twentysix.chaoscubed.init.CCItems;
import fr.frostbreker.twentysix.chaoscubed.worldgen.SulfurCaves;
import fr.frostbreker.twentysix.common.TwentySixConfig;
import net.minecraft.advancements.critereon.LocationPredicate;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer;
import net.minecraft.world.level.storage.loot.predicates.LocationCheck;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.common.BasicItemListing;
import net.neoforged.neoforge.event.LootTableLoadEvent;
import net.neoforged.neoforge.event.village.WandererTradesEvent;

/**
 * Chaos Cubed changes to vanilla content (05 §2 and §3).
 */
public final class CCVanillaChanges {
    private static final ResourceLocation ABANDONED_MINESHAFT = ResourceLocation.withDefaultNamespace("chests/abandoned_mineshaft");

    private CCVanillaChanges() {
    }

    /** 05 §2.1: Bounce, weight 10, in the 3-roll pool (rails, torches) of mineshaft chests in the Sulfur Caves. */
    @SubscribeEvent
    public static void onLootTableLoad(LootTableLoadEvent event) {
        if (!ABANDONED_MINESHAFT.equals(event.getName()) || !TwentySixConfig.get(TwentySixConfig.CC_ENABLE_LOOT_CHANGES, true)) {
            return;
        }
        LootTable table = event.getTable();
        if (table.pools.size() < 3) {
            return;
        }
        var biome = event.getRegistries().lookup(Registries.BIOME).flatMap(l -> l.get(SulfurCaves.SULFUR_CAVES));
        if (biome.isEmpty()) {
            return;
        }
        LootPool pool = table.pools.get(2);
        pool.entries = ImmutableList.<LootPoolEntryContainer>builder().addAll(pool.entries)
                .add(LootItem.lootTableItem(CCItems.MUSIC_DISC_BOUNCE.get()).setWeight(10)
                        .when(LocationCheck.checkLocation(LocationPredicate.Builder.location().setBiomes(HolderSet.direct(biome.get()))))
                        .build())
                .build();
    }

    /** 05 §3: wandering trader common pool, 1 emerald for 2 sulfur spikes, 5 uses. */
    @SubscribeEvent
    public static void onWandererTrades(WandererTradesEvent event) {
        if (TwentySixConfig.get(TwentySixConfig.CC_ENABLE_LOOT_CHANGES, true)) {
            event.getGenericTrades().add(new BasicItemListing(1, new ItemStack(CCBlocks.SULFUR_SPIKE.get(), 2), 5, 1, 0.05F));
        }
    }
}
