package fr.frostbreker.twentysix.chaoscubed.block;

import fr.frostbreker.twentysix.common.compat.Compat;
import fr.frostbreker.twentysix.chaoscubed.init.CCBlockEntities;
import fr.frostbreker.twentysix.chaoscubed.init.CCParticles;
import fr.frostbreker.twentysix.chaoscubed.init.CCSounds;
import fr.frostbreker.twentysix.chaoscubed.init.CCTags;
import fr.frostbreker.twentysix.chaoscubed.particle.GeyserParticleOptions;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.Direction;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.world.server.ServerWorld;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundCategory;
import java.util.Random;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.entity.Entity;
import net.minecraft.util.EntityPredicates;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.RayTraceContext;
import net.minecraft.world.World;
import net.minecraft.block.Blocks;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.block.BlockState;
import net.minecraft.fluid.Fluids;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.shapes.ISelectionContext;
import fr.frostbreker.twentysix.common.compat.DeferredHolder;
import javax.annotation.Nullable;

import java.util.List;
import java.util.function.Predicate;

/**
 * Block entity of potent sulfur (port of PotentSulfurBlockEntity 26.4.1, 02 §3.3).
 * 26.x ISelectionContext.positionContext does not exist in 1.21.1: ISelectionContext.empty() is used.
 */
public class PotentSulfurBlockEntity extends TileEntity implements net.minecraft.tileentity.ITickableTileEntity {
    private static final int EFFECT_APPLICATION_FREQUENCY_TICKS = 10;
    private static final int EFFECT_DURATION_IN_TICKS = 80;
    public static final int PARTICLE_FREQUENCY_TICKS = 20;
    public static final int SOUND_FREQUENCY_TICKS = 40;
    private static final float GEYSER_BASE_LAUNCH_SPEED = 0.3F;
    private static final float GEYSER_LAUNCH_FORCE = 0.2F;
    public static final long GEYSER_SALT = -904011478L;
    private static final Predicate<Entity> EFFECT_PREDICATE = EntityPredicates.NO_SPECTATORS.and(EntityPredicates.ENTITY_STILL_ALIVE);

    public int waitingCountdown = -1;
    public long eruptionTick = -1L;

    public PotentSulfurBlockEntity() {
        super(CCBlockEntities.POTENT_SULFUR.get());
    }

