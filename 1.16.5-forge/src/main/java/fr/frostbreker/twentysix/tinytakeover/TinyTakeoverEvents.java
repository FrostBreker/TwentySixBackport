package fr.frostbreker.twentysix.tinytakeover;

import fr.frostbreker.twentysix.common.compat.Compat;
import fr.frostbreker.twentysix.common.compat.J8;
import fr.frostbreker.twentysix.common.TwentySixConfig;
import fr.frostbreker.twentysix.common.entity.EntityDataUtil;
import fr.frostbreker.twentysix.common.sound.SoundRemapper;
import fr.frostbreker.twentysix.tinytakeover.init.TTRegistries;
import fr.frostbreker.twentysix.tinytakeover.init.TTSounds;
import net.minecraft.util.math.BlockPos;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.world.server.ServerWorld;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundCategory;
import net.minecraft.tags.ItemTags;
import java.util.Random;
import net.minecraft.util.ActionResultType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.ai.goal.PanicGoal;
import net.minecraft.entity.ai.goal.PrioritizedGoal;
import net.minecraft.entity.ai.goal.NearestAttackableTargetGoal;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.passive.FoxEntity;
import net.minecraft.entity.passive.PigEntity;
import net.minecraft.entity.passive.PolarBearEntity;
import net.minecraft.entity.passive.horse.AbstractHorseEntity;
import net.minecraft.entity.passive.horse.SkeletonHorseEntity;
import net.minecraft.entity.passive.horse.ZombieHorseEntity;
import net.minecraft.entity.merchant.villager.VillagerProfession;
import net.minecraft.entity.merchant.villager.VillagerTrades;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.MerchantOffer;
import net.minecraft.block.NoteBlock;
import net.minecraft.block.BlockState;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.common.BasicTrade;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.entity.living.BabyEntitySpawnEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.world.NoteBlockEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.village.VillagerTradesEvent;
import net.minecraftforge.event.village.WandererTradesEvent;

import java.util.List;

/**
 * Game events of Tiny Takeover: golden dandelion (02), sound variants and trumpet (03), vanilla changes (05).
 */
public final class TinyTakeoverEvents {
    private TinyTakeoverEvents() {
    }

    // ------------------------------------------------------------------ golden dandelion (02 §3.1)

