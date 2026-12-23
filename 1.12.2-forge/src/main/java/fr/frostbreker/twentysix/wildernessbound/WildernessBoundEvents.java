package fr.frostbreker.twentysix.wildernessbound;

import fr.frostbreker.twentysix.common.TwentySixConfig;
import fr.frostbreker.twentysix.common.compat.C;
import fr.frostbreker.twentysix.wildernessbound.block.StrawBedBlock;
import fr.frostbreker.twentysix.wildernessbound.entity.Cushion;
import fr.frostbreker.twentysix.wildernessbound.init.WBBlocks;
import net.minecraft.block.Block;
import net.minecraft.block.BlockRotatedPillar;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemAxe;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.SoundCategory;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.entity.player.PlayerSetSpawnEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

public final class WildernessBoundEvents {
    private WildernessBoundEvents() {
    }

    /** A straw bed never sets the spawn point. */
    @SubscribeEvent
    public static void onSetSpawn(PlayerSetSpawnEvent event) {
        if (event.isForced() || event.getNewSpawn() == null || !TwentySixConfig.get(TwentySixConfig.WB_ENABLE_STRAW_BED_RULES, true)) {
            return;
        }
        if (event.getEntityPlayer().world.getBlockState(event.getNewSpawn()).getBlock() instanceof StrawBedBlock) {
            event.setCanceled(true);
        }
    }

    /** Axe stripping of poplar logs and wood, axis kept. */
    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        ItemStack stack = event.getItemStack();
        if (!(stack.getItem() instanceof ItemAxe) && !stack.getItem().getToolClasses(stack).contains("axe")) {
            return;
        }
        World level = event.getWorld();
        IBlockState state = level.getBlockState(event.getPos());
        Block stripped = C.is(state, WBBlocks.POPLAR_LOG.get()) ? WBBlocks.STRIPPED_POPLAR_LOG.get()
                : C.is(state, WBBlocks.POPLAR_WOOD.get()) ? WBBlocks.STRIPPED_POPLAR_WOOD.get() : null;
        EntityPlayer player = event.getEntityPlayer();
        if (stripped == null || event.getFace() != null && !player.canPlayerEdit(event.getPos(), event.getFace(), stack)) {
            return;
        }
        level.playSound(player, event.getPos(), SoundEvents.BLOCK_WOOD_HIT, SoundCategory.BLOCKS, 1.0F, 1.0F);
        if (!level.isRemote) {
            level.setBlockState(event.getPos(), stripped.getDefaultState().withProperty(BlockRotatedPillar.AXIS, state.getValue(BlockRotatedPillar.AXIS)), 11);
            C.hurtAndBreak(stack, 1, player, event.getHand());
        }
        player.swingArm(event.getHand());
        event.setCanceled(true);
        event.setCancellationResult(EnumActionResult.SUCCESS);
    }

    /** The player lies lower in a straw bed. */
    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        EntityPlayer player = event.player;
        if (event.phase == TickEvent.Phase.END && player.isPlayerSleeping() && player.bedLocation != null
                && player.world.getBlockState(player.bedLocation).getBlock() instanceof StrawBedBlock) {
            player.setPosition(player.posX, player.bedLocation.getY() + 0.375D, player.posZ);
        }
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            Cushion.tickProtectedItems();
        }
    }
}
