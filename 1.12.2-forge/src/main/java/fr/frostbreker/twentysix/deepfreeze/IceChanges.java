package fr.frostbreker.twentysix.deepfreeze;

import fr.frostbreker.twentysix.common.TwentySixConfig;
import fr.frostbreker.twentysix.deepfreeze.init.ModSoundTypes;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.init.Blocks;
import net.minecraftforge.fml.common.ObfuscationReflectionHelper;

/** New sounds of the vanilla ice blocks. */
public final class IceChanges {
    private IceChanges() {
    }

    public static void setup() {
        if (TwentySixConfig.get(TwentySixConfig.DF_ENABLE_ICE_BLOCK_SOUNDS, true)) {
            setSoundType(Blocks.ICE, ModSoundTypes.ICE);
            setSoundType(Blocks.PACKED_ICE, ModSoundTypes.PACKED_ICE);
            setSoundType(Blocks.FROSTED_ICE, ModSoundTypes.FROSTED_ICE);
        }
    }

    private static void setSoundType(Block block, SoundType sound) {
        ObfuscationReflectionHelper.setPrivateValue(Block.class, block, sound, "blockSoundType", "field_149762_H");
    }
}
