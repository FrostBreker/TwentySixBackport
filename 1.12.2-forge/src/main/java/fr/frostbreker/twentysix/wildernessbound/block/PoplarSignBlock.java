package fr.frostbreker.twentysix.wildernessbound.block;

import fr.frostbreker.twentysix.wildernessbound.init.WBItems;
import net.minecraft.block.BlockStandingSign;
import net.minecraft.block.BlockWallSign;
import net.minecraft.block.SoundType;
import net.minecraft.block.state.IBlockState;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntitySign;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.Random;

/** Poplar signs. */
public final class PoplarSignBlock {
    private PoplarSignBlock() {
    }

    /** Known as a different class so that the renderer uses the poplar texture. */
    public static class SignTile extends TileEntitySign {
    }

    public static class Standing extends BlockStandingSign {
        public Standing() {
            this.setHardness(1.0F);
            this.setSoundType(SoundType.WOOD);
            this.disableStats();
        }

        @Override
        public TileEntity createNewTileEntity(World level, int meta) {
            return new SignTile();
        }

        @Override
        public Item getItemDropped(IBlockState state, Random random, int fortune) {
            return WBItems.POPLAR_SIGN.get();
        }

        @Override
        public ItemStack getItem(World level, BlockPos pos, IBlockState state) {
            return new ItemStack(WBItems.POPLAR_SIGN.get());
        }
    }

    public static class Wall extends BlockWallSign {
        public Wall() {
            this.setHardness(1.0F);
            this.setSoundType(SoundType.WOOD);
            this.disableStats();
        }

        @Override
        public TileEntity createNewTileEntity(World level, int meta) {
            return new SignTile();
        }

        @Override
        public Item getItemDropped(IBlockState state, Random random, int fortune) {
            return WBItems.POPLAR_SIGN.get();
        }

        @Override
        public ItemStack getItem(World level, BlockPos pos, IBlockState state) {
            return new ItemStack(WBItems.POPLAR_SIGN.get());
        }
    }
}
