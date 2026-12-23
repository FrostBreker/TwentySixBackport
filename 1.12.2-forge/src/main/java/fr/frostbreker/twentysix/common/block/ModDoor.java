package fr.frostbreker.twentysix.common.block;

import net.minecraftforge.fml.common.registry.ForgeRegistries;
import net.minecraft.block.BlockDoor;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import java.util.Random;

public class ModDoor extends BlockDoor {
    private final MapColor color;

    public ModDoor(MapColor color) {
        super(Material.WOOD);
        this.color = color;
        this.setHardness(3.0F);
        this.setSoundType(SoundType.WOOD);
        this.disableStats();
    }

    @Override
    public MapColor getMapColor(IBlockState state, IBlockAccess level, BlockPos pos) {
        return this.color;
    }

    @Override
    public Item getItemDropped(IBlockState state, Random random, int fortune) {
        return state.getValue(HALF) == EnumDoorHalf.UPPER ? Items.AIR : this.item();
    }

    @Override
    public ItemStack getItem(World level, BlockPos pos, IBlockState state) {
        return new ItemStack(this.item());
    }

    /** Doors have an item of their own, which the game does not link to the block. */
    private Item item() {
        return ForgeRegistries.ITEMS.getValue(this.getRegistryName());
    }
}
