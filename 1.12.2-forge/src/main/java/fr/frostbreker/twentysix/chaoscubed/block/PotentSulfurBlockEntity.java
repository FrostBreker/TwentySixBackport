package fr.frostbreker.twentysix.chaoscubed.block;

import fr.frostbreker.twentysix.TwentySixMod;
import fr.frostbreker.twentysix.chaoscubed.init.CCParticles;
import fr.frostbreker.twentysix.chaoscubed.init.CCSounds;
import fr.frostbreker.twentysix.chaoscubed.init.CCTags;
import fr.frostbreker.twentysix.common.compat.C;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.MobEffects;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.PotionEffect;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ITickable;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.List;
import java.util.Random;
import javax.annotation.Nullable;

/** Gas, countdown and geyser of potent sulfur. */
public class PotentSulfurBlockEntity extends TileEntity implements ITickable {
    private static final int EFFECT_APPLICATION_FREQUENCY_TICKS = 10;
    private static final int EFFECT_DURATION_IN_TICKS = 80;
    public static final int PARTICLE_FREQUENCY_TICKS = 20;
    public static final int SOUND_FREQUENCY_TICKS = 40;
    private static final float GEYSER_BASE_LAUNCH_SPEED = 0.3F;
    private static final float GEYSER_LAUNCH_FORCE = 0.2F;
    public static final long GEYSER_SALT = -904011478L;
    public int waitingCountdown = -1;
    public long eruptionTick = -1L;

    private static boolean isAffected(Entity entity) {
        return entity.isEntityAlive() && !(entity instanceof EntityPlayer player && player.isSpectator());
    }

    /** Another state of the same block keeps the countdown. */
    @Override
    public boolean shouldRefresh(World level, BlockPos pos, IBlockState oldState, IBlockState newState) {
        return oldState.getBlock() != newState.getBlock();
    }

