package fr.frostbreker.twentysix.wildernessbound.block;

import fr.frostbreker.twentysix.common.block.PlantBlock;
import fr.frostbreker.twentysix.common.compat.Props;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;

/** The red shrub: a plant that other blocks replace. */
public class RedShrubBlock extends PlantBlock {
    public RedShrubBlock(Props props) {
        super(props, new AxisAlignedBB(0.0D, 0.0D, 0.0D, 1.0D, 0.8125D, 1.0D));
    }

    @Override
    public boolean isReplaceable(IBlockAccess level, BlockPos pos) {
        return true;
    }
}
