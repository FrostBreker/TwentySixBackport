package fr.frostbreker.twentysix.common.worldgen;

import com.github.bsideup.jabel.Desugar;
import com.google.gson.JsonObject;
import fr.frostbreker.twentysix.common.gen.BlockSet;
import fr.frostbreker.twentysix.common.gen.FeaturePlaceContext;
import fr.frostbreker.twentysix.common.gen.GenFeature;
import fr.frostbreker.twentysix.common.gen.Gen;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.Direction;
import java.util.Random;
import net.minecraft.world.IWorld;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;

import java.util.Optional;

/**
 * 26.x "speleothem" feature: PointedDripstoneFeature with configurable base and pointed blocks.
 */
public class SpeleothemFeature extends GenFeature<SpeleothemFeature.Config> {
    public SpeleothemFeature() {
        super(Config::parse);
    }

    @Override
    public boolean place(FeaturePlaceContext<Config> context) {
        IWorld level = context.level();
        BlockPos origin = context.origin();
        Random random = context.random();
        Config config = context.config();
        Block base = config.baseBlock().getBlock();
        Optional<Direction> tip = getTipDirection(level, origin, random, base, config.replaceableBlocks());
        if (!tip.isPresent()) {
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

    private static Optional<Direction> getTipDirection(IWorld level, BlockPos pos, Random random, Block base,
                                                       BlockSet replaceable) {
        boolean above = SpeleothemUtils.isBase(level.getBlockState(pos.above()), base, replaceable);
        boolean below = SpeleothemUtils.isBase(level.getBlockState(pos.below()), base, replaceable);
        if (above && below) {
            return Optional.of(random.nextBoolean() ? Direction.DOWN : Direction.UP);
        } else if (above) {
            return Optional.of(Direction.DOWN);
        }
        return below ? Optional.of(Direction.UP) : Optional.empty();
    }

    private static void createPatchOfBaseBlocks(IWorld level, Random random, BlockPos pos, Config config) {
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

    @Desugar
    public record Config(BlockState baseBlock, BlockState pointedBlock, BlockSet replaceableBlocks,
                         float chanceOfTallerGeneration, float chanceOfDirectionalSpread, float chanceOfSpreadRadius2,
                         float chanceOfSpreadRadius3) {
        /** Reads the config of the later versions' feature file. */
        static Config parse(JsonObject o) {
            return new Config(Gen.state(o.get("base_block")),
                    Gen.state(o.get("pointed_block")),
                    BlockSet.parse(o.get("replaceable_blocks")),
                    Gen.getFloat(o, "chance_of_taller_generation", 0.2F),
                    Gen.getFloat(o, "chance_of_directional_spread", 0.7F),
                    Gen.getFloat(o, "chance_of_spread_radius2", 0.5F),
                    Gen.getFloat(o, "chance_of_spread_radius3", 0.5F));
        }
    }
}