    @Override
    public void update() {
        World level = this.world;
        BlockPos pos = this.pos;
        IBlockState state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof PotentSulfurBlock)) {
            return;
        }
        if (this.eruptionTick == -1L) {
            this.eruptionTick = level.getTotalWorldTime();
        }
        boolean client = level.isRemote;
        switch (state.getValue(PotentSulfurBlock.STATE)) {
            case DRY -> {
            }
            case WET, DORMANT -> {
                if (client) {
                    clientNoxiousGasTick(level, pos);
                } else {
                    if (state.getValue(PotentSulfurBlock.STATE) == PotentSulfurState.DORMANT) {
                        this.serverCountdownTick(level, pos, state);
                    }
                    serverNauseaTick(level, pos);
                }
            }
            case ERUPTING -> {
                if (client) {
                    this.clientGeyserPlume(CCSounds.BLOCK_POTENT_SULFUR_GEYSER_ERUPTION_ACTIVE.get(), level, pos);
                }
                launchEntitiesTick(level, pos);
                if (!client) {
                    this.serverCountdownTick(level, pos, state);
                }
            }
            case CONTINUOUS -> {
                if (client) {
                    this.clientGeyserPlume(CCSounds.BLOCK_POTENT_SULFUR_GEYSER_CONTINUOUS_ERUPTION_ACTIVE.get(), level, pos);
                }
                launchEntitiesTick(level, pos);
            }
        }
    }

    private static void serverNauseaTick(World level, BlockPos pos) {
        if (level.getTotalWorldTime() % EFFECT_APPLICATION_FREQUENCY_TICKS != 0L) {
            return;
        }
        BlockPos source = findNoxiousGasSourceBlock(level, pos);
        if (source == null) {
            return;
        }
        for (EntityLivingBase living : getNearbyLivingEntities(level, source)) {
            if (canBeReachedByNoxiousGas(level, source, living.getPositionEyes(1.0F))) {
                living.addPotionEffect(new PotionEffect(MobEffects.NAUSEA, EFFECT_DURATION_IN_TICKS, 0, true, true));
            }
        }
    }

    private static void clientNoxiousGasTick(World level, BlockPos pos) {
        if (level.getTotalWorldTime() % PARTICLE_FREQUENCY_TICKS != 0L) {
            return;
        }
        BlockPos source = findNoxiousGasSourceBlock(level, pos);
        if (source != null) {
            Vec3d center = C.atCenterOf(source);
            C.addParticle(level, CCParticles.NOXIOUS_GAS_CLOUD, center.x, center.y, center.z, 0.0D, 0.0D, 0.0D);
        }
    }

    private void clientGeyserPlume(SoundEvent sound, World level, BlockPos pos) {
        BlockPos source = findNoxiousGasSourceBlock(level, pos);
        if (source == null) {
            return;
        }
        long eruptionTime = level.getTotalWorldTime() - this.eruptionTick;
        if (eruptionTime % PARTICLE_FREQUENCY_TICKS == 0L) {
            int waterBlocks = source.getY() - pos.getY() - 1;
            C.addParticle(level, CCParticles.GEYSER.with(waterBlocks), source.getX() + 0.5D, source.getY(), source.getZ() + 0.5D, 0.0D, 0.0D, 0.0D);
        }
        if (eruptionTime % SOUND_FREQUENCY_TICKS == 0L) {
            level.playSound(source.getX() + 0.5D, source.getY() + 0.5D, source.getZ() + 0.5D, sound, SoundCategory.BLOCKS, 1.0F, 1.0F, false);
        }
    }

    private void serverCountdownTick(World level, BlockPos pos, IBlockState state) {
        if (level.getTotalWorldTime() % 20L != 0L) {
            return;
        }
        BlockPos source = findNoxiousGasSourceBlock(level, pos);
        if (source == null) {
            return;
        }
        if (!PotentSulfurBlock.geysersEnabled()) {
            PotentSulfurBlock.setState(level, pos, state, state.withProperty(PotentSulfurBlock.STATE, PotentSulfurState.WET));
            return;
        }
        boolean dormant = state.getValue(PotentSulfurBlock.STATE) == PotentSulfurState.DORMANT;
        if (this.waitingCountdown <= 0) {
            int waterBlocks = source.getY() - pos.getY() - 1;
            Random random = geyserPositional(level, pos);
            if (dormant) {
                this.waitingCountdown = 10 * (waterBlocks - 1) + MathHelper.getInt(random, 15, 30);
            } else {
                random.nextInt();
                this.waitingCountdown = waterBlocks - 1 + MathHelper.getInt(random, 1, 2);
            }
        }
        if (this.waitingCountdown > 0) {
            --this.waitingCountdown;
        }
        if (this.waitingCountdown == 0) {
            PotentSulfurBlock.setState(level, pos, state,
                    state.withProperty(PotentSulfurBlock.STATE, dormant ? PotentSulfurState.ERUPTING : PotentSulfurState.DORMANT));
        }
    }

    private static void launchEntitiesTick(World level, BlockPos pos) {
        BlockPos source = findNoxiousGasSourceBlock(level, pos);
        if (source == null) {
            return;
        }
        int waterBlocks = source.getY() - pos.getY() - 1;
        int height = getUnobstructedBlockCount(level, pos.up(), waterBlocks);
        AxisAlignedBB box = new AxisAlignedBB(pos.up()).expand(0.0D, height - 1, 0.0D);
        for (Entity target : level.getEntitiesWithinAABB(Entity.class, box, PotentSulfurBlockEntity::isAffected)) {
            if (target.motionY > 0.0D) {
                target.fallDistance = 0.0F;
            }
            boolean simulated = target instanceof EntityPlayer ? TwentySixMod.proxy.isLocalPlayer(target) : !level.isRemote;
            if (!simulated || target instanceof EntityPlayer player && player.capabilities.isFlying) {
                continue;
            }
            if (!target.isRiding() && !CCTags.NOT_AFFECTED_BY_GEYSERS.contains(target)
                    && target.motionY < GEYSER_BASE_LAUNCH_SPEED + waterBlocks * 0.1D) {
                target.motionY += GEYSER_LAUNCH_FORCE;
            }
        }
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound tag) {
        tag.setInteger("countdown", this.waitingCountdown);
        return super.writeToNBT(tag);
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        if (tag.hasKey("countdown")) {
            this.waitingCountdown = tag.getInteger("countdown");
        }
    }

    public void resetCountdown() {
        this.waitingCountdown = -1;
    }

    private static List<EntityLivingBase> getNearbyLivingEntities(World level, BlockPos pos) {
        return level.getEntitiesWithinAABB(EntityLivingBase.class, new AxisAlignedBB(pos).grow(2.5D, 0.0D, 2.5D), PotentSulfurBlockEntity::isAffected);
    }

    public static Random geyserPositional(World level, BlockPos pos) {
        return new Random((level.getSeed() ^ GEYSER_SALT) + MathHelper.getPositionRandom(pos));
    }

    private static int getUnobstructedBlockCount(World level, BlockPos pos, int waterBlocks) {
        int maxHeight = 6 * waterBlocks;
        for (int i = 0; i < maxHeight; ++i) {
            if (!isGeyserPassableBlock(level, pos.up(i))) {
                return i;
            }
        }
        return maxHeight;
    }

    private static boolean isGeyserPassableBlock(World level, BlockPos pos) {
        return C.isPassable(level, pos) && !C.getFluidState(level, pos).isLava();
    }

    private static @Nullable BlockPos findNoxiousGasSourceBlock(World level, BlockPos origin) {
        int maxY = origin.getY() + PotentSulfurBlock.ALLOWED_WATER_BLOCKS_ABOVE + 1;
        for (BlockPos pos = origin.up(); pos.getY() <= maxY; pos = pos.up()) {
            if (!C.isWaterSource(level, pos)) {
                return isGeyserPassableBlock(level, pos) ? pos : null;
            }
        }
        return null;
    }

    public static boolean canBeReachedByNoxiousGas(World level, BlockPos source, Vec3d pos) {
        BlockPos blockPos = new BlockPos(pos);
        if (!isGeyserPassableBlock(level, blockPos) || pos.squareDistanceTo(C.atCenterOf(source)) > 9.0D) {
            return false;
        }
        Vec3d belowSource = C.atCenterOf(source.down());
        Vec3d belowPos = new Vec3d(pos.x, pos.y - 1.0D, pos.z);
        return C.isWaterSource(level, new BlockPos(belowPos)) && !C.isBlocked(level, belowSource, belowPos);
    }
}
