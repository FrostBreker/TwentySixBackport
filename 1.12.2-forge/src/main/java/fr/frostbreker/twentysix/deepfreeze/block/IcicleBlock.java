package fr.frostbreker.twentysix.deepfreeze.block;

import fr.frostbreker.twentysix.common.block.SpeleothemBlock;
import fr.frostbreker.twentysix.common.compat.J8;
import fr.frostbreker.twentysix.common.compat.Props;
import fr.frostbreker.twentysix.deepfreeze.init.ModSounds;
import fr.frostbreker.twentysix.deepfreeze.init.ModTags;
import net.minecraft.block.Block;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.List;
import java.util.Random;

/** Icicles hang from ice, fall when they lose it and melt near light or heat. */
public class IcicleBlock extends SpeleothemBlock {
    /** Only for the model: the piece touches its ceiling or floor. */
    public static final PropertyBool ATTACHED = PropertyBool.create("attached");
    private static final int MAX_GROWING_LENGTH = 4;
    private static final int BREAKS_IF_ABOVE_LIGHT_LEVEL = 4;
    private static final float DRIP_PROBABILITY_PER_ANIMATE_TICK = 0.02F;
    private static final List<EnumFacing> ONLY_GROW_STALACTITES = J8.listOf(EnumFacing.DOWN);

    public IcicleBlock(IBlockState blockToGrowOn, Props props) {
        super(blockToGrowOn, props);
        this.setDefaultState(this.getDefaultState().withProperty(ATTACHED, false));
    }

    @Override
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, TIP_DIRECTION, THICKNESS, ATTACHED);
    }

    @Override
    public IBlockState getActualState(IBlockState state, IBlockAccess level, BlockPos pos) {
        return state.withProperty(ATTACHED, level.getBlockState(pos.offset(state.getValue(TIP_DIRECTION).getOpposite())).getBlock() != this);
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
    protected boolean canGrow(World level, BlockPos pos) {
        return super.canGrow(level, pos) && !this.wouldMelt(level, pos) && isStalactite(level.getBlockState(pos));
    }

    @Override
    protected boolean shouldMergeTips() {
        return false;
    }

    @Override
    protected List<EnumFacing> getNaturalGrowthDirections() {
        return ONLY_GROW_STALACTITES;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void randomDisplayTick(IBlockState state, World level, BlockPos pos, Random random) {
        if (isFreeHangingStalactite(state) && random.nextFloat() <= DRIP_PROBABILITY_PER_ANIMATE_TICK) {
            Vec3d offset = state.getOffset(level, pos);
            level.spawnParticle(EnumParticleTypes.FALLING_DUST, pos.getX() + 0.5D + offset.x, pos.getY() + 0.25D, pos.getZ() + 0.5D + offset.z,
                    0.0D, 0.0D, 0.0D, Block.getStateId(Blocks.SNOW.getDefaultState()));
        }
    }

    @Override
    public void randomTick(World level, BlockPos pos, IBlockState state, Random random) {
        if (!this.isStartPos(state, level, pos) && this.wouldMelt(level, pos)) {
            if (!isStalagmite(state) && (!isTip(state, true) || level.isAirBlock(pos.down()))) {
                spawnFallingStalactite(state, level, pos);
            } else {
                level.destroyBlock(pos, true);
            }
        } else {
            super.randomTick(level, pos, state, random);
        }
    }

    private boolean isStartPos(IBlockState state, World level, BlockPos pos) {
        return isStalactiteStartPos(state, level, pos) || isStalagmiteStartPos(state, level, pos);
    }

    private boolean wouldMelt(World level, BlockPos pos) {
        return level.provider.doesWaterVaporize()
                || level.getLightFor(EnumSkyBlock.BLOCK, pos) > BREAKS_IF_ABOVE_LIGHT_LEVEL
                || ModTags.Blocks.MELTS_ICICLE_ABOVE.contains(level.getBlockState(pos.down()))
                || ModTags.Blocks.MELTS_ICICLE_ABOVE.contains(level.getBlockState(pos.down(2)));
    }
}
