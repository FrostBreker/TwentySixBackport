package fr.frostbreker.twentysix.wildernessbound.block;

import fr.frostbreker.twentysix.common.TwentySixConfig;
import fr.frostbreker.twentysix.wildernessbound.init.WBSounds;
import fr.frostbreker.twentysix.wildernessbound.init.WBTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.ParticleUtils;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;

import java.util.function.Supplier;

/**
 * Poplar leaves (02 §2.3): untinted leaves with falling leaf particles (26.4.1 UntintedParticleLeavesBlock, chance 0.01)
 * and the ambient sound of AmbientLeavesBlockSoundPlayer (1 in 300, 1 log and 3 same leaves around).
 */
public class PoplarLeavesBlock extends LeavesBlock {
    private static final float LEAF_PARTICLE_CHANCE = 0.01F;
    private final Supplier<? extends ParticleOptions> leafParticle;

    public PoplarLeavesBlock(Supplier<? extends ParticleOptions> leafParticle, Properties properties) {
        super(properties);
        this.leafParticle = leafParticle;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        super.animateTick(state, level, pos, random);
        this.playAmbientSound(level, pos, random);
        if (TwentySixConfig.get(TwentySixConfig.WB_ENABLE_LEAF_PARTICLES, true) && random.nextFloat() < LEAF_PARTICLE_CHANCE) {
            BlockPos below = pos.below();
            if (!isFaceFull(level.getBlockState(below).getCollisionShape(level, below), Direction.UP)) {
                level.addParticle(this.leafParticle.get(), pos.getX() + random.nextDouble(), pos.getY() - 0.05D, pos.getZ() + random.nextDouble(), 0.0D, 0.0D, 0.0D);
            }
        }
    }

    /** 26.4.1 AmbientLeavesBlockSoundPlayer.playAmbientLeavesSounds: the counts are compared after each neighbour. */
    private void playAmbientSound(Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(300) != 0) {
            return;
        }
        int logs = 0;
        int leaves = 0;
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            BlockState neighbour = level.getBlockState(pos.relative(direction));
            if (neighbour.is(WBTags.REQUIRED_FOR_POPLAR_LEAF_AMBIENCE)) {
                logs++;
            }
            if (neighbour.is(this)) {
                leaves++;
            }
            if (logs == 1 && leaves == 3) {
                level.playLocalSound(pos.getX(), pos.getY(), pos.getZ(), WBSounds.BLOCK_POPLAR_LEAVES_AMBIENT.get(),
                        SoundSource.AMBIENT, 1.0F, 1.0F, false);
                return;
            }
        }
    }
}
