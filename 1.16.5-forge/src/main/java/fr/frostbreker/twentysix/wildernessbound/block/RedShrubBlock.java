package fr.frostbreker.twentysix.wildernessbound.block;

import com.mojang.serialization.Codec;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockReader;
import net.minecraft.block.BushBlock;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.shapes.ISelectionContext;
import net.minecraft.util.math.shapes.VoxelShape;

/**
 * Red shrub (02 §3): a bush placed like a flower, 13 px high outline, no tint, no bone meal, no random offset.
 */
public class RedShrubBlock extends BushBlock {
    private static final VoxelShape SHAPE = box(0.0D, 0.0D, 0.0D, 16.0D, 13.0D, 16.0D);

    public RedShrubBlock(Properties properties) {
        super(properties);
    }


    @Override
    public VoxelShape getShape(BlockState state, IBlockReader level, BlockPos pos, ISelectionContext context) {
        return SHAPE;
    }
}
