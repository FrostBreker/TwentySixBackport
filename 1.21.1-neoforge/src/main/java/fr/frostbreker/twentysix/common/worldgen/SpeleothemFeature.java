package fr.frostbreker.twentysix.common.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;

import java.util.Optional;

/**
 * 26.x "speleothem" feature: PointedDripstoneFeature with configurable base and pointed blocks.
 */
public class SpeleothemFeature extends Feature<SpeleothemFeature.Config> {
    public SpeleothemFeature() {
        super(Config.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<Config> context) {
        LevelAccessor level = context.level();
        BlockPos origin = context.origin();
        RandomSource random = context.random();
        Config config = context.config();
        Block base = config.baseBlock().getBlock();
        Optional<Direction> tip = getTipDirection(level, origin, random, base, config.replaceableBlocks());
        if (tip.isEmpty()) {
            return false;
        }
        BlockPos root = origin.relative(tip.get().getOpposite());
        createPatchOfBaseBlocks(level, random, root, config);
        int height = random.nextFloat() < config.chanceOfTallerGeneration()
                && SpeleothemUtils.isEmptyOrWater(level.getBlockState(origin.relative(tip.get()))) ? 2 : 1;
        SpeleothemUtils.growSpeleothem(level, origin, tip.get(), height, false, base, config.pointedBlock().getBlock(),
                config.replaceableBlocks(), SpeleothemUtils.BaseBlockTransformer.NONE);
        return true;
    }

    private static Optional<Direction> getTipDirection(LevelAccessor level, BlockPos pos, RandomSource random, Block base,
                                                       HolderSet<Block> replaceable) {
        boolean above = SpeleothemUtils.isBase(level.getBlockState(pos.above()), base, replaceable);
        boolean below = SpeleothemUtils.isBase(level.getBlockState(pos.below()), base, replaceable);
        if (above && below) {
            return Optional.of(random.nextBoolean() ? Direction.DOWN : Direction.UP);
        } else if (above) {
            return Optional.of(Direction.DOWN);
        }
        return below ? Optional.of(Direction.UP) : Optional.empty();
    }

    private static void createPatchOfBaseBlocks(LevelAccessor level, RandomSource random, BlockPos pos, Config config) {
        Block base = config.baseBlock().getBlock();
        SpeleothemUtils.placeBaseBlockIfPossible(level, pos, base, config.replaceableBlocks());
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            if (random.nextFloat() > config.chanceOfDirectionalSpread()) {
                continue;
            }
            BlockPos pos1 = pos.relative(direction);
            SpeleothemUtils.placeBaseBlockIfPossible(level, pos1, base, config.replaceableBlocks());
            if (random.nextFloat() > config.chanceOfSpreadRadius2()) {
                continue;
            }
            BlockPos pos2 = pos1.relative(Direction.getRandom(random));
            SpeleothemUtils.placeBaseBlockIfPossible(level, pos2, base, config.replaceableBlocks());
            if (random.nextFloat() > config.chanceOfSpreadRadius3()) {
                continue;
            }
            SpeleothemUtils.placeBaseBlockIfPossible(level, pos2.relative(Direction.getRandom(random)), base, config.replaceableBlocks());
        }
    }

    public record Config(BlockState baseBlock, BlockState pointedBlock, HolderSet<Block> replaceableBlocks,
                         float chanceOfTallerGeneration, float chanceOfDirectionalSpread, float chanceOfSpreadRadius2,
                         float chanceOfSpreadRadius3) implements FeatureConfiguration {
        public static final Codec<Config> CODEC = RecordCodecBuilder.create(i -> i.group(
                BlockState.CODEC.fieldOf("base_block").forGetter(Config::baseBlock),
                BlockState.CODEC.fieldOf("pointed_block").forGetter(Config::pointedBlock),
                RegistryCodecs.homogeneousList(Registries.BLOCK).fieldOf("replaceable_blocks").forGetter(Config::replaceableBlocks),
                Codec.floatRange(0.0F, 1.0F).optionalFieldOf("chance_of_taller_generation", 0.2F).forGetter(Config::chanceOfTallerGeneration),
                Codec.floatRange(0.0F, 1.0F).optionalFieldOf("chance_of_directional_spread", 0.7F).forGetter(Config::chanceOfDirectionalSpread),
                Codec.floatRange(0.0F, 1.0F).optionalFieldOf("chance_of_spread_radius2", 0.5F).forGetter(Config::chanceOfSpreadRadius2),
                Codec.floatRange(0.0F, 1.0F).optionalFieldOf("chance_of_spread_radius3", 0.5F).forGetter(Config::chanceOfSpreadRadius3)
        ).apply(i, Config::new));
    }
}