    @SubscribeEvent
    public static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        Entity target = event.getTarget();
        ItemStack stack = event.getItemStack();
        if (!TinyTakeoverModule.enabled()) {
            return;
        }
        if (AgeLock.enabled() && AgeLock.canUse(stack, target)) {
            if (!event.getWorld().isClientSide()) {
                if (AgeLock.onCooldown(target)) {
                    return;
                }
                AgeLock.toggle((MobEntity) target, event.getPlayer(), stack);
            }
            event.setCanceled(true);
            event.setCancellationResult(ActionResultType.sidedSuccess(event.getWorld().isClientSide()));
            return;
        }
        // 02 §2.4: a locked baby does not eat (the food is not consumed).
        if (AgeLock.isLocked(target) && AgeLock.isBaby(target)) {
            boolean food = target instanceof AnimalEntity animal && !(target instanceof AbstractHorseEntity) && animal.isFood(stack);
            if (food) {
                event.setCanceled(true);
                event.setCancellationResult(ActionResultType.PASS);
                return;
            }
        }
        // 03 §3: the pig eats (26.x PigEntity.playEatingSound), when the feeding succeeds.
        if (target instanceof PigEntity pig && !event.getWorld().isClientSide() && pig.isFood(stack)) {
            boolean succeeds = pig.getAge() == 0 && pig.canFallInLove() || pig.isBaby() && !AgeLock.isLocked(pig);
            SoundEvent eat = SoundRemapper.pigEatSound(pig);
            if (succeeds && eat != null && !pig.isSilent()) {
                pig.level.playSound(null, pig.getX(), pig.getY(), pig.getZ(), eat, SoundCategory.NEUTRAL, 1.0F, (pig.getRandom().nextFloat() - pig.getRandom().nextFloat()) * 0.2F + (pig.isBaby() ? 1.5F : 1.0F));
            }
        }
    }

    @SubscribeEvent
    public static void onEntityTick(LivingEvent.LivingUpdateEvent event) {
        if (event.getEntity() instanceof MobEntity mob && !mob.level.isClientSide()) {
            AgeLock.tickParticles(mob);
        }
    }

    // ------------------------------------------------------------------ sound variants (03 §1.4), mob behaviour (05 §4)

    @SubscribeEvent
    public static void onBabySpawn(BabyEntitySpawnEvent event) {
        if (event.getChild() != null && variants(event.getChild().getType()) != null) {
            EntityDataUtil.setString(event.getChild(), SoundRemapper.VARIANT_KEY, "classic");
        }
    }

    private static List<String> variants(EntityType<?> type) {
        if (type == EntityType.PIG) {
            return J8.listOf("classic", "mini", "big");
        } else if (type == EntityType.COW) {
            return J8.listOf("classic", "moody");
        } else if (type == EntityType.CHICKEN) {
            return J8.listOf("classic", "picky");
        } else if (type == EntityType.CAT) {
            return J8.listOf("classic", "royal");
        }
        return null;
    }

    @SubscribeEvent
    public static void onJoinLevel(EntityJoinWorldEvent event) {
        Entity entity = event.getEntity();
        if (event.getWorld().isClientSide()) {
            return;
        }
        List<String> list = variants(entity.getType());
        if (list != null && !EntityDataUtil.has(entity, SoundRemapper.VARIANT_KEY)) {
            EntityDataUtil.setString(entity, SoundRemapper.VARIANT_KEY, list.get(entity.level.getRandom().nextInt(list.size())));
        }
        if (!AgeLock.behaviourChanges()) {
            return;
        }
        if (entity instanceof SkeletonHorseEntity || entity instanceof ZombieHorseEntity) {
            fr.frostbreker.twentysix.common.compat.Compat.removeGoals(((MobEntity) entity).goalSelector, goal -> goal instanceof PanicGoal);
        } else if (entity instanceof PolarBearEntity bear) {
            PrioritizedGoal fox = null;
            for (PrioritizedGoal goal : bear.targetSelector.availableGoals) {
                if (goal.getPriority() == 4 && goal.getGoal().getClass() == NearestAttackableTargetGoal.class) {
                    fox = goal;
                }
            }
            if (fox != null) {
                bear.targetSelector.removeGoal(fox.getGoal());
                bear.targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(bear, FoxEntity.class, 10, true, true, target -> !bear.isBaby()));
            }
        }
    }

    // ------------------------------------------------------------------ trumpet (03 §4)

    @SubscribeEvent
    public static void onNotePlay(NoteBlockEvent.Play event) {
        if (!TinyTakeoverModule.enabled() || !TwentySixConfig.get(TwentySixConfig.TT_ENABLE_TRUMPET, true)) {
            return;
        }
        BlockPos pos = event.getPos();
        BlockState below = event.getWorld().getBlockState(pos.below());
        String sound;
        if (below.is(TTRegistries.TRUMPET_UNAFFECTED)) {
            sound = "block.note_block.trumpet";
        } else if (below.is(TTRegistries.TRUMPET_EXPOSED)) {
            sound = "block.note_block.trumpet_exposed";
        } else if (below.is(TTRegistries.TRUMPET_WEATHERED)) {
            sound = "block.note_block.trumpet_weathered";
        } else if (below.is(TTRegistries.TRUMPET_OXIDIZED)) {
            sound = "block.note_block.trumpet_oxidized";
        } else {
            return;
        }
        event.setCanceled(true);
        // The canceled block event is not sent to clients: the server plays the sound and sends the note particle.
        if (event.getWorld() instanceof ServerWorld level) {
            int note = event.getVanillaNoteId();
            level.playSound(null, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, TTSounds.get(sound), SoundCategory.RECORDS,
                    3.0F, (float) Math.pow(2.0, (note - 12) / 12.0));
            level.sendParticles(ParticleTypes.NOTE, pos.getX() + 0.5, pos.getY() + 1.2, pos.getZ() + 0.5, 0, note / 24.0, 0.0, 0.0, 1.0);
        }
    }

    // ------------------------------------------------------------------ trades (05 §2)

    @SubscribeEvent
    public static void onWandererTrades(WandererTradesEvent event) {
        if (!TinyTakeoverModule.enabled()) {
            return;
        }
        if (TwentySixConfig.get(TwentySixConfig.TT_ENABLE_GOLDEN_DANDELION, true)) {
            event.getGenericTrades().add(new BasicTrade(2, new ItemStack(TTRegistries.GOLDEN_DANDELION_ITEM.get()), 12, 1, 0.05F));
        }
        if (TwentySixConfig.get(TwentySixConfig.TT_ENABLE_NAME_TAG_CHANGES, true)) {
            event.getGenericTrades().add(new BasicTrade(1, new ItemStack(Items.NAME_TAG), 5, 1, 0.05F));
        }
    }

    @SubscribeEvent
    public static void onVillagerTrades(VillagerTradesEvent event) {
        if (event.getType() != VillagerProfession.LIBRARIAN || !TinyTakeoverModule.enabled()
                || !TwentySixConfig.get(TwentySixConfig.TT_ENABLE_NAME_TAG_CHANGES, true)) {
            return;
        }
        List<VillagerTrades.ITrade> master = event.getTrades().get(5);
        if (master == null) {
            return;
        }
        // The candles that replace the name tag only exist with the Caves and Cliffs backport.
        net.minecraft.item.Item yellow = Compat.optionalItem("cavesandcliffs:yellow_candle");
        net.minecraft.item.Item red = Compat.optionalItem("cavesandcliffs:red_candle");
        if (yellow == null || red == null) {
            return;
        }
        master.removeIf(TinyTakeoverEvents::sellsNameTag);
        master.add(new BasicTrade(3, new ItemStack(yellow), 12, 30, 0.05F));
        master.add(new BasicTrade(3, new ItemStack(red), 12, 30, 0.05F));
    }

    private static boolean sellsNameTag(VillagerTrades.ITrade listing) {
        try {
            MerchantOffer offer = listing.getOffer(null, new Random(0L));
            return offer != null && Compat.is(offer.getResult(), Items.NAME_TAG);
        } catch (RuntimeException e) {
            return false;
        }
    }
}
