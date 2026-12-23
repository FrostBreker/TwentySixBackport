package fr.frostbreker.twentysix.deepfreeze.block;

import fr.frostbreker.twentysix.common.compat.J8;
import fr.frostbreker.twentysix.common.block.SpeleothemBlock;
import fr.frostbreker.twentysix.deepfreeze.init.ModSounds;
import fr.frostbreker.twentysix.deepfreeze.init.ModTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.Direction;
import net.minecraft.particles.BlockParticleData;
import net.minecraft.particles.IParticleData;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.world.server.ServerWorld;
import net.minecraft.util.SoundEvent;
import java.util.Random;
import net.minecraft.entity.Entity;
import net.minecraft.item.BlockItemUseContext;
import net.minecraft.world.World;
import net.minecraft.world.IWorldReader;
import net.minecraft.world.LightType;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.BlockState;
import net.minecraft.state.StateContainer;
import net.minecraft.state.properties.BlockStateProperties;
import net.minecraft.state.BooleanProperty;
import net.minecraft.fluid.Fluid;
import javax.annotation.Nullable;

import java.util.List;

/**
 * Icicle (26.4): a speleothem that grows down from packed ice (at most 4 blocks), never merges
 * tips, melts above light 4 or magma, and drips snow dust. "attached" marks the base block.
 */
public class IcicleBlock extends SpeleothemBlock {
    public static final BooleanProperty ATTACHED = BlockStateProperties.ATTACHED;
    private static final int MAX_GROWING_LENGTH = 4;
    private static final int BREAKS_IF_ABOVE_LIGHT_LEVEL = 4;
    private static final float DRIP_PROBABILITY_PER_ANIMATE_TICK = 0.02F;
    private static final List<Direction> ONLY_GROW_STALACTITES = J8.listOf(Direction.DOWN);

    public IcicleBlock(BlockState blockToGrowOn, AbstractBlock.Properties properties) {
        super(blockToGrowOn, properties);
        this.registerDefaultState(this.defaultBlockState().setValue(ATTACHED, false));
    }

    @Override
    public void fallOn(World level, BlockPos pos, Entity entity, float fallDistance) {
        BlockState state = level.getBlockState(pos);
        this.fallOnDamage(level, state, pos, entity, fallDistance);
    }

    @Override
    protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(ATTACHED);
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockItemUseContext context) {
        BlockState state = super.getStateForPlacement(context);
        if (state == null) {
            return null;
        }
        boolean attached = isStalactiteStartPos(state, context.getLevel(), context.getClickedPos())
                || isStalagmiteStartPos(state, context.getLevel(), context.getClickedPos());
        return state.setValue(ATTACHED, attached);
    }

    @Override
    protected SoundEvent getStalactiteLandingSound() {
        return ModSounds.BLOCK_ICICLE_LAND.get();
    }

    @Override
    protected int getMaxGrowthLength() {
        return MAX_GROWING_LENGTH;
    }

    @Override
    protected boolean canGrow(IWorldReader level, BlockPos pos) {
        return super.canGrow(level, pos) && !this.wouldMelt(level, pos) && isStalactite(level.getBlockState(pos));
    }

    @Override
    protected boolean shouldMergeTips() {
        return false;
    }

    @Override
    protected List<Direction> getNaturalGrowthDirections() {
        return ONLY_GROW_STALACTITES;
    }

    @Override
    public void animateTick(BlockState state, World level, BlockPos pos, Random random) {
        if (isFreeHangingStalactite(state) && random.nextFloat() <= DRIP_PROBABILITY_PER_ANIMATE_TICK) {
            this.spawnDripParticle(level, pos, state, pos.above(), null);
        }
    }

    @Override
    protected @Nullable IParticleData getDripParticle(World level, @Nullable Fluid fluidAbove, BlockPos posAbove) {
        return new BlockParticleData(ParticleTypes.FALLING_DUST, Blocks.SNOW.defaultBlockState());
    }

    @Override
    public void randomTick(BlockState state, ServerWorld level, BlockPos pos, Random random) {
        if (!this.isStartPos(state, level, pos) && this.wouldMelt(level, pos)) {
            if (!isStalagmite(state) && (!isTip(state, true) || level.getBlockState(pos.below()).isAir())) {
                spawnFallingStalactite(state, level, pos);
            } else {
                level.destroyBlock(pos, true);
            }
        } else {
            super.randomTick(state, level, pos, random);
        }
    }

    private boolean isStartPos(BlockState state, IWorldReader level, BlockPos pos) {
        return isStalactiteStartPos(state, level, pos) || isStalagmiteStartPos(state, level, pos);
    }

    private boolean wouldMelt(IWorldReader level, BlockPos pos) {
        return level.dimensionType().ultraWarm()
                || level.getBrightness(LightType.BLOCK, pos) > BREAKS_IF_ABOVE_LIGHT_LEVEL
                || level.getBlockState(pos.below()).is(ModTags.Blocks.MELTS_ICICLE_ABOVE)
                || level.getBlockState(pos.below(2)).is(ModTags.Blocks.MELTS_ICICLE_ABOVE);
    }
}
