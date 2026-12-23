package fr.frostbreker.twentysix.deepfreeze.block;

import fr.frostbreker.twentysix.common.TwentySixConfig;
import fr.frostbreker.twentysix.common.compat.C;
import fr.frostbreker.twentysix.deepfreeze.init.ModSounds;
import fr.frostbreker.twentysix.deepfreeze.init.ModTags;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.Random;

/** Sounds of large ice surfaces and of ice crystals (client). */
public final class AmbientIceSounds {
    private static final int ICE_IDLE_SOUND_CHANCE = 10000;
    private static final int ICE_HORIZONTAL_CHECK_DISTANCE = 8;
    private static final int ICE_CRYSTAL_IDLE_SOUND_CHANCE = 250;

    private AmbientIceSounds() {
    }

    public static void playAmbientIceSounds(World level, BlockPos pos, Random random) {
        if (random.nextInt(ICE_IDLE_SOUND_CHANCE) == 0 && TwentySixConfig.get(TwentySixConfig.DF_ENABLE_ICE_BLOCK_SOUNDS, true)
                && shouldPlayAmbientIceSound(level, pos)) {
            level.playSound(pos.getX(), pos.getY(), pos.getZ(), ModSounds.BLOCK_ICE_AMBIENT.get(), SoundCategory.AMBIENT, 1.0F, 1.0F, false);
        }
    }

    private static boolean shouldPlayAmbientIceSound(World level, BlockPos pos) {
        if (!C.isWaterAt(level, pos.down()) || !level.isAirBlock(pos.up())) {
            return false;
        }
        for (EnumFacing direction : EnumFacing.Plane.HORIZONTAL) {
            for (int i = 1; i <= ICE_HORIZONTAL_CHECK_DISTANCE; i++) {
                if (!ModTags.Blocks.TRIGGERS_AMBIENT_ICE_BLOCK_SOUNDS.contains(level.getBlockState(pos.offset(direction, i)))) {
                    return false;
                }
            }
        }
        return true;
    }

    public static void playAmbientIceCrystalSounds(World level, BlockPos pos, Random random) {
        if (random.nextInt(ICE_CRYSTAL_IDLE_SOUND_CHANCE) == 0
                && ModTags.Blocks.TRIGGERS_AMBIENT_ICE_CRYSTAL_SOUNDS.contains(level.getBlockState(pos.down()))) {
            level.playSound(pos.getX(), pos.getY(), pos.getZ(), ModSounds.BLOCK_ICE_CRYSTAL_AMBIENT.get(), SoundCategory.AMBIENT, 1.0F, 1.0F, false);
        }
    }
}
