package fr.frostbreker.twentysix.wildernessbound.block;

import fr.frostbreker.twentysix.wildernessbound.init.WBItems;
import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.BlockHorizontal;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.properties.PropertyDirection;
import net.minecraft.block.properties.PropertyInteger;
import net.minecraft.block.state.BlockFaceShape;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntitySign;
import net.minecraft.util.EnumBlockRenderType;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.Mirror;
import net.minecraft.util.Rotation;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;
import java.util.Map;
import java.util.Random;

/** The hanging signs of poplar. The renderer of the block entity draws them. */
public abstract class PoplarHangingSignBlock extends BlockContainer {
    private static final AxisAlignedBB BOARD_NORTH_SOUTH = new AxisAlignedBB(0.0625D, 0.0D, 0.4375D, 0.9375D, 0.625D, 0.5625D);
    private static final AxisAlignedBB BOARD_EAST_WEST = new AxisAlignedBB(0.4375D, 0.0D, 0.0625D, 0.5625D, 0.625D, 0.9375D);

    protected PoplarHangingSignBlock() {
        super(Material.WOOD);
        this.setHardness(1.0F);
        this.setSoundType(SoundType.WOOD);
        this.disableStats();
    }

    /** Those of the other mods too: they all have the names of the later versions. */
    public static boolean isHangingSign(Block block) {
        return block.getRegistryName() != null && block.getRegistryName().getPath().endsWith("_hanging_sign");
    }

    /** Whether another sign can hang from this side. */
    protected abstract boolean isPlaceForNext(IBlockState state, EnumFacing side);

    @Override
    public TileEntity createNewTileEntity(World level, int meta) {
        return new Tile();
    }

    @Override
    public boolean isOpaqueCube(IBlockState state) {
        return false;
    }

    @Override
    public boolean isFullCube(IBlockState state) {
        return false;
    }

    @Override
    public boolean canSpawnInBlock() {
        return true;
    }

    @Override
    public BlockFaceShape getBlockFaceShape(IBlockAccess level, IBlockState state, BlockPos pos, EnumFacing face) {
        return BlockFaceShape.UNDEFINED;
    }

    @Override
    public EnumBlockRenderType getRenderType(IBlockState state) {
        return EnumBlockRenderType.INVISIBLE;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public boolean hasCustomBreakingProgress(IBlockState state) {
        return true;
    }

    @Override
    public boolean onBlockActivated(World level, BlockPos pos, IBlockState state, EntityPlayer player, EnumHand hand, EnumFacing side, float x, float y, float z) {
        if (player.getHeldItem(hand).getItem() == WBItems.POPLAR_HANGING_SIGN.get() && this.isPlaceForNext(state, side)) {
            return false;
        }
        return level.isRemote || level.getTileEntity(pos) instanceof TileEntitySign sign && sign.executeCommand(player);
    }

    @Override
    public Item getItemDropped(IBlockState state, Random random, int fortune) {
        return WBItems.POPLAR_HANGING_SIGN.get();
    }

    @Override
    public ItemStack getItem(World level, BlockPos pos, IBlockState state) {
        return new ItemStack(WBItems.POPLAR_HANGING_SIGN.get());
    }

    /** The text of the sign, and whether both its chains meet in the middle of the block above. */
    public static class Tile extends TileEntitySign {
        private boolean attached;

        public boolean isAttached() {
            return this.attached;
        }

        public void setAttached(boolean attached) {
            this.attached = attached;
            this.markDirty();
        }

        @Override
        public void readFromNBT(NBTTagCompound tag) {
            super.readFromNBT(tag);
            this.attached = tag.getBoolean("attached");
        }

        @Override
        public NBTTagCompound writeToNBT(NBTTagCompound tag) {
            super.writeToNBT(tag);
            tag.setBoolean("attached", this.attached);
            return tag;
        }
    }

    /** Hangs from the block above. */
    public static class Ceiling extends PoplarHangingSignBlock {
        public static final PropertyInteger ROTATION = PropertyInteger.create("rotation", 0, 15);
        private static final AxisAlignedBB TURNED = new AxisAlignedBB(0.1875D, 0.0D, 0.1875D, 0.8125D, 1.0D, 0.8125D);

        public Ceiling() {
            this.setDefaultState(this.blockState.getBaseState().withProperty(ROTATION, 0));
        }

        @Override
        protected BlockStateContainer createBlockState() {
            return new BlockStateContainer(this, ROTATION);
        }

        @Override
        public IBlockState getStateFromMeta(int meta) {
            return this.getDefaultState().withProperty(ROTATION, meta & 15);
        }

        @Override
        public int getMetaFromState(IBlockState state) {
            return state.getValue(ROTATION);
        }

        /** The chains need something in the middle of the lower side of the block above. */
        @Override
        public boolean canPlaceBlockAt(World level, BlockPos pos) {
            return super.canPlaceBlockAt(level, pos) && canHang(level, pos);
        }

        public static boolean canHang(World level, BlockPos pos) {
            IBlockState above = level.getBlockState(pos.up());
            if (isHangingSign(above.getBlock())) {
                return true;
            }
            return switch (above.getBlockFaceShape(level, pos.up(), EnumFacing.DOWN)) {
                case SOLID, CENTER, CENTER_BIG, CENTER_SMALL, MIDDLE_POLE, MIDDLE_POLE_THIN, MIDDLE_POLE_THICK -> true;
                default -> false;
            };
        }

        /** Both chains go to one point if the block above is small, if the sign above is turned, or if the player sneaks. */
        public static boolean isAttached(World level, BlockPos pos, EnumFacing looking, boolean sneaking) {
            if (sneaking) {
                return true;
            }
            IBlockState above = level.getBlockState(pos.up());
            if (!isHangingSign(above.getBlock())) {
                return above.getBlockFaceShape(level, pos.up(), EnumFacing.DOWN) != BlockFaceShape.SOLID;
            }
            for (Map.Entry<IProperty<?>, Comparable<?>> value : above.getProperties().entrySet()) {
                if (value.getValue() instanceof EnumFacing facing) {
                    return facing.getAxis() != looking.getAxis();
                }
                if (value.getValue() instanceof Integer rotation) {
                    return rotation % 4 != 0 || EnumFacing.byHorizontalIndex(rotation / 4).getAxis() != looking.getAxis();
                }
            }
            return true;
        }

        @Override
        public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess level, BlockPos pos) {
            int rotation = state.getValue(ROTATION);
            return rotation % 8 == 0 ? BOARD_NORTH_SOUTH : rotation % 4 == 0 ? BOARD_EAST_WEST : TURNED;
        }

        @Override
        public @Nullable AxisAlignedBB getCollisionBoundingBox(IBlockState state, IBlockAccess level, BlockPos pos) {
            return NULL_AABB;
        }

        @Override
        public boolean isPassable(IBlockAccess level, BlockPos pos) {
            return true;
        }

        @Override
        protected boolean isPlaceForNext(IBlockState state, EnumFacing side) {
            return side == EnumFacing.DOWN;
        }

        @Override
        public void neighborChanged(IBlockState state, World level, BlockPos pos, Block block, BlockPos from) {
            if (!canHang(level, pos)) {
                this.dropBlockAsItem(level, pos, state, 0);
                level.setBlockToAir(pos);
            }
            super.neighborChanged(state, level, pos, block, from);
        }

        @Override
        public IBlockState withRotation(IBlockState state, Rotation rotation) {
            return state.withProperty(ROTATION, rotation.rotate(state.getValue(ROTATION), 16));
        }

        @Override
        public IBlockState withMirror(IBlockState state, Mirror mirror) {
            return state.withProperty(ROTATION, mirror.mirrorRotation(state.getValue(ROTATION), 16));
        }
    }

