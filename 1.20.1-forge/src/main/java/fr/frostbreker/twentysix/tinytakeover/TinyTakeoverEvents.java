package fr.frostbreker.twentysix.tinytakeover;

import fr.frostbreker.twentysix.common.TwentySixConfig;
import fr.frostbreker.twentysix.common.entity.EntityDataUtil;
import fr.frostbreker.twentysix.common.sound.SoundRemapper;
import fr.frostbreker.twentysix.tinytakeover.init.TTRegistries;
import fr.frostbreker.twentysix.tinytakeover.init.TTSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.WrappedGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Fox;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.animal.PolarBear;
import net.minecraft.world.entity.animal.frog.Tadpole;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.animal.horse.SkeletonHorse;
import net.minecraft.world.entity.animal.horse.ZombieHorse;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.level.block.NoteBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.common.BasicItemListing;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.BabyEntitySpawnEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.level.NoteBlockEvent;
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
            if (!event.getLevel().isClientSide()) {
                if (AgeLock.onCooldown(target)) {
                    return;
                }
                AgeLock.toggle((Mob) target, event.getEntity(), stack);
            }
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.sidedSuccess(event.getLevel().isClientSide()));
            return;
        }
        // 02 §2.4: a locked baby does not eat (the food is not consumed).
        if (AgeLock.isLocked(target) && AgeLock.isBaby(target)) {
            boolean food = target instanceof Animal animal && !(target instanceof AbstractHorse) && animal.isFood(stack)
                    || target instanceof Tadpole && stack.is(net.minecraft.world.item.Items.SLIME_BALL);
            if (food) {
                event.setCanceled(true);
                event.setCancellationResult(InteractionResult.PASS);
                return;
            }
        }
        // 03 §3: the pig eats (26.x Pig.playEatingSound), when the feeding succeeds.
        if (target instanceof Pig pig && !event.getLevel().isClientSide() && pig.isFood(stack)) {
            boolean succeeds = pig.getAge() == 0 && pig.canFallInLove() || pig.isBaby() && !AgeLock.isLocked(pig);
            SoundEvent eat = SoundRemapper.pigEatSound(pig);
            if (succeeds && eat != null && !pig.isSilent()) {
                pig.level().playSound(null, pig.getX(), pig.getY(), pig.getZ(), eat, SoundSource.NEUTRAL, 1.0F, pig.getVoicePitch());
            }
        }
    }

    @SubscribeEvent
    public static void onEntityTick(LivingEvent.LivingTickEvent event) {
        if (event.getEntity() instanceof Mob mob && !mob.level().isClientSide()) {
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
            return List.of("classic", "mini", "big");
        } else if (type == EntityType.COW) {
            return List.of("classic", "moody");
        } else if (type == EntityType.CHICKEN) {
            return List.of("classic", "picky");
        } else if (type == EntityType.CAT) {
            return List.of("classic", "royal");
        }
        return null;
    }

    @SubscribeEvent
    public static void onJoinLevel(EntityJoinLevelEvent event) {
        Entity entity = event.getEntity();
        if (event.getLevel().isClientSide()) {
            return;
        }
        List<String> list = variants(entity.getType());
        if (list != null && !EntityDataUtil.has(entity, SoundRemapper.VARIANT_KEY)) {
            EntityDataUtil.setString(entity, SoundRemapper.VARIANT_KEY, list.get(entity.level().getRandom().nextInt(list.size())));
        }
        if (!AgeLock.behaviourChanges()) {
            return;
        }
        if (entity instanceof SkeletonHorse || entity instanceof ZombieHorse) {
            ((Mob) entity).goalSelector.removeAllGoals(goal -> goal instanceof PanicGoal);
        } else if (entity instanceof PolarBear bear) {
            WrappedGoal fox = null;
            for (WrappedGoal goal : bear.targetSelector.getAvailableGoals()) {
                if (goal.getPriority() == 4 && goal.getGoal().getClass() == NearestAttackableTargetGoal.class) {
                    fox = goal;
                }
            }
            if (fox != null) {
                bear.targetSelector.removeGoal(fox.getGoal());
                bear.targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(bear, Fox.class, 10, true, true, target -> !bear.isBaby()));
            }
        }
    }

    // ------------------------------------------------------------------ trumpet (03 §4)

    @SubscribeEvent
    public static void onNotePlay(NoteBlockEvent.Play event) {
        if (!TinyTakeoverModule.enabled() || !TwentySixConfig.get(TwentySixConfig.TT_ENABLE_TRUMPET, true)
                || event.getInstrument().worksAboveNoteBlock()) {
            return;
        }
        BlockPos pos = event.getPos();
        BlockState below = event.getLevel().getBlockState(pos.below());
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
        if (event.getLevel() instanceof ServerLevel level) {
            int note = event.getVanillaNoteId();
            level.playSound(null, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, TTSounds.get(sound), SoundSource.RECORDS,
                    3.0F, NoteBlock.getPitchFromNote(note));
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
            event.getGenericTrades().add(new BasicItemListing(2, new ItemStack(TTRegistries.GOLDEN_DANDELION_ITEM.get()), 12, 1, 0.05F));
        }
        if (TwentySixConfig.get(TwentySixConfig.TT_ENABLE_NAME_TAG_CHANGES, true)) {
            event.getGenericTrades().add(new BasicItemListing(1, new ItemStack(Items.NAME_TAG), 5, 1, 0.05F));
        }
    }

    @SubscribeEvent
    public static void onVillagerTrades(VillagerTradesEvent event) {
        if (event.getType() != VillagerProfession.LIBRARIAN || !TinyTakeoverModule.enabled()
                || !TwentySixConfig.get(TwentySixConfig.TT_ENABLE_NAME_TAG_CHANGES, true)) {
            return;
        }
        List<VillagerTrades.ItemListing> master = event.getTrades().get(5);
        if (master == null) {
            return;
        }
        master.removeIf(TinyTakeoverEvents::sellsNameTag);
        master.add(new BasicItemListing(3, new ItemStack(Items.YELLOW_CANDLE), 12, 30, 0.05F));
        master.add(new BasicItemListing(3, new ItemStack(Items.RED_CANDLE), 12, 30, 0.05F));
    }

    private static boolean sellsNameTag(VillagerTrades.ItemListing listing) {
        try {
            MerchantOffer offer = listing.getOffer(null, RandomSource.create(0L));
            return offer != null && offer.getResult().is(Items.NAME_TAG);
        } catch (RuntimeException e) {
            return false;
        }
    }
}
