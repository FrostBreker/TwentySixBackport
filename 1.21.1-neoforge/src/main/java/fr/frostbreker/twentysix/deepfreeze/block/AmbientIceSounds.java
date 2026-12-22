package fr.frostbreker.twentysix.deepfreeze.block;

import fr.frostbreker.twentysix.common.TwentySixConfig;
import fr.frostbreker.twentysix.deepfreeze.init.ModSounds;
import fr.frostbreker.twentysix.deepfreeze.init.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;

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
    public static void playAmbientIceSounds(Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(ICE_IDLE_SOUND_CHANCE) == 0
                && TwentySixConfig.get(TwentySixConfig.DF_ENABLE_ICE_BLOCK_SOUNDS, true)
                && shouldPlayAmbientIceSound(level, pos)) {
            level.playLocalSound(pos.getX(), pos.getY(), pos.getZ(), ModSounds.BLOCK_ICE_AMBIENT.get(), SoundSource.AMBIENT, 1.0F, 1.0F, false);
        }
    }

    private static boolean shouldPlayAmbientIceSound(Level level, BlockPos pos) {
        if (!level.getBlockState(pos.below()).is(Blocks.WATER) || !level.getBlockState(pos.above()).isAir()) {
            return false;
        }
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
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
    public static void playAmbientIceCrystalSounds(Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(ICE_CRYSTAL_IDLE_SOUND_CHANCE) == 0
                && level.getBlockState(pos.below()).is(ModTags.Blocks.TRIGGERS_AMBIENT_ICE_CRYSTAL_SOUNDS)) {
            level.playLocalSound(pos.getX(), pos.getY(), pos.getZ(), ModSounds.BLOCK_ICE_CRYSTAL_AMBIENT.get(), SoundSource.AMBIENT, 1.0F, 1.0F, false);
        }
    }
}
