package fr.frostbreker.twentysix.mixin;

import net.minecraft.block.Block;
import net.minecraftforge.common.ToolType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** The effective tool is a field that Forge adds to the block in this version. */
@Mixin(Block.class)
public interface BlockToolAccessor {
    @Accessor(value = "harvestTool", remap = false)
    void twentysix$setHarvestTool(ToolType tool);

    @Accessor(value = "harvestLevel", remap = false)
    void twentysix$setHarvestLevel(int level);
}
