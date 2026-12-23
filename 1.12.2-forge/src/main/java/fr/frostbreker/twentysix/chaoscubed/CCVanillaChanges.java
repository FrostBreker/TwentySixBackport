package fr.frostbreker.twentysix.chaoscubed;

import fr.frostbreker.twentysix.chaoscubed.init.CCItems;
import fr.frostbreker.twentysix.common.TwentySixConfig;
import fr.frostbreker.twentysix.common.worldgen.CaveGeneration;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.storage.loot.LootContext;
import net.minecraft.world.storage.loot.LootEntryItem;
import net.minecraft.world.storage.loot.LootPool;
import net.minecraft.world.storage.loot.conditions.LootCondition;
import net.minecraft.world.storage.loot.functions.LootFunction;
import net.minecraftforge.event.LootTableLoadEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.Random;

/** Changes of 26.2 to vanilla content. */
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
        LootPool pool = event.getTable().getPool("pool2");
        if (pool != null) {
            pool.addEntry(new LootEntryItem(CCItems.MUSIC_DISC_BOUNCE.get(), 10, 0, new LootFunction[0],
                    new LootCondition[]{CCVanillaChanges::isInSulfurCaves}, "twentysix:bounce"));
        }
    }

    /** The loot context has no position in this version: the place of the player that opens the chest is used. */
    private static boolean isInSulfurCaves(Random random, LootContext context) {
        Entity player = context.getKillerPlayer();
        return player != null && CaveGeneration.isSulfur(player.world, player.world.getSeed(), new BlockPos(player));
    }
}
