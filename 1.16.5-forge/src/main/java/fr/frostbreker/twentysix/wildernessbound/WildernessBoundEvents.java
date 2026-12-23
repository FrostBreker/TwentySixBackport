package fr.frostbreker.twentysix.wildernessbound;

import fr.frostbreker.twentysix.common.TwentySixConfig;
import fr.frostbreker.twentysix.wildernessbound.block.StrawBedBlock;
import fr.frostbreker.twentysix.wildernessbound.init.WBBlocks;
import net.minecraft.world.server.ServerWorld;
import net.minecraft.item.ItemStack;
import net.minecraft.block.RotatedPillarBlock;
import net.minecraft.block.BlockState;
import net.minecraftforge.common.BasicTrade;
import net.minecraftforge.common.ToolType;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.event.village.WandererTradesEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.player.PlayerSetSpawnEvent;

/**
 * Game events of Wilderness Bound.
 */
public final class WildernessBoundEvents {
    private WildernessBoundEvents() {
    }

    /** straw_bed_rule can_set_spawn = never (02 §5.4): vanilla 1.21.1 sets the spawn when the sleep starts. */
    @SubscribeEvent
    public static void onSetSpawn(PlayerSetSpawnEvent event) {
        if (event.isForced() || event.getNewSpawn() == null || !TwentySixConfig.get(TwentySixConfig.WB_ENABLE_STRAW_BED_RULES, true)) {
            return;
        }
        if (event.getEntity().level instanceof ServerWorld level) {
            ServerWorld spawnLevel = level;
            if (spawnLevel != null && spawnLevel.getBlockState(event.getNewSpawn()).getBlock() instanceof StrawBedBlock) {
                event.setCanceled(true);
            }
        }
    }

    /** Axe stripping of poplar logs and wood, axis kept (05 §4.3). */
    @SubscribeEvent
    public static void onToolModification(BlockEvent.BlockToolInteractEvent event) {
        if (event.getToolType() != ToolType.AXE) {
            return;
        }
        BlockState state = event.getState();
        BlockState stripped = null;
        if (state.is(WBBlocks.POPLAR_LOG.get())) {
            stripped = WBBlocks.STRIPPED_POPLAR_LOG.get().defaultBlockState();
        } else if (state.is(WBBlocks.POPLAR_WOOD.get())) {
            stripped = WBBlocks.STRIPPED_POPLAR_WOOD.get().defaultBlockState();
        }
        if (stripped != null) {
            event.setFinalState(stripped.setValue(RotatedPillarBlock.AXIS, state.getValue(RotatedPillarBlock.AXIS)));
        }
    }

    /**
     * Wandering Trader (05 §4.2): 26.4.1 "common" pool goes to the generic trades, "uncommon" to the rare ones.
     * The config is read when the trades are built (server start).
     */
    @SubscribeEvent
    public static void onWandererTrades(WandererTradesEvent event) {
        if (!WildernessBoundModule.enabled() || !TwentySixConfig.get(TwentySixConfig.WB_ENABLE_TRADE_CHANGES, true)) {
            return;
        }
        event.getGenericTrades().add(new BasicTrade(5, new ItemStack(WBBlocks.POPLAR_SAPLING.get()), 8, 1, 0.05F));
        event.getGenericTrades().add(new BasicTrade(1, new ItemStack(WBBlocks.SHELF_MUSHROOM.get(), 3), 12, 1, 0.05F));
        event.getRareTrades().add(new BasicTrade(1, new ItemStack(WBBlocks.POPLAR_LOG.get(), 8), 4, 1, 0.05F));
    }
}
