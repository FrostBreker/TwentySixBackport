package fr.frostbreker.twentysix.deepfreeze;

import fr.frostbreker.twentysix.TwentySixMod;
import fr.frostbreker.twentysix.common.TwentySixConfig;
import fr.frostbreker.twentysix.common.compat.C;
import fr.frostbreker.twentysix.deepfreeze.entity.Frostbite;
import fr.frostbreker.twentysix.deepfreeze.entity.IceBall;
import fr.frostbreker.twentysix.deepfreeze.init.ModItems;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.projectile.EntitySnowball;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.storage.loot.LootEntry;
import net.minecraft.world.storage.loot.LootEntryItem;
import net.minecraft.world.storage.loot.LootPool;
import net.minecraft.world.storage.loot.RandomValueRange;
import net.minecraft.world.storage.loot.conditions.LootCondition;
import net.minecraft.world.storage.loot.conditions.RandomChance;
import net.minecraft.world.storage.loot.functions.LootFunction;
import net.minecraftforge.event.LootTableLoadEvent;
import net.minecraftforge.event.entity.ProjectileImpactEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/** Changes of 26.4 to vanilla content. */
public final class VanillaChanges {
    private static final ResourceLocation IGLOO_CHEST = new ResourceLocation("chests/igloo_chest");
    private static final ResourceLocation ICE_BALL_KILL = TwentySixMod.id("adventure/what_goes_around_comes_around");

    private VanillaChanges() {
    }

    /** 26.4 igloo_chest: new pool, 1 roll, 30 %, Flurry. */
    @SubscribeEvent
    public static void onLootTableLoad(LootTableLoadEvent event) {
        if (IGLOO_CHEST.equals(event.getName()) && TwentySixConfig.get(TwentySixConfig.DF_ENABLE_LOOT_CHANGES, true)) {
            event.getTable().addPool(new LootPool(new LootEntry[]{new LootEntryItem(ModItems.MUSIC_DISC_FLURRY.get(), 1, 0,
                    new LootFunction[0], new LootCondition[0], "twentysix:flurry")},
                    new LootCondition[]{new RandomChance(0.3F)}, new RandomValueRange(1.0F), new RandomValueRange(0.0F), "twentysix:flurry"));
        }
    }

    /** 26.4 #knocks_back_players_even_with_zero_damage holds the snowball: players ignore 0 damage here, so the push is applied. */
    @SubscribeEvent
    public static void onProjectileImpact(ProjectileImpactEvent.Throwable event) {
        if (!(event.getThrowable() instanceof EntitySnowball snowball) || snowball.world.isRemote
                || !(event.getRayTraceResult().entityHit instanceof EntityPlayer player)
                || !TwentySixConfig.get(TwentySixConfig.DF_ENABLE_VANILLA_TWEAKS, true)) {
            return;
        }
        if (!player.isEntityInvulnerable(DamageSource.causeThrownDamage(snowball, snowball.getThrower())) && !player.isActiveItemStackBlocking()
                && player.isEntityAlive()) {
            player.knockBack(snowball, 0.4F, -snowball.motionX, -snowball.motionZ);
            player.velocityChanged = true;
        }
    }

    /** Advancement: a frostbite killed by an ice ball. */
    @SubscribeEvent
    public static void onDeath(LivingDeathEvent event) {
        if (event.getEntityLiving() instanceof Frostbite && event.getSource().getImmediateSource() instanceof IceBall
                && event.getSource().getTrueSource() instanceof EntityPlayerMP player) {
            C.grant(player, ICE_BALL_KILL);
        }
    }
}
