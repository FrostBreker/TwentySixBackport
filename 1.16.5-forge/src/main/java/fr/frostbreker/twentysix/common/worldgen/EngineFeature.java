package fr.frostbreker.twentysix.common.worldgen;

import fr.frostbreker.twentysix.common.gen.BlockPredicate;
import fr.frostbreker.twentysix.common.gen.GenFeatures;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.ISeedReader;
import net.minecraft.world.gen.ChunkGenerator;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.NoFeatureConfig;

import java.util.Random;

/** One generation step of a biome or cave of the mod: runs the features of the later versions on a chunk. */
public class EngineFeature extends Feature<NoFeatureConfig> {
    /** What the step does on a chunk; the position is the lowest corner of the chunk. */
    public interface Step {
        void run(ISeedReader level, Random random, BlockPos chunk);
    }

    private final Step step;

    public EngineFeature(Step step) {
        super(NoFeatureConfig.CODEC);
        this.step = step;
    }

    /** A single feature of the later versions, for the camp pools that name one. */
    public static class Single extends Feature<NoFeatureConfig> {
        private final String id;

        public Single(String id) {
            super(NoFeatureConfig.CODEC);
            this.id = id;
        }

        @Override
        public boolean place(ISeedReader level, ChunkGenerator generator, Random random, BlockPos pos, NoFeatureConfig config) {
            GenFeatures.placeSafely(this.id, level, random, pos, (l, p) -> true);
            return true;
        }
    }

    /** Runs features in order where the biome predicate holds. */
    public static void run(ISeedReader level, Random random, BlockPos chunk, BlockPredicate biome, String... features) {
        for (String feature : features) {
            GenFeatures.placeSafely("twentysix:" + feature, level, random, chunk, biome);
        }
    }

    @Override
    public boolean place(ISeedReader level, ChunkGenerator generator, Random random, BlockPos pos, NoFeatureConfig config) {
        this.step.run(level, random, new BlockPos(pos.getX() >> 4 << 4, 0, pos.getZ() >> 4 << 4));
        return true;
    }
}
