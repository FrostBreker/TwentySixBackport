package fr.frostbreker.twentysix.wildernessbound.block;

import fr.frostbreker.twentysix.common.block.PlantBlock;
import fr.frostbreker.twentysix.common.compat.Props;
import fr.frostbreker.twentysix.common.gen.GenFeatures;
import net.minecraft.block.IGrowable;
import net.minecraft.block.properties.PropertyInteger;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.event.terraingen.TerrainGen;

import java.util.Random;

/** Grows into one of the three poplars at random. */
public class PoplarSaplingBlock extends PlantBlock implements IGrowable {
    public static final PropertyInteger STAGE = PropertyInteger.create("stage", 0, 1);
    private static final String[] TREES = {"red_poplar", "orange_poplar", "yellow_poplar"};

    public PoplarSaplingBlock(Props props) {
        super(props, new AxisAlignedBB(0.1D, 0.0D, 0.1D, 0.9D, 0.8D, 0.9D));
        this.setDefaultState(this.blockState.getBaseState().withProperty(STAGE, 0));
    }

    @Override
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, STAGE);
    }

    @Override
    public IBlockState getStateFromMeta(int meta) {
        return this.getDefaultState().withProperty(STAGE, meta & 1);
    }

    @Override
    public int getMetaFromState(IBlockState state) {
        return state.getValue(STAGE);
    }

    @Override
    public void updateTick(World level, BlockPos pos, IBlockState state, Random random) {
        if (!level.isRemote) {
            super.updateTick(level, pos, state, random);
            if (level.isAreaLoaded(pos, 1) && level.getBlockState(pos).getBlock() == this && level.getLightFromNeighbors(pos.up()) >= 9
                    && random.nextInt(7) == 0) {
                this.grow(level, random, pos, state);
            }
        }
    }

    @Override
    public boolean canGrow(World level, BlockPos pos, IBlockState state, boolean client) {
        return true;
    }

    @Override
    public boolean canUseBonemeal(World level, Random random, BlockPos pos, IBlockState state) {
        return level.rand.nextFloat() < 0.45F;
    }

    @Override
    public void grow(World level, Random random, BlockPos pos, IBlockState state) {
        if (state.getValue(STAGE) == 0) {
            level.setBlockState(pos, state.withProperty(STAGE, 1), 4);
            return;
        }
        if (!TerrainGen.saplingGrowTree(level, random, pos)) {
            return;
        }
        level.setBlockState(pos, Blocks.AIR.getDefaultState(), 4);
        if (!GenFeatures.growTree("twentysix:" + TREES[random.nextInt(TREES.length)], level, random, pos)) {
            level.setBlockState(pos, state, 4);
        }
    }
}
