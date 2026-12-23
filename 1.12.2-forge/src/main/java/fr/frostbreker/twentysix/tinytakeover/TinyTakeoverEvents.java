package fr.frostbreker.twentysix.tinytakeover;

import fr.frostbreker.twentysix.common.TwentySixConfig;
import fr.frostbreker.twentysix.common.compat.C;
import fr.frostbreker.twentysix.common.entity.EntityDataUtil;
import fr.frostbreker.twentysix.common.sound.SoundRemapper;
import fr.frostbreker.twentysix.network.ModNetwork;
import fr.frostbreker.twentysix.tinytakeover.init.TTRegistries;
import fr.frostbreker.twentysix.tinytakeover.init.TTSounds;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.ai.EntityAIPanic;
import net.minecraft.entity.passive.AbstractHorse;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.passive.EntityPig;
import net.minecraft.entity.passive.EntitySkeletonHorse;
import net.minecraft.entity.passive.EntityZombieHorse;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldServer;
import net.minecraft.world.storage.loot.LootPool;
import net.minecraftforge.event.LootTableLoadEvent;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.entity.living.BabyEntitySpawnEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.world.NoteBlockEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.List;

public final class TinyTakeoverEvents {
    private static final ResourceLocation WOODLAND_MANSION = new ResourceLocation("chests/woodland_mansion");
    private TinyTakeoverEvents() {
    }

    // ------------------------------------------------------------------ golden dandelion

    @SubscribeEvent
    public static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        Entity target = event.getTarget();
        ItemStack stack = event.getItemStack();
        if (!TinyTakeoverModule.enabled()) {
            return;
        }
        if (AgeLock.enabled() && AgeLock.canUse(stack, target)) {
            if (!event.getWorld().isRemote && !AgeLock.onCooldown(target)) {
                AgeLock.toggle((EntityAgeable) target, event.getEntityPlayer(), stack);
            }
            event.setCanceled(true);
            event.setCancellationResult(EnumActionResult.SUCCESS);
            return;
        }
        // A locked baby does not eat (the food is not consumed).
        if (AgeLock.isLocked(target) && AgeLock.isBaby(target) && target instanceof EntityAnimal animal && !(target instanceof AbstractHorse)
                && animal.isBreedingItem(stack)) {
            event.setCanceled(true);
            event.setCancellationResult(EnumActionResult.PASS);
            return;
        }
        // The pig eats with a sound, when the feeding succeeds.
        if (target instanceof EntityPig pig && !pig.world.isRemote && pig.isBreedingItem(stack)) {
            boolean succeeds = pig.getGrowingAge() == 0 && !pig.isInLove() || pig.isChild();
            SoundEvent eat = SoundRemapper.pigEatSound(pig);
            if (succeeds && eat != null && !pig.isSilent()) {
                pig.world.playSound(null, pig.posX, pig.posY, pig.posZ, eat, SoundCategory.NEUTRAL, 1.0F,
                        (pig.getRNG().nextFloat() - pig.getRNG().nextFloat()) * 0.2F + (pig.isChild() ? 1.5F : 1.0F));
            }
        }
    }

    @SubscribeEvent
    public static void onEntityTick(LivingEvent.LivingUpdateEvent event) {
        if (event.getEntityLiving() instanceof EntityLiving mob && !mob.world.isRemote) {
            AgeLock.tick(mob);
        }
    }

    // ------------------------------------------------------------------ sound variants, mob behaviour

    @SubscribeEvent
    public static void onBabySpawn(BabyEntitySpawnEvent event) {
        if (event.getChild() != null && SoundRemapper.variants(event.getChild()) != null) {
            EntityDataUtil.setString(event.getChild(), SoundRemapper.VARIANT_KEY, "classic");
        }
    }

    @SubscribeEvent
    public static void onJoinLevel(EntityJoinWorldEvent event) {
        Entity entity = event.getEntity();
        if (event.getWorld().isRemote) {
            return;
        }
        List<String> list = SoundRemapper.variants(entity);
        if (list != null && !EntityDataUtil.has(entity, SoundRemapper.VARIANT_KEY)) {
            EntityDataUtil.setString(entity, SoundRemapper.VARIANT_KEY, list.get(entity.world.rand.nextInt(list.size())));
        }
        if (AgeLock.behaviourChanges() && (entity instanceof EntitySkeletonHorse || entity instanceof EntityZombieHorse)) {
            C.removeGoals(((EntityLiving) entity).tasks, goal -> goal instanceof EntityAIPanic);
        }
    }

    /** The client picks the sounds: it needs the variant, and the lock to refuse the food. */
    @SubscribeEvent
    public static void onStartTracking(PlayerEvent.StartTracking event) {
        if (!(event.getEntityPlayer() instanceof EntityPlayerMP player)) {
            return;
        }
        Entity entity = event.getTarget();
        List<String> list = SoundRemapper.variants(entity);
        if (list != null) {
            int index = list.indexOf(EntityDataUtil.getString(entity, SoundRemapper.VARIANT_KEY, "classic"));
            if (index > 0) {
                ModNetwork.sendValue(entity, SoundRemapper.VARIANT_KEY, index, player);
            }
        }
        if (AgeLock.isLocked(entity)) {
            ModNetwork.sendValue(entity, AgeLock.KEY, 1, player);
        }
    }

    // ------------------------------------------------------------------ trumpet

    @SubscribeEvent
    public static void onNotePlay(NoteBlockEvent.Play event) {
        if (!TinyTakeoverModule.enabled() || !TwentySixConfig.get(TwentySixConfig.TT_ENABLE_TRUMPET, true)) {
            return;
        }
        BlockPos pos = event.getPos();
        IBlockState below = event.getWorld().getBlockState(pos.down());
        String sound;
        if (C.is(below, TTRegistries.TRUMPET_UNAFFECTED)) {
            sound = "block.note_block.trumpet";
        } else if (C.is(below, TTRegistries.TRUMPET_EXPOSED)) {
            sound = "block.note_block.trumpet_exposed";
        } else if (C.is(below, TTRegistries.TRUMPET_WEATHERED)) {
            sound = "block.note_block.trumpet_weathered";
        } else if (C.is(below, TTRegistries.TRUMPET_OXIDIZED)) {
            sound = "block.note_block.trumpet_oxidized";
        } else {
            return;
        }
        event.setCanceled(true);
        // The canceled block event is not sent to clients: the server plays the sound and sends the note particle.
        if (event.getWorld() instanceof WorldServer level) {
            int note = event.getVanillaNoteId();
            level.playSound(null, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, TTSounds.get(sound), SoundCategory.RECORDS,
                    3.0F, (float) Math.pow(2.0, (note - 12) / 12.0));
            level.spawnParticle(EnumParticleTypes.NOTE, pos.getX() + 0.5, pos.getY() + 1.2, pos.getZ() + 0.5, 0, note / 24.0, 0.0, 0.0, 1.0);
        }
    }

    /** 26.1: no name tag in the chests of the woodland mansion. */
    @SubscribeEvent
    public static void onLootTableLoad(LootTableLoadEvent event) {
        if (!WOODLAND_MANSION.equals(event.getName()) || !TinyTakeoverModule.nameTagChanges()) {
            return;
        }
        for (String name : new String[]{"main", "pool0", "pool1", "pool2", "pool3"}) {
            LootPool pool = event.getTable().getPool(name);
            if (pool != null) {
                pool.removeEntry("minecraft:name_tag");
            }
        }
    }
}
