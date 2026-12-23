package fr.frostbreker.twentysix.deepfreeze.block;

import fr.frostbreker.twentysix.common.TwentySixConfig;
import fr.frostbreker.twentysix.deepfreeze.init.ModSounds;
import fr.frostbreker.twentysix.deepfreeze.init.ModTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.Direction;
import net.minecraft.util.SoundCategory;
import java.util.Random;
import net.minecraft.world.World;
import net.minecraft.block.Blocks;

/**
 * Client-side ambient sounds of 26.4 ice and ice crystals (called from animateTick).
 */
public final class AmbientIceSounds {
    private static final int ICE_IDLE_SOUND_CHANCE = 10000;
    private static final int ICE_HORIZONTAL_CHECK_DISTANCE = 8;
    private static final int ICE_CRYSTAL_IDLE_SOUND_CHANCE = 250;

    private AmbientIceSounds() {
    }

    /** Ice: water below, air above, and 8 ice blocks in each horizontal direction. */
    public static void playAmbientIceSounds(World level, BlockPos pos, Random random) {
        if (random.nextInt(ICE_IDLE_SOUND_CHANCE) == 0
                && TwentySixConfig.get(TwentySixConfig.DF_ENABLE_ICE_BLOCK_SOUNDS, true)
                && shouldPlayAmbientIceSound(level, pos)) {
            level.playLocalSound(pos.getX(), pos.getY(), pos.getZ(), ModSounds.BLOCK_ICE_AMBIENT.get(), SoundCategory.AMBIENT, 1.0F, 1.0F, false);
        }
    }

    private static boolean shouldPlayAmbientIceSound(World level, BlockPos pos) {
        if (!level.getBlockState(pos.below()).is(Blocks.WATER) || !level.getBlockState(pos.above()).isAir()) {
            return false;
        }
        BlockPos.Mutable cursor = new BlockPos.Mutable();
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            for (int i = 1; i <= ICE_HORIZONTAL_CHECK_DISTANCE; i++) {
                cursor.set(pos).move(direction, i);
                if (!level.getBlockState(cursor).is(ModTags.Blocks.TRIGGERS_AMBIENT_ICE_BLOCK_SOUNDS)) {
                    return false;
                }
            }
        }
        return true;
    }

    /** Ice crystal: packed ice below. */
    public static void playAmbientIceCrystalSounds(World level, BlockPos pos, Random random) {
        if (random.nextInt(ICE_CRYSTAL_IDLE_SOUND_CHANCE) == 0
                && level.getBlockState(pos.below()).is(ModTags.Blocks.TRIGGERS_AMBIENT_ICE_CRYSTAL_SOUNDS)) {
            level.playLocalSound(pos.getX(), pos.getY(), pos.getZ(), ModSounds.BLOCK_ICE_CRYSTAL_AMBIENT.get(), SoundCategory.AMBIENT, 1.0F, 1.0F, false);
        }
    }
}
