package fr.frostbreker.twentysix.common.block;

import net.minecraft.block.Block;
import net.minecraft.block.BlockStairs;
import net.minecraft.block.state.IBlockState;

public class ModStairs extends BlockStairs {
    private final Block base;

    public ModStairs(IBlockState base) {
        super(base);
        this.base = base.getBlock();
        this.useNeighborBrightness = true;
    }

    /** The block these stairs are made of. */
    public Block base() {
        return this.base;
    }
}
