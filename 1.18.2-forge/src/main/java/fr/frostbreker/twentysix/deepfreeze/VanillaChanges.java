package fr.frostbreker.twentysix.deepfreeze;

import net.minecraft.world.phys.Vec3;
import com.google.common.collect.ImmutableList;
import fr.frostbreker.twentysix.TwentySixMod;
import fr.frostbreker.twentysix.common.TwentySixConfig;
import fr.frostbreker.twentysix.deepfreeze.init.ModBlocks;
import fr.frostbreker.twentysix.deepfreeze.init.ModItems;
import it.unimi.dsi.fastutil.doubles.DoubleDoubleImmutablePair;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Snowball;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.common.BasicItemListing;
import net.minecraftforge.event.LootTableLoadEvent;
import net.minecraftforge.event.entity.ProjectileImpactEvent;
import net.minecraftforge.event.village.WandererTradesEvent;

/**
 * Deep Freeze changes to vanilla content (06 §3, 04 §7–8): loot, wandering trader, snowball knockback.
 */
public final class VanillaChanges {
    private static final ResourceLocation IGLOO_CHEST = new ResourceLocation("chests/igloo_chest");
    private static final ResourceLocation ANCIENT_CITY = new ResourceLocation("chests/ancient_city");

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
                    .setRolls(ConstantValue.exactly(1.0F))
                    .when(LootItemRandomChanceCondition.randomChance(0.3F))
                    .add(LootItem.lootTableItem(ModItems.MUSIC_DISC_FLURRY.get()))
                    .build());
        } else if (ANCIENT_CITY.equals(event.getName()) && !table.pools.isEmpty()) {
            // 26.4 ancient_city: chiseled soulshale, weight 3, in the main pool (its only survival source).
            LootPool main = table.pools.get(0);
            main.entries = org.apache.commons.lang3.ArrayUtils.add(main.entries, LootItem.lootTableItem(ModBlocks.CHISELED_SOULSHALE.get()).setWeight(3).build());
        }
    }

    @SubscribeEvent
    public static void onWandererTrades(WandererTradesEvent event) {
        // 04 §7: 26.4 wandering_trader/common offers (xp 1, price multiplier 0.05, 5 uses).
        event.getGenericTrades().add(new BasicItemListing(2, new ItemStack(ModBlocks.ICE_CRYSTAL.get()), 5, 1, 0.05F));
        event.getGenericTrades().add(new BasicItemListing(1, new ItemStack(ModBlocks.ICICLE.get(), 2), 5, 1, 0.05F));
    }

    /**
     * 04 §8: 26.4 #knocks_back_players_even_with_zero_damage holds the snowball. 1.21.1 Player.hurt drops 0 damage
     * before the knockback, so the knockback of LivingEntity.hurt (0.4, against the projectile motion) is applied here.
     */
    @SubscribeEvent
    public static void onProjectileImpact(ProjectileImpactEvent event) {
        if (!(event.getProjectile() instanceof Snowball snowball) || snowball.level.isClientSide
                || !(event.getRayTraceResult() instanceof EntityHitResult hit) || !(hit.getEntity() instanceof Player player)
                || !TwentySixConfig.get(TwentySixConfig.DF_ENABLE_VANILLA_TWEAKS, true)) {
            return;
        }
        DamageSource source = net.minecraft.world.damagesource.DamageSource.thrown(snowball, snowball.getOwner());
        if (player.isInvulnerableTo(source) || player.isDamageSourceBlocked(source) || player.isDeadOrDying()) {
            return;
        }
        Vec3 direction = snowball.getDeltaMovement();
        player.knockback(0.4F, -direction.x, -direction.z);
        player.hurtMarked = true;
    }
}
