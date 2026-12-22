package fr.frostbreker.twentysix.chaoscubed.block;

import fr.frostbreker.twentysix.chaoscubed.init.CCBlockEntities;
import fr.frostbreker.twentysix.chaoscubed.init.CCParticles;
import fr.frostbreker.twentysix.chaoscubed.init.CCTags;
import fr.frostbreker.twentysix.chaoscubed.particle.GeyserParticleOptions;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.levelgen.XoroshiroRandomSource;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Predicate;

/**
 * Block entity of potent sulfur (port of PotentSulfurBlockEntity 26.4.1, 02 §3.3).
 * 26.x CollisionContext.positionContext does not exist in 1.21.1: CollisionContext.empty() is used.
 */
public class PotentSulfurBlockEntity extends BlockEntity {
    private static final int EFFECT_APPLICATION_FREQUENCY_TICKS = 10;
    private static final int EFFECT_DURATION_IN_TICKS = 80;
    public static final int PARTICLE_FREQUENCY_TICKS = 20;
    public static final int SOUND_FREQUENCY_TICKS = 40;
    private static final float GEYSER_BASE_LAUNCH_SPEED = 0.3F;
    private static final float GEYSER_LAUNCH_FORCE = 0.2F;
    public static final long GEYSER_SALT = -904011478L;
    private static final Predicate<Entity> EFFECT_PREDICATE = EntitySelector.NO_SPECTATORS.and(EntitySelector.ENTITY_STILL_ALIVE);

    public int waitingCountdown = -1;
    public long eruptionTick = -1L;

    public PotentSulfurBlockEntity(BlockPos pos, BlockState state) {
        super(CCBlockEntities.POTENT_SULFUR.get(), pos, state);
    }

    static BlockEntityTicker<PotentSulfurBlockEntity> then(BlockEntityTicker<PotentSulfurBlockEntity> first,
                                                           BlockEntityTicker<PotentSulfurBlockEntity> second) {
        return (level, pos, state, entity) -> {
            first.tick(level, pos, state, entity);
            second.tick(level, pos, state, entity);
        };
    }

    static void serverNauseaTick(Level level, BlockPos pos, BlockState state, PotentSulfurBlockEntity entity) {
        if (level.getGameTime() % EFFECT_APPLICATION_FREQUENCY_TICKS != 0L) {
            return;
        }
        BlockPos source = findNoxiousGasSourceBlock(level, pos);
        if (source == null) {
            return;
        }
        for (LivingEntity living : getNearbyLivingEntities(level, source)) {
            if (canBeReachedByNoxiousGas(level, source, living.getEyePosition())) {
                living.addEffect(new MobEffectInstance(MobEffects.CONFUSION, EFFECT_DURATION_IN_TICKS, 0, true, true));
            }
        }
    }

    static void clientNoxiousGasTick(Level level, BlockPos pos, BlockState state, PotentSulfurBlockEntity entity) {
        if (level.getGameTime() % PARTICLE_FREQUENCY_TICKS != 0L) {
            return;
        }
        BlockPos source = findNoxiousGasSourceBlock(level, pos);
        if (source != null) {
            Vec3 center = Vec3.atCenterOf(source);
            level.addParticle(CCParticles.NOXIOUS_GAS_CLOUD.get(), center.x, center.y, center.z, 0.0, 0.0, 0.0);
        }
    }

    static BlockEntityTicker<PotentSulfurBlockEntity> clientGeyserPlume(DeferredHolder<SoundEvent, SoundEvent> sound) {
        return (level, pos, state, entity) -> {
            BlockPos source = findNoxiousGasSourceBlock(level, pos);
            if (source == null) {
                return;
            }
            long eruptionTime = level.getGameTime() - entity.eruptionTick;
            if (eruptionTime % PARTICLE_FREQUENCY_TICKS == 0L) {
                int waterBlocks = source.getY() - pos.getY() - 1;
                level.addParticle(new GeyserParticleOptions(CCParticles.GEYSER.get(), waterBlocks),
                        source.getX() + 0.5, source.getY(), source.getZ() + 0.5, 0.0, 0.0, 0.0);
            }
            if (eruptionTime % SOUND_FREQUENCY_TICKS == 0L) {
                level.playLocalSound(source.getX() + 0.5, source.getY() + 0.5, source.getZ() + 0.5, sound.get(),
                        SoundSource.BLOCKS, 1.0F, 1.0F, false);
            }
        };
    }

    static void serverCountdownTick(Level level, BlockPos pos, BlockState state, PotentSulfurBlockEntity entity) {
        if (level.getGameTime() % 20L != 0L) {
            return;
        }
        BlockPos source = findNoxiousGasSourceBlock(level, pos);
        if (source == null) {
            return;
        }
        if (!PotentSulfurBlock.geysersEnabled()) {
            level.setBlockAndUpdate(pos, state.setValue(PotentSulfurBlock.STATE, PotentSulfurState.WET));
            return;
        }
        if (entity.waitingCountdown <= 0) {
            int waterBlocks = source.getY() - pos.getY() - 1;
            RandomSource random = geyserPositional((ServerLevel) level, pos);
            if (state.getValue(PotentSulfurBlock.STATE) == PotentSulfurState.DORMANT) {
                entity.waitingCountdown = 10 * (waterBlocks - 1) + random.nextIntBetweenInclusive(15, 30);
            } else {
                random.nextInt();
                entity.waitingCountdown = waterBlocks - 1 + random.nextIntBetweenInclusive(1, 2);
            }
        }
        if (entity.waitingCountdown > 0) {
            --entity.waitingCountdown;
        }
        if (entity.waitingCountdown == 0) {
            PotentSulfurState next = state.getValue(PotentSulfurBlock.STATE) == PotentSulfurState.DORMANT
                    ? PotentSulfurState.ERUPTING : PotentSulfurState.DORMANT;
            level.setBlockAndUpdate(pos, state.setValue(PotentSulfurBlock.STATE, next));
            if (next == PotentSulfurState.DORMANT) {
                level.gameEvent(GameEvent.BLOCK_DEACTIVATE, pos, GameEvent.Context.of(state));
            }
        }
    }

