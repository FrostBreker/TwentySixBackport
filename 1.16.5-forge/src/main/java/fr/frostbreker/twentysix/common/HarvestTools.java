package fr.frostbreker.twentysix.common;

import com.google.gson.JsonElement;
import fr.frostbreker.twentysix.common.gen.Gen;
import fr.frostbreker.twentysix.mixin.BlockToolAccessor;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.ToolType;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Map;

/** The mineable tags of the later versions (tools.json, written by tools/downport.py) as the tool of each block. */
public final class HarvestTools {
    private HarvestTools() {
    }

    public static void apply() {
        for (Map.Entry<String, JsonElement> entry : Gen.json("/data/twentysix/tools.json").entrySet()) {
            Block block = ForgeRegistries.BLOCKS.getValue(new ResourceLocation(entry.getKey()));
            if (block != null && block != Blocks.AIR) {
                ((BlockToolAccessor) block).twentysix$setHarvestTool(ToolType.get(entry.getValue().getAsString()));
                ((BlockToolAccessor) block).twentysix$setHarvestLevel(0);
            }
        }
    }
}
