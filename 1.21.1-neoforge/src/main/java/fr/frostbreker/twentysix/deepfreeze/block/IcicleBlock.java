package fr.frostbreker.twentysix.deepfreeze.block;

import fr.frostbreker.twentysix.common.block.SpeleothemBlock;
import fr.frostbreker.twentysix.deepfreeze.init.ModSounds;
import fr.frostbreker.twentysix.deepfreeze.init.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.Fluid;
import org.jetbrains.annotations.Nullable;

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
    private static final List<Direction> ONLY_GROW_STALACTITES = List.of(Direction.DOWN);

    public IcicleBlock(BlockState blockToGrowOn, BlockBehaviour.Properties properties) {
        super(blockToGrowOn, properties);
        this.registerDefaultState(this.defaultBlockState().setValue(ATTACHED, false));
    }

    @Override
    public void fallOn(Level level, BlockState state, BlockPos pos, Entity entity, float fallDistance) {
        this.fallOnDamage(level, state, pos, entity, fallDistance);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(ATTACHED);
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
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
    protected boolean canGrow(LevelReader level, BlockPos pos) {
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
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (isFreeHangingStalactite(state) && random.nextFloat() <= DRIP_PROBABILITY_PER_ANIMATE_TICK) {
            this.spawnDripParticle(level, pos, state, pos.above(), null);
        }
    }

    @Override
    protected @Nullable ParticleOptions getDripParticle(Level level, @Nullable Fluid fluidAbove, BlockPos posAbove) {
        return new BlockParticleOption(ParticleTypes.FALLING_DUST, Blocks.SNOW.defaultBlockState());
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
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

    private boolean isStartPos(BlockState state, LevelReader level, BlockPos pos) {
        return isStalactiteStartPos(state, level, pos) || isStalagmiteStartPos(state, level, pos);
    }

    private boolean wouldMelt(LevelReader level, BlockPos pos) {
        return level.dimensionType().ultraWarm()
                || level.getBrightness(LightLayer.BLOCK, pos) > BREAKS_IF_ABOVE_LIGHT_LEVEL
                || level.getBlockState(pos.below()).is(ModTags.Blocks.MELTS_ICICLE_ABOVE)
                || level.getBlockState(pos.below(2)).is(ModTags.Blocks.MELTS_ICICLE_ABOVE);
    }
}
