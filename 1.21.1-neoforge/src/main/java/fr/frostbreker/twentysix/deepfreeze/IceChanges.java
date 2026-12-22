package fr.frostbreker.twentysix.deepfreeze;

import fr.frostbreker.twentysix.common.TwentySixConfig;
import fr.frostbreker.twentysix.deepfreeze.init.ModBlocks;
import fr.frostbreker.twentysix.deepfreeze.init.ModSoundTypes;
import fr.frostbreker.twentysix.mixin.BlockBehaviourAccessor;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.fluids.FluidInteractionRegistry;

/**
 * 26.4 changes of the vanilla ice blocks (02 §2 and §5) that need no mixin.
 */
public final class IceChanges {
    private IceChanges() {
    }

    /** Called from FMLCommonSetupEvent.enqueueWork. */
    public static void setup() {
        if (TwentySixConfig.get(TwentySixConfig.DF_ENABLE_ICE_BLOCK_SOUNDS, true)) {
            ((BlockBehaviourAccessor) Blocks.ICE).twentysix$setSoundType(ModSoundTypes.ICE);
            ((BlockBehaviourAccessor) Blocks.PACKED_ICE).twentysix$setSoundType(ModSoundTypes.PACKED_ICE);
            ((BlockBehaviourAccessor) Blocks.BLUE_ICE).twentysix$setSoundType(ModSoundTypes.BLUE_ICE);
            ((BlockBehaviourAccessor) Blocks.FROSTED_ICE).twentysix$setSoundType(ModSoundTypes.FROSTED_ICE);
        }

        // Water (source or flowing) horizontally next to blue ice turns into brittle ice instead of spreading.
        // NeoForge's FluidInteractionRegistry runs where vanilla 26.4 patched LiquidBlock.shouldSpreadLiquid.
        FluidInteractionRegistry.addInteraction(NeoForgeMod.WATER_TYPE.value(), new FluidInteractionRegistry.InteractionInformation(
                (level, currentPos, relativePos, fluidState) -> relativePos.getY() == currentPos.getY()
                        && level.getBlockState(relativePos).is(Blocks.BLUE_ICE)
                        && TwentySixConfig.get(TwentySixConfig.DF_ENABLE_BRITTLE_ICE_FROM_BLUE_ICE, true),
                fluidState -> ModBlocks.BRITTLE_ICE.get().defaultBlockState()));
    }
}
