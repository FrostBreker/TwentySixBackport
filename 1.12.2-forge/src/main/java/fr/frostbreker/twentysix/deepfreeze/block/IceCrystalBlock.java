package fr.frostbreker.twentysix.deepfreeze.block;

import fr.frostbreker.twentysix.common.block.ModBlock;
import fr.frostbreker.twentysix.common.compat.C;
import fr.frostbreker.twentysix.common.compat.Props;
import net.minecraft.block.Block;
import net.minecraft.block.properties.PropertyDirection;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.Mirror;
import net.minecraft.util.Rotation;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.Random;

/** A shining crystal on any solid face. */
public class IceCrystalBlock extends ModBlock implements C.Survives {
    public static final PropertyDirection FACING = PropertyDirection.create("facing");
    private static final AxisAlignedBB UP = box(3, 0, 3, 13, 7, 13);
    private static final AxisAlignedBB DOWN = box(3, 9, 3, 13, 16, 13);
    private static final AxisAlignedBB NORTH = box(3, 3, 9, 13, 13, 16);
    private static final AxisAlignedBB SOUTH = box(3, 3, 0, 13, 13, 7);
    private static final AxisAlignedBB EAST = box(0, 3, 3, 7, 13, 13);
    private static final AxisAlignedBB WEST = box(9, 3, 3, 16, 13, 13);

    public IceCrystalBlock(Props props) {
        super(props);
        this.setDefaultState(this.blockState.getBaseState().withProperty(FACING, EnumFacing.UP));
    }

    private static AxisAlignedBB box(double x0, double y0, double z0, double x1, double y1, double z1) {
        return new AxisAlignedBB(x0 / 16, y0 / 16, z0 / 16, x1 / 16, y1 / 16, z1 / 16);
    }

    @Override
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, FACING);
    }

    @Override
    public IBlockState getStateFromMeta(int meta) {
        return this.getDefaultState().withProperty(FACING, EnumFacing.byIndex(meta));
    }

    @Override
    public int getMetaFromState(IBlockState state) {
        return state.getValue(FACING).getIndex();
    }

    @Override
    public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess level, BlockPos pos) {
        return switch (state.getValue(FACING)) {
            case NORTH -> NORTH;
            case SOUTH -> SOUTH;
            case EAST -> EAST;
            case WEST -> WEST;
            case DOWN -> DOWN;
            case UP -> UP;
        };
    }

    @Override
    public boolean canSurvive(IBlockState state, World level, BlockPos pos) {
        return isSupport(level, pos, state.getValue(FACING));
    }

    private static boolean isSupport(World level, BlockPos pos, EnumFacing direction) {
        BlockPos support = pos.offset(direction.getOpposite());
        return C.isFaceSturdy(level.getBlockState(support), level, support, direction);
    }

    @Override
    public boolean canPlaceBlockOnSide(World level, BlockPos pos, EnumFacing side) {
        return super.canPlaceBlockOnSide(level, pos, side) && isSupport(level, pos, side);
    }

    @Override
    public IBlockState getStateForPlacement(World level, BlockPos pos, EnumFacing face, float x, float y, float z, int meta, EntityLivingBase placer) {
        return this.getDefaultState().withProperty(FACING, face);
    }

    @Override
    public void neighborChanged(IBlockState state, World level, BlockPos pos, Block block, BlockPos from) {
        if (!level.isRemote && !this.canSurvive(state, level, pos)) {
            level.destroyBlock(pos, true);
        }
    }

    @Override
    public IBlockState withRotation(IBlockState state, Rotation rotation) {
        return state.withProperty(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    public IBlockState withMirror(IBlockState state, Mirror mirror) {
        return state.withRotation(mirror.toRotation(state.getValue(FACING)));
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void randomDisplayTick(IBlockState state, World level, BlockPos pos, Random random) {
        AmbientIceSounds.playAmbientIceCrystalSounds(level, pos, random);
    }
}
