package fr.frostbreker.twentysix.deepfreeze.block;

import com.mojang.serialization.Codec;
import fr.frostbreker.twentysix.deepfreeze.init.ModSounds;
import fr.frostbreker.twentysix.deepfreeze.init.ModTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.Direction;
import net.minecraft.particles.BlockParticleData;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.world.server.ServerWorld;
import net.minecraft.util.SoundCategory;
import net.minecraft.stats.Stats;
import java.util.Random;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.world.GameRules;
import net.minecraft.world.World;
import net.minecraft.block.Block;
import net.minecraft.block.IceBlock;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.BlockState;
import net.minecraft.state.StateContainer;
import net.minecraft.state.properties.BlockStateProperties;
import net.minecraft.state.IntegerProperty;
import javax.annotation.Nullable;

/**
 * Brittle ice (26.4): cracks when a living entity stands on it, breaks after the fourth crack
 * without drop and without water. It extends IceBlock so that lily pads can be placed on it,
 * like in 26.4 (#supports_lily_pad); everything that would turn it into water is overridden.
 */
public class BrittleIceBlock extends IceBlock {
    public static final IntegerProperty AGE = BlockStateProperties.AGE_3;
    public static final int MAX_AGE = 3;
    private static final int TICK_DELAY = 24;

    public BrittleIceBlock(AbstractBlock.Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(AGE, 0));
    }


    @Override
    protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> builder) {
        builder.add(AGE);
    }

    @Override
    public void stepOn(World level, BlockPos pos, Entity entity) {
        BlockState state = level.getBlockState(pos);
        if (level instanceof ServerWorld serverLevel
                && this.shouldEntityIncreaseCracking(entity, pos, serverLevel)
                && !serverLevel.getBlockTicks().hasScheduledTick(pos, this)) {
            if (this.slightlyMelt(state, serverLevel, pos)) {
                this.propagateMelting(serverLevel, pos);
            }
            // The scheduled tick does nothing: it only delays the next crack.
            serverLevel.getBlockTicks().scheduleTick(pos, this, TICK_DELAY);
        }
        super.stepOn(level, pos, entity);
    }

    protected boolean shouldEntityIncreaseCracking(Entity entity, BlockPos pos, ServerWorld level) {
        if (!(entity instanceof LivingEntity) || entity.getType().is(ModTags.EntityTypes.DOES_NOT_BREAK_BRITTLE_ICE)) {
            return false;
        }
        if (entity instanceof PlayerEntity player) {
            return !level.getServer().isUnderSpawnProtection(level, pos, player);
        }
        return level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING);
    }

    /** Neighbours of a block that just broke take one crack (no cascade). */
    protected void propagateMelting(ServerWorld level, BlockPos pos) {
        BlockPos.Mutable cursor = new BlockPos.Mutable();
        for (Direction direction : Direction.values()) {
            cursor.setWithOffset(pos, direction);
            BlockState neighbour = level.getBlockState(cursor);
            if (neighbour.is(this) && !this.slightlyMelt(neighbour, level, cursor)) {
                level.getBlockTicks().scheduleTick(cursor, this, TICK_DELAY);
            }
        }
    }

    /** Adds one crack; returns true when the block broke instead. */
    protected boolean slightlyMelt(BlockState state, ServerWorld level, BlockPos pos) {
        int age = state.getValue(AGE);
        if (age < MAX_AGE) {
            level.setBlock(pos, state.setValue(AGE, age + 1), 2);
            level.playSound(null, pos, ModSounds.BLOCK_BRITTLE_ICE_CRACK.get(), SoundCategory.BLOCKS, 1.0F, 1.0F);
            if (age == 0) {
                // 26.4 level event 2014 (does not exist in 1.21.1): block particles without the break sound.
                level.sendParticles(new BlockParticleData(ParticleTypes.BLOCK, state),
                        pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, 20, 0.25D, 0.25D, 0.25D, 0.0D);
            }
            return false;
        }
        this.melt(state, level, pos);
        return true;
    }

    @Override
    protected void melt(BlockState state, World level, BlockPos pos) {
        level.destroyBlock(pos, false);
    }

    @Override
    public void tick(BlockState state, ServerWorld level, BlockPos pos, Random random) {
        // Delay only (see stepOn).
    }

    @Override
    public void randomTick(BlockState state, ServerWorld level, BlockPos pos, Random random) {
        // Brittle ice never melts from light.
    }

    /** Block.playerDestroy: brittle ice never turns into water when broken. */
    @Override
    public void playerDestroy(World level, PlayerEntity player, BlockPos pos, BlockState state, @Nullable TileEntity blockEntity, ItemStack tool) {
        player.awardStat(Stats.BLOCK_MINED.get(this));
        player.causeFoodExhaustion(0.005F);
        dropResources(state, level, pos, blockEntity, player, tool);
    }

    @Override
    public void animateTick(BlockState state, World level, BlockPos pos, Random random) {
        AmbientIceSounds.playAmbientIceSounds(level, pos, random);
    }

    @Override
    public boolean skipRendering(BlockState state, BlockState neighbour, Direction direction) {
        return neighbour.is(ModTags.Blocks.FACE_OCCLUDING_ICE_BLOCKS) || super.skipRendering(state, neighbour, direction);
    }
}