    @Override
    public void tick() {
        World level = this.level;
        BlockPos pos = this.worldPosition;
        BlockState state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof PotentSulfurBlock)) {
            return;
        }
        boolean client = level.isClientSide;
        switch (state.getValue(PotentSulfurBlock.STATE)) {
            case DRY -> {
            }
            case WET, DORMANT -> {
                if (client) {
                    clientNoxiousGasTick(level, pos, state, this);
                } else {
                    if (state.getValue(PotentSulfurBlock.STATE) == PotentSulfurState.DORMANT) {
                        serverCountdownTick(level, pos, state, this);
                    }
                    serverNauseaTick(level, pos, state, this);
                }
            }
            case ERUPTING -> {
                if (client) {
                    clientGeyserPlume(CCSounds.BLOCK_POTENT_SULFUR_GEYSER_ERUPTION_ACTIVE.get(), level, pos, this);
                }
                launchEntitiesTick(level, pos, state, this);
                if (!client) {
                    serverCountdownTick(level, pos, state, this);
                }
            }
            case CONTINUOUS -> {
                if (client) {
                    clientGeyserPlume(CCSounds.BLOCK_POTENT_SULFUR_GEYSER_CONTINUOUS_ERUPTION_ACTIVE.get(), level, pos, this);
                }
                launchEntitiesTick(level, pos, state, this);
            }
        }
    }

    static void serverNauseaTick(World level, BlockPos pos, BlockState state, PotentSulfurBlockEntity entity) {
        if (level.getGameTime() % EFFECT_APPLICATION_FREQUENCY_TICKS != 0L) {
            return;
        }
        BlockPos source = findNoxiousGasSourceBlock(level, pos);
        if (source == null) {
            return;
        }
        for (LivingEntity living : getNearbyLivingEntities(level, source)) {
            if (canBeReachedByNoxiousGas(level, source, living.getEyePosition(1.0F))) {
                living.addEffect(new EffectInstance(Effects.CONFUSION, EFFECT_DURATION_IN_TICKS, 0, true, true));
            }
        }
    }

    static void clientNoxiousGasTick(World level, BlockPos pos, BlockState state, PotentSulfurBlockEntity entity) {
        if (level.getGameTime() % PARTICLE_FREQUENCY_TICKS != 0L) {
            return;
        }
        BlockPos source = findNoxiousGasSourceBlock(level, pos);
        if (source != null) {
            Vector3d center = Vector3d.atCenterOf(source);
            level.addParticle(CCParticles.NOXIOUS_GAS_CLOUD.get(), center.x, center.y, center.z, 0.0, 0.0, 0.0);
        }
    }

    private static void clientGeyserPlume(SoundEvent sound, World level, BlockPos pos, PotentSulfurBlockEntity entity) {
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
            level.playLocalSound(source.getX() + 0.5, source.getY() + 0.5, source.getZ() + 0.5, sound,
                    SoundCategory.BLOCKS, 1.0F, 1.0F, false);
        }
    }

    static void serverCountdownTick(World level, BlockPos pos, BlockState state, PotentSulfurBlockEntity entity) {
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
            Random random = geyserPositional((ServerWorld) level, pos);
            if (state.getValue(PotentSulfurBlock.STATE) == PotentSulfurState.DORMANT) {
                entity.waitingCountdown = 10 * (waterBlocks - 1) + net.minecraft.util.math.MathHelper.nextInt(random, 15, 30);
            } else {
                random.nextInt();
                entity.waitingCountdown = waterBlocks - 1 + net.minecraft.util.math.MathHelper.nextInt(random, 1, 2);
            }
        }
        if (entity.waitingCountdown > 0) {
            --entity.waitingCountdown;
        }
        if (entity.waitingCountdown == 0) {
            PotentSulfurState next = state.getValue(PotentSulfurBlock.STATE) == PotentSulfurState.DORMANT
                    ? PotentSulfurState.ERUPTING : PotentSulfurState.DORMANT;
            level.setBlockAndUpdate(pos, state.setValue(PotentSulfurBlock.STATE, next));
        }
    }

    /**
     * Pushes entities up. 26.x canSimulateMovement: the server moves every entity but players,
     * each client moves its own player only.
     */
    static void launchEntitiesTick(World level, BlockPos pos, BlockState state, PotentSulfurBlockEntity entity) {
        BlockPos source = findNoxiousGasSourceBlock(level, pos);
        if (source == null) {
            return;
        }
        int waterBlocks = source.getY() - pos.getY() - 1;
        int height = getUnobstructedBlockCount(level, pos.above(), waterBlocks);
        AxisAlignedBB box = new AxisAlignedBB(pos.above()).expandTowards(0.0, height - 1, 0.0);
        for (Entity target : level.getEntitiesOfClass(Entity.class, box, EFFECT_PREDICATE)) {
            Vector3d velocity = target.getDeltaMovement();
            if (velocity.y > 0.0) {
                target.fallDistance = 0.0F;
            }
            boolean simulated = target instanceof PlayerEntity player ? player.isLocalPlayer() : !level.isClientSide();
            if (!simulated || target instanceof PlayerEntity player && player.abilities.flying) {
                continue;
            }
            if (!target.isPassenger() && !target.getType().is(CCTags.NOT_AFFECTED_BY_GEYSERS)
                    && velocity.y < GEYSER_BASE_LAUNCH_SPEED + waterBlocks * 0.1) {
                target.setDeltaMovement(target.getDeltaMovement().add(new Vector3d(0.0, GEYSER_LAUNCH_FORCE, 0.0)));
            }
        }
    }

    @Override
    public CompoundNBT save(CompoundNBT tag) {
        tag.putInt("countdown", this.waitingCountdown);
        return super.save(tag);
    }

    @Override
    public void load(BlockState state, CompoundNBT tag) {
        super.load(state, tag);
        if (tag.contains("countdown")) {
            this.waitingCountdown = tag.getInt("countdown");
        }
    }

    @Override
    public void setLevelAndPosition(World level, BlockPos pos) {
        super.setLevelAndPosition(level, pos);
        if (this.eruptionTick == -1L) {
            this.eruptionTick = level.getGameTime();
        }
    }

    public void resetCountdown() {
        this.waitingCountdown = -1;
    }

    private static List<LivingEntity> getNearbyLivingEntities(World level, BlockPos pos) {
        return level.getEntitiesOfClass(LivingEntity.class, new AxisAlignedBB(pos).inflate(2.5, 0.0, 2.5), EFFECT_PREDICATE);
    }

    public static Random geyserPositional(ServerWorld level, BlockPos pos) {
        return new Random((level.getSeed() ^ GEYSER_SALT) + net.minecraft.util.math.MathHelper.getSeed(pos));
    }

    private static int getUnobstructedBlockCount(World level, BlockPos pos, int waterBlocks) {
        int maxHeight = 6 * waterBlocks;
        for (int i = 0; i < maxHeight; ++i) {
            BlockPos current = pos.above(i);
            if (!isGeyserPassableBlock(level.getBlockState(current), level, current)) {
                return i;
            }
        }
        return maxHeight;
    }

    private static boolean isGeyserPassableBlock(BlockState state, World level, BlockPos pos) {
        return state.isAir() || state.is(Blocks.WATER) || state.getCollisionShape(level, pos, ISelectionContext.empty()).isEmpty();
    }

    private static @Nullable BlockPos findNoxiousGasSourceBlock(World level, BlockPos origin) {
        int maxY = origin.getY() + PotentSulfurBlock.ALLOWED_WATER_BLOCKS_ABOVE + 1;
        BlockPos.Mutable pos = origin.above().mutable();
        while (pos.getY() <= maxY) {
            BlockState state = level.getBlockState(pos);
            boolean waterSource = Compat.isWaterSource(level.getFluidState(pos));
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

    public static boolean canBeReachedByNoxiousGas(World level, BlockPos source, Vector3d pos) {
        BlockPos blockPos = new BlockPos(pos);
        if (!isGeyserPassableBlock(level.getBlockState(blockPos), level, blockPos)) {
            return false;
        }
        if (pos.distanceToSqr(Vector3d.atCenterOf(source)) > 9.0) {
            return false;
        }
        Vector3d belowSource = Vector3d.atCenterOf(source.below());
        Vector3d belowPos = new Vector3d(pos.x, pos.y - 1.0, pos.z);
        return Compat.isWaterSource(level.getFluidState(new BlockPos(belowPos)))
                && !fr.frostbreker.twentysix.common.compat.Compat.isBlocked(level, belowSource, belowPos);
    }
}
