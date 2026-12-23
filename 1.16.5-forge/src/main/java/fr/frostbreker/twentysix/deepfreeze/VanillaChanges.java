package fr.frostbreker.twentysix.deepfreeze;

import net.minecraft.util.math.vector.Vector3d;
import com.google.common.collect.ImmutableList;
import fr.frostbreker.twentysix.TwentySixMod;
import fr.frostbreker.twentysix.common.TwentySixConfig;
import fr.frostbreker.twentysix.deepfreeze.init.ModBlocks;
import fr.frostbreker.twentysix.deepfreeze.init.ModItems;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.SnowballEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.loot.LootPool;
import net.minecraft.loot.LootTable;
import net.minecraft.loot.ItemLootEntry;
import net.minecraft.loot.LootEntry;
import net.minecraft.loot.conditions.RandomChance;
import net.minecraft.util.math.EntityRayTraceResult;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.common.BasicTrade;
import net.minecraftforge.event.LootTableLoadEvent;
import net.minecraftforge.event.entity.ProjectileImpactEvent;
import net.minecraftforge.event.village.WandererTradesEvent;

/**
 * Deep Freeze changes to vanilla content (06 §3, 04 §7–8): loot, wandering trader, snowball knockback.
 */
public final class VanillaChanges {
    private static final ResourceLocation IGLOO_CHEST = new ResourceLocation("chests/igloo_chest");

    private VanillaChanges() {
    }

    @SubscribeEvent
    public static void onLootTableLoad(LootTableLoadEvent event) {
        if (!TwentySixConfig.get(TwentySixConfig.DF_ENABLE_LOOT_CHANGES, true)) {
            return;
        }
        LootTable table = event.getTable();
        if (IGLOO_CHEST.equals(event.getName())) {
            // 26.4 igloo_chest: new pool, 1 roll, 30 %, Flurry.
            table.addPool(LootPool.lootPool().name(TwentySixMod.MOD_ID + ":flurry")
                    .setRolls(new net.minecraft.loot.RandomValueRange(1.0F))
                    .when(RandomChance.randomChance(0.3F))
                    .add(ItemLootEntry.lootTableItem(ModItems.MUSIC_DISC_FLURRY.get()))
                    .build());
        }
    }

    @SubscribeEvent
    public static void onWandererTrades(WandererTradesEvent event) {
        // 04 §7: 26.4 wandering_trader/common offers (xp 1, price multiplier 0.05, 5 uses).
        event.getGenericTrades().add(new BasicTrade(2, new ItemStack(ModBlocks.ICE_CRYSTAL.get()), 5, 1, 0.05F));
        event.getGenericTrades().add(new BasicTrade(1, new ItemStack(ModBlocks.ICICLE.get(), 2), 5, 1, 0.05F));
    }

    /**
     * 04 §8: 26.4 #knocks_back_players_even_with_zero_damage holds the snowball. 1.21.1 PlayerEntity.hurt drops 0 damage
     * before the knockback, so the knockback of LivingEntity.hurt (0.4, against the projectile motion) is applied here.
     */
    @SubscribeEvent
    public static void onProjectileImpact(ProjectileImpactEvent event) {
        if (!(event.getEntity() instanceof SnowballEntity snowball) || snowball.level.isClientSide
                || !(event.getRayTraceResult() instanceof EntityRayTraceResult hit) || !(hit.getEntity() instanceof PlayerEntity player)
                || !TwentySixConfig.get(TwentySixConfig.DF_ENABLE_VANILLA_TWEAKS, true)) {
            return;
        }
        DamageSource source = net.minecraft.util.DamageSource.thrown(snowball, snowball.getOwner());
        if (player.isInvulnerableTo(source) || player.isDamageSourceBlocked(source) || player.isDeadOrDying()) {
            return;
        }
        Vector3d direction = snowball.getDeltaMovement();
        player.knockback(0.4F, -direction.x, -direction.z);
        player.hurtMarked = true;
    }
}
