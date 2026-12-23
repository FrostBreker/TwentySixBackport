package fr.frostbreker.twentysix.wildernessbound.block;

import fr.frostbreker.twentysix.common.block.ModBlock;
import fr.frostbreker.twentysix.common.compat.C;
import fr.frostbreker.twentysix.common.compat.Props;
import fr.frostbreker.twentysix.wildernessbound.init.WBSounds;
import net.minecraft.block.Block;
import net.minecraft.block.BlockHorizontal;
import net.minecraft.block.IGrowable;
import net.minecraft.block.properties.PropertyDirection;
import net.minecraft.block.properties.PropertyInteger;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.item.EntityTNTPrimed;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.Mirror;
import net.minecraft.util.Rotation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import java.util.List;
import java.util.Random;
import javax.annotation.Nullable;

/** The shelf mushroom: grows on the side of a block and bounces what falls on it. */
public class ShelfMushroomBlock extends ModBlock implements IGrowable, C.Survives {
    public static final PropertyDirection FACING = BlockHorizontal.FACING;
    public static final PropertyInteger AGE = PropertyInteger.create("age", 0, 1);
    private static final float BOUNCE_RESTITUTION = 0.75F;
    private static final float FALL_DISTANCE_REDUCTION = 0.5F;

    public ShelfMushroomBlock(Props props) {
        super(props);
        this.setDefaultState(this.blockState.getBaseState().withProperty(FACING, EnumFacing.NORTH).withProperty(AGE, 0));
    }

    @Override
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, FACING, AGE);
    }

    @Override
    public IBlockState getStateFromMeta(int meta) {
        return this.getDefaultState().withProperty(FACING, EnumFacing.byHorizontalIndex(meta & 3)).withProperty(AGE, meta >> 2 & 1);
    }

    @Override
    public int getMetaFromState(IBlockState state) {
        return state.getValue(FACING).getHorizontalIndex() | state.getValue(AGE) << 2;
    }

    @Override
    public IBlockState withRotation(IBlockState state, Rotation rotation) {
        return state.withProperty(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    public IBlockState withMirror(IBlockState state, Mirror mirror) {
        return state.withRotation(mirror.toRotation(state.getValue(FACING)));
    }

    private static double[] column(double sx, double sz, double y0, double y1, double dy, double dz) {
        return new double[]{8 - sx / 2, y0 + dy, 8 - sz / 2 + dz, 8 + sx / 2, y1 + dy, 8 + sz / 2 + dz};
    }

    private static AxisAlignedBB cap(int i, EnumFacing facing) {
        return rotated(column(10 + i * 4, 7 + i * 3, 1 + i, 3 + i * 2, 8 - i * 2, -(i * 1.5D - 4.5D)), facing);
    }

    private static AxisAlignedBB stem(int i, EnumFacing facing) {
        return rotated(column(6 + i * 2, 4 + i * 2, 0, 1 + i, 8 - i * 2, -(i - 6)), facing);
    }

    private static AxisAlignedBB rotated(double[] b, EnumFacing facing) {
        double x0 = b[0] / 16;
        double z0 = b[2] / 16;
        double x1 = b[3] / 16;
        double z1 = b[5] / 16;
        double y0 = b[1] / 16;
        double y1 = b[4] / 16;
        return switch (facing) {
            case EAST -> new AxisAlignedBB(1 - z1, y0, x0, 1 - z0, y1, x1);
            case SOUTH -> new AxisAlignedBB(1 - x1, y0, 1 - z1, 1 - x0, y1, 1 - z0);
            case WEST -> new AxisAlignedBB(z0, y0, 1 - x1, z1, y1, 1 - x0);
            default -> new AxisAlignedBB(x0, y0, z0, x1, y1, z1);
        };
    }

    @Override
    public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess level, BlockPos pos) {
        return cap(state.getValue(AGE), state.getValue(FACING)).union(stem(state.getValue(AGE), state.getValue(FACING)));
    }

    @Override
    public void addCollisionBoxToList(IBlockState state, World level, BlockPos pos, AxisAlignedBB entityBox, List<AxisAlignedBB> boxes,
                                      @Nullable Entity entity, boolean actual) {
        addCollisionBoxToList(pos, entityBox, boxes, cap(state.getValue(AGE), state.getValue(FACING)));
        addCollisionBoxToList(pos, entityBox, boxes, stem(state.getValue(AGE), state.getValue(FACING)));
    }

    @Override
    public boolean canSurvive(IBlockState state, World level, BlockPos pos) {
        return isSupport(level, pos, state.getValue(FACING));
    }

    private static boolean isSupport(World level, BlockPos pos, EnumFacing facing) {
        BlockPos support = pos.offset(facing.getOpposite());
        return C.isFaceSturdy(level.getBlockState(support), level, support, facing);
    }

    @Override
    public boolean canPlaceBlockAt(World level, BlockPos pos) {
        if (super.canPlaceBlockAt(level, pos)) {
            for (EnumFacing facing : EnumFacing.Plane.HORIZONTAL) {
                if (isSupport(level, pos, facing)) {
                    return true;
                }
            }
        }
        return false;
    }

    @Override
    public IBlockState getStateForPlacement(World level, BlockPos pos, EnumFacing face, float x, float y, float z, int meta, EntityLivingBase placer) {
        if (face.getAxis().isHorizontal() && isSupport(level, pos, face)) {
            return this.getDefaultState().withProperty(FACING, face);
        }
        EnumFacing first = placer.getHorizontalFacing().getOpposite();
        EnumFacing facing = first;
        for (int i = 0; i < 4 && !isSupport(level, pos, facing); i++) {
            facing = facing.rotateY();
        }
        return this.getDefaultState().withProperty(FACING, facing);
    }

    @Override
    public void neighborChanged(IBlockState state, World level, BlockPos pos, Block block, BlockPos from) {
        if (!level.isRemote && !this.canSurvive(state, level, pos)) {
            level.destroyBlock(pos, true);
        }
    }

    @Override
    public void onFallenUpon(World level, BlockPos pos, Entity entity, float fallDistance) {
        entity.fall(entity.isSneaking() ? fallDistance : fallDistance * FALL_DISTANCE_REDUCTION, 1.0F);
    }

    @Override
    public void onLanded(World level, Entity entity) {
        if (entity.isSneaking() || entity.motionY >= 0.0D) {
            super.onLanded(level, entity);
            return;
        }
        double speed = -entity.motionY;
        entity.motionY = speed * BOUNCE_RESTITUTION * (entity instanceof EntityLivingBase ? 1.0D : 0.8D);
        if (!level.isRemote && speed > 0.1D && !(entity instanceof EntityItem) && !(entity instanceof EntityTNTPrimed)) {
            level.playSound(null, entity.posX, entity.posY, entity.posZ, WBSounds.BLOCK_SHELF_MUSHROOM_BOUNCE.get(), SoundCategory.BLOCKS, 1.0F, 1.0F);
        }
    }

    @Override
    public int quantityDropped(IBlockState state, int fortune, Random random) {
        return state.getValue(AGE) == 1 ? 2 : 1;
    }

    @Override
    public boolean canGrow(World level, BlockPos pos, IBlockState state, boolean client) {
        return state.getValue(AGE) < 1;
    }

    @Override
    public boolean canUseBonemeal(World level, Random random, BlockPos pos, IBlockState state) {
        return true;
    }

    @Override
    public void grow(World level, Random random, BlockPos pos, IBlockState state) {
        level.setBlockState(pos, state.withProperty(AGE, 1), 2);
    }
}
