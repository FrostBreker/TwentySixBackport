package fr.frostbreker.twentysix.wildernessbound.item;

import fr.frostbreker.twentysix.common.compat.C;
import fr.frostbreker.twentysix.wildernessbound.init.WBBlocks;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.block.BlockBed;
import net.minecraft.block.BlockHorizontal;
import net.minecraft.block.SoundType;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** Places both halves of the straw bed. */
public class StrawBedItem extends Item {
    public StrawBedItem() {
        this.setMaxStackSize(16);
    }

    @Override
    public EnumActionResult onItemUse(EntityPlayer player, World level, BlockPos pos, EnumHand hand, EnumFacing facing, float x, float y, float z) {
        if (level.isRemote) {
            return EnumActionResult.SUCCESS;
        }
        if (facing != EnumFacing.UP) {
            return EnumActionResult.FAIL;
        }
        BlockPos foot = level.getBlockState(pos).getBlock().isReplaceable(level, pos) ? pos : pos.up();
        EnumFacing direction = player.getHorizontalFacing();
        BlockPos head = foot.offset(direction);
        ItemStack stack = player.getHeldItem(hand);
        if (!player.canPlayerEdit(foot, facing, stack) || !player.canPlayerEdit(head, facing, stack) || !isFree(level, foot) || !isFree(level, head)
                || !level.getBlockState(foot.down()).isTopSolid() || !level.getBlockState(head.down()).isTopSolid()) {
            return EnumActionResult.FAIL;
        }
        IBlockState state = WBBlocks.STRAW_BED.get().getDefaultState().withProperty(BlockHorizontal.FACING, direction)
                .withProperty(BlockBed.OCCUPIED, false).withProperty(BlockBed.PART, BlockBed.EnumPartType.FOOT);
        level.setBlockState(foot, state, 10);
        level.setBlockState(head, state.withProperty(BlockBed.PART, BlockBed.EnumPartType.HEAD), 10);
        SoundType sound = state.getBlock().getSoundType(state, level, foot, player);
        level.playSound(null, foot, sound.getPlaceSound(), SoundCategory.BLOCKS, (sound.getVolume() + 1.0F) / 2.0F, sound.getPitch() * 0.8F);
        level.notifyNeighborsRespectDebug(foot, state.getBlock(), false);
        level.notifyNeighborsRespectDebug(head, state.getBlock(), false);
        if (player instanceof EntityPlayerMP serverPlayer) {
            CriteriaTriggers.PLACED_BLOCK.trigger(serverPlayer, foot, stack);
        }
        C.consume(stack, player);
        return EnumActionResult.SUCCESS;
    }

    private static boolean isFree(World level, BlockPos pos) {
        return level.isAirBlock(pos) || level.getBlockState(pos).getBlock().isReplaceable(level, pos);
    }
}
