package fr.frostbreker.twentysix.wildernessbound.item;

import fr.frostbreker.twentysix.common.compat.C;
import fr.frostbreker.twentysix.wildernessbound.init.WBBlocks;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.block.BlockStandingSign;
import net.minecraft.block.BlockWallSign;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntitySign;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

/** Places the poplar sign on the ground or on a wall and opens its text. */
public class PoplarSignItem extends Item {
    public PoplarSignItem() {
        this.setMaxStackSize(16);
    }

    @Override
    public EnumActionResult onItemUse(EntityPlayer player, World level, BlockPos pos, EnumHand hand, EnumFacing facing, float x, float y, float z) {
        IBlockState clicked = level.getBlockState(pos);
        boolean replace = clicked.getBlock().isReplaceable(level, pos);
        if (facing == EnumFacing.DOWN || !clicked.getMaterial().isSolid() && !replace || replace && facing != EnumFacing.UP) {
            return EnumActionResult.FAIL;
        }
        BlockPos target = pos.offset(facing);
        ItemStack stack = player.getHeldItem(hand);
        if (!player.canPlayerEdit(target, facing, stack) || !WBBlocks.POPLAR_SIGN.get().canPlaceBlockAt(level, target)) {
            return EnumActionResult.FAIL;
        }
        if (level.isRemote) {
            return EnumActionResult.SUCCESS;
        }
        target = replace ? target.down() : target;
        if (facing == EnumFacing.UP) {
            int rotation = MathHelper.floor((player.rotationYaw + 180.0F) * 16.0F / 360.0F + 0.5D) & 15;
            level.setBlockState(target, WBBlocks.POPLAR_SIGN.get().getDefaultState().withProperty(BlockStandingSign.ROTATION, rotation), 11);
        } else {
            level.setBlockState(target, WBBlocks.POPLAR_WALL_SIGN.get().getDefaultState().withProperty(BlockWallSign.FACING, facing), 11);
        }
        if (level.getTileEntity(target) instanceof TileEntitySign sign && !ItemBlock.setTileEntityNBT(level, player, target, stack)) {
            player.openEditSign(sign);
        }
        if (player instanceof EntityPlayerMP serverPlayer) {
            CriteriaTriggers.PLACED_BLOCK.trigger(serverPlayer, target, stack);
        }
        C.consume(stack, player);
        return EnumActionResult.SUCCESS;
    }
}
