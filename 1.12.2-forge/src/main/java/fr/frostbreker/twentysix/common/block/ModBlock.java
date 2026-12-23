package fr.frostbreker.twentysix.common.block;

import fr.frostbreker.twentysix.common.compat.Props;
import net.minecraft.block.Block;
import net.minecraft.block.material.EnumPushReaction;
import net.minecraft.block.state.BlockFaceShape;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;

/** A block described by {@link Props}. */
public class ModBlock extends Block implements Props.HasProps {
    private static Props current;
    protected final Props props;

    public ModBlock(Props props) {
        super(props(props).material, props.color);
        current = null;
        this.props = props;
        props.apply(this);
        this.setSoundType(props.sound);
        this.fullBlock = props.opaque;
        this.lightOpacity = props.opaque ? 255 : 0;
    }

    /** The constructor of Block already asks whether the block is opaque: the properties are not in the field yet. */
    private static Props props(Props props) {
        current = props;
        return props;
    }

    private Props active() {
        return this.props == null ? current : this.props;
    }

    @Override
    public Props props() {
        return this.props;
    }

    @Override
    public boolean isOpaqueCube(IBlockState state) {
        return this.active().opaque;
    }

    @Override
    public boolean isFullCube(IBlockState state) {
        return this.active().opaque;
    }

    @Override
    public @Nullable AxisAlignedBB getCollisionBoundingBox(IBlockState state, IBlockAccess level, BlockPos pos) {
        return this.props.collision ? state.getBoundingBox(level, pos) : NULL_AABB;
    }

    @Override
    public boolean isPassable(IBlockAccess level, BlockPos pos) {
        return !this.props.collision;
    }

    @Override
    public EnumPushReaction getPushReaction(IBlockState state) {
        return this.props.reaction == null ? super.getPushReaction(state) : this.props.reaction;
    }

    @Override
    public EnumOffsetType getOffsetType() {
        return this.props != null && this.props.offset ? EnumOffsetType.XZ : EnumOffsetType.NONE;
    }

    @Override
    public BlockFaceShape getBlockFaceShape(IBlockAccess level, IBlockState state, BlockPos pos, EnumFacing face) {
        return this.props.opaque ? BlockFaceShape.SOLID : BlockFaceShape.UNDEFINED;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public BlockRenderLayer getRenderLayer() {
        return this.props.opaque ? BlockRenderLayer.SOLID : BlockRenderLayer.CUTOUT;
    }
}