    /** Hangs from a beam that rests on a wall at one of its ends. */
    public static class Wall extends PoplarHangingSignBlock {
        public static final PropertyDirection FACING = BlockHorizontal.FACING;
        private static final AxisAlignedBB BEAM_NORTH_SOUTH = new AxisAlignedBB(0.0D, 0.875D, 0.375D, 1.0D, 1.0D, 0.625D);
        private static final AxisAlignedBB BEAM_EAST_WEST = new AxisAlignedBB(0.375D, 0.875D, 0.0D, 0.625D, 1.0D, 1.0D);
        private static final AxisAlignedBB SHAPE_NORTH_SOUTH = new AxisAlignedBB(0.0D, 0.0D, 0.375D, 1.0D, 1.0D, 0.625D);
        private static final AxisAlignedBB SHAPE_EAST_WEST = new AxisAlignedBB(0.375D, 0.0D, 0.0D, 0.625D, 1.0D, 1.0D);

        public Wall() {
            this.setDefaultState(this.blockState.getBaseState().withProperty(FACING, EnumFacing.NORTH));
        }

        @Override
        protected BlockStateContainer createBlockState() {
            return new BlockStateContainer(this, FACING);
        }

        @Override
        public IBlockState getStateFromMeta(int meta) {
            return this.getDefaultState().withProperty(FACING, EnumFacing.byHorizontalIndex(meta & 3));
        }

        @Override
        public int getMetaFromState(IBlockState state) {
            return state.getValue(FACING).getHorizontalIndex();
        }

        private static boolean looksNorthOrSouth(IBlockState state) {
            return state.getValue(FACING).getAxis() == EnumFacing.Axis.Z;
        }

        @Override
        public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess level, BlockPos pos) {
            return looksNorthOrSouth(state) ? SHAPE_NORTH_SOUTH : SHAPE_EAST_WEST;
        }

        @Override
        public AxisAlignedBB getCollisionBoundingBox(IBlockState state, IBlockAccess level, BlockPos pos) {
            return looksNorthOrSouth(state) ? BEAM_NORTH_SOUTH : BEAM_EAST_WEST;
        }

        @Override
        public boolean isPassable(IBlockAccess level, BlockPos pos) {
            return false;
        }

        /** Whether one end of the beam touches a wall or the beam of another sign. */
        public static boolean canRest(IBlockAccess level, BlockPos pos, EnumFacing facing) {
            return canRestOn(level, pos, facing, facing.rotateY()) || canRestOn(level, pos, facing, facing.rotateYCCW());
        }

        private static boolean canRestOn(IBlockAccess level, BlockPos pos, EnumFacing facing, EnumFacing end) {
            IBlockState neighbor = level.getBlockState(pos.offset(end));
            if (isHangingSign(neighbor.getBlock()) && neighbor.getPropertyKeys().contains(FACING)) {
                return neighbor.getValue(FACING).getAxis() == facing.getAxis();
            }
            return neighbor.getBlockFaceShape(level, pos.offset(end), end.getOpposite()) == BlockFaceShape.SOLID;
        }

        @Override
        protected boolean isPlaceForNext(IBlockState state, EnumFacing side) {
            return side.getAxis() != state.getValue(FACING).getAxis();
        }

        @Override
        public IBlockState withRotation(IBlockState state, Rotation rotation) {
            return state.withProperty(FACING, rotation.rotate(state.getValue(FACING)));
        }

        @Override
        public IBlockState withMirror(IBlockState state, Mirror mirror) {
            return state.withRotation(mirror.toRotation(state.getValue(FACING)));
        }
    }
}
