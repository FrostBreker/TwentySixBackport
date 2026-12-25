package fr.frostbreker.twentysix.wildernessbound.item;

import fr.frostbreker.twentysix.common.compat.C;
import fr.frostbreker.twentysix.wildernessbound.block.PoplarHangingSignBlock;
import fr.frostbreker.twentysix.wildernessbound.init.WBBlocks;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.block.SoundType;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.Arrays;

/** Hangs a sign below a block or between walls, whichever the player looks at more. */
public class PoplarHangingSignItem extends Item {
    public PoplarHangingSignItem() {
        this.setMaxStackSize(16);
    }

    /** The six sides, those that the player looks at first. The side that was clicked counts most. */
    private static EnumFacing[] lookingAt(EntityPlayer player, @Nullable EnumFacing clicked) {
        Vec3d look = player.getLookVec();
        EnumFacing[] sides = EnumFacing.values();
        Arrays.sort(sides, (a, b) -> Double.compare(along(look, b), along(look, a)));
        if (clicked != null) {
            Arrays.sort(sides, (a, b) -> Boolean.compare(b == clicked, a == clicked));
        }
        return sides;
    }

    private static double along(Vec3d look, EnumFacing side) {
        return look.x * side.getXOffset() + look.y * side.getYOffset() + look.z * side.getZOffset();
    }

    private static @Nullable IBlockState stateFor(EntityPlayer player, World level, BlockPos pos, EnumFacing face, boolean replaces) {
        for (EnumFacing looking : lookingAt(player, replaces ? null : face.getOpposite())) {
            if (looking == EnumFacing.UP) {
                if (PoplarHangingSignBlock.Ceiling.canHang(level, pos)) {
                    boolean attached = PoplarHangingSignBlock.Ceiling.isAttached(level, pos, player.getHorizontalFacing(), player.isSneaking());
                    int rotation = attached ? MathHelper.floor((180.0F + player.rotationYaw) * 16.0F / 360.0F + 0.5D) & 15
                            : player.getHorizontalFacing().getOpposite().getHorizontalIndex() * 4;
                    return WBBlocks.POPLAR_HANGING_SIGN.get().getDefaultState().withProperty(PoplarHangingSignBlock.Ceiling.ROTATION, rotation);
                }
            } else if (looking != EnumFacing.DOWN && looking.getAxis() != face.getAxis() && PoplarHangingSignBlock.Wall.canRest(level, pos, looking.getOpposite())) {
                return WBBlocks.POPLAR_WALL_HANGING_SIGN.get().getDefaultState().withProperty(PoplarHangingSignBlock.Wall.FACING, looking.getOpposite());
            }
        }
        return null;
    }

    @Override
    public EnumActionResult onItemUse(EntityPlayer player, World level, BlockPos clicked, EnumHand hand, EnumFacing face, float x, float y, float z) {
        ItemStack stack = player.getHeldItem(hand);
        boolean replaces = level.getBlockState(clicked).getBlock().isReplaceable(level, clicked);
        BlockPos pos = replaces ? clicked : clicked.offset(face);
        if (stack.isEmpty() || !player.canPlayerEdit(pos, face, stack) || !level.getBlockState(pos).getBlock().isReplaceable(level, pos)) {
            return EnumActionResult.FAIL;
        }
        IBlockState state = stateFor(player, level, pos, face, replaces);
        boolean attached = state != null && state.getBlock() == WBBlocks.POPLAR_HANGING_SIGN.get()
                && PoplarHangingSignBlock.Ceiling.isAttached(level, pos, player.getHorizontalFacing(), player.isSneaking());
        if (state == null || !level.setBlockState(pos, state, 11)) {
            return EnumActionResult.FAIL;
        }
        SoundType sound = state.getBlock().getSoundType(state, level, pos, player);
        level.playSound(player, pos, sound.getPlaceSound(), SoundCategory.BLOCKS, (sound.getVolume() + 1.0F) / 2.0F, sound.getPitch() * 0.8F);
        if (level.getTileEntity(pos) instanceof PoplarHangingSignBlock.Tile sign) {
            sign.setAttached(attached);
            if (!level.isRemote && !ItemBlock.setTileEntityNBT(level, player, pos, stack)) {
                player.openEditSign(sign);
            }
        }
        if (player instanceof EntityPlayerMP serverPlayer) {
            CriteriaTriggers.PLACED_BLOCK.trigger(serverPlayer, pos, stack);
        }
        C.consume(stack, player);
        return EnumActionResult.SUCCESS;
    }
}
