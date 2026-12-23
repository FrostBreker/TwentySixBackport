package fr.frostbreker.twentysix.chaoscubed;

import com.google.common.collect.ImmutableList;
import fr.frostbreker.twentysix.chaoscubed.init.CCBlocks;
import fr.frostbreker.twentysix.chaoscubed.init.CCItems;
import fr.frostbreker.twentysix.common.TwentySixConfig;
import net.minecraft.util.registry.Registry;
import net.minecraft.util.ResourceLocation;
import net.minecraft.item.ItemStack;
import net.minecraft.loot.LootPool;
import net.minecraft.loot.LootTable;
import net.minecraft.loot.ItemLootEntry;
import net.minecraft.loot.LootEntry;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.common.BasicTrade;
import net.minecraftforge.event.LootTableLoadEvent;
import net.minecraftforge.event.village.WandererTradesEvent;

/**
 * Chaos Cubed changes to vanilla content (05 §2 and §3).
 */
public final class CCVanillaChanges {
    private static final ResourceLocation ABANDONED_MINESHAFT = new ResourceLocation("chests/abandoned_mineshaft");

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
        LootPool pool = table.pools.get(2);
        pool.entries.add(ItemLootEntry.lootTableItem(CCItems.MUSIC_DISC_BOUNCE.get()).setWeight(10)
                        .when(() -> new InSulfurCaves())
                        .build());
    }

    /** 05 §3: wandering trader common pool, 1 emerald for 2 sulfur spikes, 5 uses. */
    @SubscribeEvent
    public static void onWandererTrades(WandererTradesEvent event) {
        if (TwentySixConfig.get(TwentySixConfig.CC_ENABLE_LOOT_CHANGES, true)) {
            event.getGenericTrades().add(new BasicTrade(1, new ItemStack(CCBlocks.SULFUR_SPIKE.get(), 2), 5, 1, 0.05F));
        }
    }

    /** The cave is not a biome in this version. Added from code only, so it never needs a serializer of its own. */
    private static final class InSulfurCaves implements net.minecraft.loot.conditions.ILootCondition {
        @Override
        public net.minecraft.loot.LootConditionType getType() {
            return net.minecraft.loot.conditions.LootConditionManager.RANDOM_CHANCE;
        }

        @Override
        public boolean test(net.minecraft.loot.LootContext context) {
            net.minecraft.util.math.vector.Vector3d origin = context.getParamOrNull(net.minecraft.loot.LootParameters.ORIGIN);
            return origin != null && fr.frostbreker.twentysix.common.worldgen.CaveGeneration.isSulfur(context.getLevel(),
                    context.getLevel().getSeed(), new net.minecraft.util.math.BlockPos(origin));
        }
    }
}