    /**
     * Pushes entities up. 26.x canSimulateMovement: the server moves every entity but players,
     * each client moves its own player only.
     */
    static void launchEntitiesTick(Level level, BlockPos pos, BlockState state, PotentSulfurBlockEntity entity) {
        BlockPos source = findNoxiousGasSourceBlock(level, pos);
        if (source == null) {
            return;
        }
        int waterBlocks = source.getY() - pos.getY() - 1;
        int height = getUnobstructedBlockCount(level, pos.above(), waterBlocks);
        AABB box = new AABB(pos.above()).expandTowards(0.0, height - 1, 0.0);
        for (Entity target : level.getEntitiesOfClass(Entity.class, box, EFFECT_PREDICATE)) {
            Vec3 velocity = target.getDeltaMovement();
            if (velocity.y > 0.0) {
                target.resetFallDistance();
            }
            boolean simulated = target instanceof Player player ? player.isLocalPlayer() : !level.isClientSide();
            if (!simulated || target instanceof Player player && player.getAbilities().flying) {
                continue;
            }
            if (!target.isPassenger() && !target.getType().is(CCTags.NOT_AFFECTED_BY_GEYSERS)
                    && velocity.y < GEYSER_BASE_LAUNCH_SPEED + waterBlocks * 0.1) {
                target.addDeltaMovement(new Vec3(0.0, GEYSER_LAUNCH_FORCE, 0.0));
            }
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("countdown", this.waitingCountdown);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("countdown")) {
            this.waitingCountdown = tag.getInt("countdown");
        }
    }

    @Override
    public void setLevel(Level level) {
        super.setLevel(level);
        if (this.eruptionTick == -1L) {
            this.eruptionTick = level.getGameTime();
        }
    }

    public void resetCountdown() {
        this.waitingCountdown = -1;
    }

    private static List<LivingEntity> getNearbyLivingEntities(Level level, BlockPos pos) {
        return level.getEntitiesOfClass(LivingEntity.class, new AABB(pos).inflate(2.5, 0.0, 2.5), EFFECT_PREDICATE);
    }

    public static RandomSource geyserPositional(ServerLevel level, BlockPos pos) {
        return new XoroshiroRandomSource(level.getSeed() ^ GEYSER_SALT).forkPositional().at(pos);
    }

    private static int getUnobstructedBlockCount(Level level, BlockPos pos, int waterBlocks) {
        int maxHeight = 6 * waterBlocks;
        for (int i = 0; i < maxHeight; ++i) {
            BlockPos current = pos.above(i);
            if (!isGeyserPassableBlock(level.getBlockState(current), level, current)) {
                return i;
            }
        }
        return maxHeight;
    }

    private static boolean isGeyserPassableBlock(BlockState state, Level level, BlockPos pos) {
        return state.isAir() || state.is(Blocks.WATER) || state.getCollisionShape(level, pos, CollisionContext.empty()).isEmpty();
    }

    private static @Nullable BlockPos findNoxiousGasSourceBlock(Level level, BlockPos origin) {
        int maxY = origin.getY() + PotentSulfurBlock.ALLOWED_WATER_BLOCKS_ABOVE + 1;
        BlockPos.MutableBlockPos pos = origin.above().mutable();
        while (pos.getY() <= maxY) {
            BlockState state = level.getBlockState(pos);
            boolean waterSource = level.getFluidState(pos).isSourceOfType(Fluids.WATER);
            if (waterSource && (state.is(Blocks.WATER) || isGeyserPassableBlock(state, level, pos))) {
                pos.move(Direction.UP);
                continue;
            }
            if (state.isAir() || isGeyserPassableBlock(state, level, pos)) {
                return pos.immutable();
            }
            return null;
        }
        return null;
    }

    public static boolean canBeReachedByNoxiousGas(Level level, BlockPos source, Vec3 pos) {
        BlockPos blockPos = BlockPos.containing(pos);
        if (!isGeyserPassableBlock(level.getBlockState(blockPos), level, blockPos)) {
            return false;
        }
        if (pos.distanceToSqr(Vec3.atCenterOf(source)) > 9.0) {
            return false;
        }
        Vec3 belowSource = Vec3.atCenterOf(source.below());
        Vec3 belowPos = new Vec3(pos.x, pos.y - 1.0, pos.z);
        return level.getFluidState(BlockPos.containing(belowPos)).isSourceOfType(Fluids.WATER)
                && level.clip(new ClipContext(belowSource, belowPos, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE,
                CollisionContext.empty())).getType() != HitResult.Type.BLOCK;
    }
}
