package fr.frostbreker.twentysix.common.worldgen;

import com.github.bsideup.jabel.Desugar;
import com.google.gson.JsonObject;
import fr.frostbreker.twentysix.common.gen.BlockSet;
import fr.frostbreker.twentysix.common.gen.FeaturePlaceContext;
import fr.frostbreker.twentysix.common.gen.Gen;
import fr.frostbreker.twentysix.common.gen.GenFeature;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.Optional;
import java.util.Random;

/**
 * 26.x "speleothem" feature: PointedDripstoneFeature with configurable base and pointed blocks.
 */
public class SpeleothemFeature extends GenFeature<SpeleothemFeature.Config> {
    public SpeleothemFeature() {
        super(Config::parse);
    }

    @Override
    public boolean place(FeaturePlaceContext<Config> context) {
        World level = context.level();
        BlockPos origin = context.origin();
        Random random = context.random();
        Config config = context.config();
        Block base = config.baseBlock().getBlock();
        Optional<EnumFacing> tip = getTipDirection(level, origin, random, base, config.replaceableBlocks());
        if (!tip.isPresent()) {
            return false;
        }
        BlockPos root = origin.offset(tip.get().getOpposite());
        createPatchOfBaseBlocks(level, random, root, config);
        int height = random.nextFloat() < config.chanceOfTallerGeneration()
                && SpeleothemUtils.isEmptyOrWater(level.getBlockState(origin.offset(tip.get()))) ? 2 : 1;
        SpeleothemUtils.growSpeleothem(level, origin, tip.get(), height, false, base, config.pointedBlock().getBlock(),
                config.replaceableBlocks(), SpeleothemUtils.BaseBlockTransformer.NONE);
        return true;
    }

    private static Optional<EnumFacing> getTipDirection(World level, BlockPos pos, Random random, Block base,
                                                       BlockSet replaceable) {
        boolean above = SpeleothemUtils.isBase(level.getBlockState(pos.up()), base, replaceable);
        boolean below = SpeleothemUtils.isBase(level.getBlockState(pos.down()), base, replaceable);
        if (above && below) {
            return Optional.of(random.nextBoolean() ? EnumFacing.DOWN : EnumFacing.UP);
        } else if (above) {
            return Optional.of(EnumFacing.DOWN);
        }
        return below ? Optional.of(EnumFacing.UP) : Optional.empty();
    }

    private static void createPatchOfBaseBlocks(World level, Random random, BlockPos pos, Config config) {
        Block base = config.baseBlock().getBlock();
        SpeleothemUtils.placeBaseBlockIfPossible(level, pos, base, config.replaceableBlocks());
        for (EnumFacing direction : EnumFacing.Plane.HORIZONTAL) {
            if (random.nextFloat() > config.chanceOfDirectionalSpread()) {
                continue;
            }
            BlockPos pos1 = pos.offset(direction);
            SpeleothemUtils.placeBaseBlockIfPossible(level, pos1, base, config.replaceableBlocks());
            if (random.nextFloat() > config.chanceOfSpreadRadius2()) {
                continue;
            }
            BlockPos pos2 = pos1.offset(EnumFacing.random(random));
            SpeleothemUtils.placeBaseBlockIfPossible(level, pos2, base, config.replaceableBlocks());
            if (random.nextFloat() > config.chanceOfSpreadRadius3()) {
                continue;
            }
            SpeleothemUtils.placeBaseBlockIfPossible(level, pos2.offset(EnumFacing.random(random)), base, config.replaceableBlocks());
        }
    }

    @Desugar
    public record Config(IBlockState baseBlock, IBlockState pointedBlock, BlockSet replaceableBlocks,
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
