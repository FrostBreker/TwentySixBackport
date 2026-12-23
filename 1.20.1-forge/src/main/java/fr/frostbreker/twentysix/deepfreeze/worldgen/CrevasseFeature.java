package fr.frostbreker.twentysix.deepfreeze.worldgen;

import com.mojang.serialization.Codec;
import fr.frostbreker.twentysix.common.TwentySixConfig;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * 26.4 crevasse: a twisting crack in the ice cave floor, partly filled with water and covered with brittle ice.
 * Rewritten for 1.21.1 from the 26.4 algorithm (05 §4.1).
 */
public class CrevasseFeature extends Feature<CrevasseFeature.Config> {
    private static final int MAX_STEP_HEIGHT_DIFFERENCE = 1;

    public CrevasseFeature() {
        super(Config.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<Config> context) {
        if (!TwentySixConfig.get(TwentySixConfig.DF_ENABLE_CREVASSES, true)) {
            return false;
        }
        Config c = context.config();
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos pos = context.origin();
        int carveDepth = c.carveDepth.sample(random);
        if (pos.getY() <= level.getMinBuildHeight() + carveDepth) {
            return false;
        }
        int branchLength = c.maxLength / 2;
        float yaw = random.nextFloat() * (float) Math.PI * 2.0F;
        int fillDepth = c.fillDepth.sample(random);
        Long2ObjectOpenHashMap<CarveColumn> columns = new Long2ObjectOpenHashMap<>(50);
        for (int branch = 0; branch < 2; branch++) {
            appendBranchColumns(c, columns, level, pos, branchLength, carveDepth, yaw + branch * (float) Math.PI, random);
        }
        removeDisconnectedColumns(columns, pos);
        if (columns.size() < c.minFootprint) {
            return false;
        }
        int fillLevel = getFillLevel(columns, pos.getY(), fillDepth);
        for (CarveColumn column : columns.values().stream().sorted().toList()) {
            carveColumn(c, level, columns, column, fillLevel, random);
        }
        return true;
    }

    private static boolean wouldExposeSideLiquid(WorldGenLevel level, BlockPos pos) {
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            if (!level.getFluidState(pos.relative(direction)).isEmpty()) {
                return true;
            }
        }
        return false;
    }

    private static Optional<Surface> findCarvableSurface(Config c, WorldGenLevel level, BlockPos center, int searchRange) {
        BlockPos top = center.above(searchRange / 2);
        boolean airAbove = level.getBlockState(top.above()).isAir();
        int minY = Math.max(level.getMinBuildHeight(), top.getY() - searchRange);
        BlockPos.MutableBlockPos cursor = top.mutable();
        while (cursor.getY() >= minY) {
            BlockState state = level.getBlockState(cursor);
            if (c.carvableBlocks.test(level, cursor) && airAbove) {
                return Optional.of(new Surface(cursor.immutable(), state));
            }
            airAbove = state.isAir();
            cursor.move(Direction.DOWN);
        }
        return Optional.empty();
    }

    @Nullable
    private static CarveColumn findColumn(Long2ObjectOpenHashMap<CarveColumn> columns, int x, int z) {
        return columns.getOrDefault(ChunkPos.asLong(x, z), null);
    }

    private static int getFillLevel(Long2ObjectOpenHashMap<CarveColumn> columns, int originSurfaceY, int fillDepth) {
        CarveColumn lowest = columns.values().stream().min(Comparator.comparingInt(col -> col.surfacePos.getY())).get();
        return Math.min(originSurfaceY - fillDepth, lowest.surfacePos.getY() - 1);
    }

    private static boolean hasSteepNeighbor(Long2ObjectOpenHashMap<CarveColumn> columns, CarveColumn column) {
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            BlockPos next = column.surfacePos.relative(direction);
            CarveColumn neighbour = findColumn(columns, next.getX(), next.getZ());
            if (neighbour != null && Math.abs(column.surfacePos.getY() - neighbour.surfacePos.getY()) > MAX_STEP_HEIGHT_DIFFERENCE) {
                return true;
            }
        }
        return false;
    }

    private static void removeDisconnectedColumns(Long2ObjectOpenHashMap<CarveColumn> columns, BlockPos origin) {
        CarveColumn start = findColumn(columns, origin.getX(), origin.getZ());
        if (start == null || hasSteepNeighbor(columns, start)) {
            columns.clear();
            return;
        }
        List<CarveColumn> kept = new ArrayList<>();
        LongSet seen = new LongOpenHashSet();
        kept.add(start);
        seen.add(ChunkPos.asLong(origin.getX(), origin.getZ()));
        for (int i = 0; i < kept.size(); i++) {
            CarveColumn current = kept.get(i);
            for (Direction direction : Direction.Plane.HORIZONTAL) {
                BlockPos next = current.surfacePos.relative(direction);
                CarveColumn neighbour = findColumn(columns, next.getX(), next.getZ());
                if (neighbour != null) {
                    long key = ChunkPos.asLong(next.getX(), next.getZ());
                    if (!seen.contains(key) && !hasSteepNeighbor(columns, neighbour)) {
                        kept.add(neighbour);
                        seen.add(key);
                    }
                }
            }
        }
        columns.clear();
        for (CarveColumn column : kept) {
            columns.put(ChunkPos.asLong(column.surfacePos.getX(), column.surfacePos.getZ()), column);
        }
    }

    private static void appendBranchColumns(Config c, Long2ObjectOpenHashMap<CarveColumn> columns, WorldGenLevel level, BlockPos origin,
                                            int branchLength, int carveDepth, float yaw, RandomSource random) {
        double x = origin.getX();
        double z = origin.getZ();
        int y = origin.getY();
        float turn = 0.0F;
        for (int step = 0; step < branchLength; step++) {
            x += Math.cos(yaw);
            z += Math.sin(yaw);
            float gaussian = (float) random.nextGaussian();
            float scale = random.nextFloat();
            turn = turn * 0.5F + gaussian * scale * c.twistiness;
            yaw += turn * c.turnFactor;
            int cx = Mth.floor(x);
            int cz = Mth.floor(z);
            Optional<Surface> cursorSurface = findCarvableSurface(c, level, new BlockPos(cx, y, cz), c.cursorSurfaceSearchRange);
            if (cursorSurface.isEmpty()) {
                continue;
            }
            float progress = (float) step / branchLength;
            float taper = 1.0F - progress * c.tapering;
            float width = Math.max(c.maxWidth * 0.5F * taper, 0.5F);
            float widthSqr = Mth.square(width);
            int depth = Math.max((int) (carveDepth * taper), 1);
            int reach = Mth.ceil(width);
            for (int bx = cx - reach; bx <= cx + reach; bx++) {
                for (int bz = cz - reach; bz <= cz + reach; bz++) {
                    int dx = bx - cx;
                    int dz = bz - cz;
                    if ((float) (dx * dx + dz * dz) > widthSqr) {
                        continue;
                    }
                    long key = ChunkPos.asLong(bx, bz);
                    if (columns.containsKey(key)) {
                        continue;
                    }
                    Optional<Surface> surface = findCarvableSurface(c, level, new BlockPos(bx, cursorSurface.get().pos.getY(), bz), c.columnSurfaceSearchRange);
                    if (surface.isEmpty()) {
                        continue;
                    }
                    int count = 1;
                    BlockPos.MutableBlockPos below = surface.get().pos.mutable().move(Direction.DOWN);
                    while (count < depth && c.carvableBlocks.test(level, below)) {
                        below.move(Direction.DOWN);
                        count++;
                    }
                    columns.put(key, new CarveColumn(surface.get().pos, surface.get().block, count - 1));
                }
            }
            y = cursorSurface.get().pos.getY();
        }
    }

    private static void sealExternalSides(Config c, WorldGenLevel level, Long2ObjectOpenHashMap<CarveColumn> columns, CarveColumn column,
                                          BlockPos pos, Block placementBlock) {
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            BlockPos side = pos.relative(direction);
            if (c.acceptableBarrier.test(level, side)) {
                continue;
            }
            CarveColumn neighbour = findColumn(columns, side.getX(), side.getZ());
            if ((neighbour == null || !neighbour.containsY(pos.getY())) && !level.getBlockState(side).is(placementBlock)) {
                level.setBlock(side, column.originalSurfaceBlock, Block.UPDATE_CLIENTS);
            }
        }
    }

    private static void sealFilledBottom(Config c, WorldGenLevel level, CarveColumn column, BlockPos pos, Block fillBlock) {
        BlockPos below = pos.below();
        if (!c.acceptableBarrier.test(level, below) && !level.getBlockState(below).is(fillBlock)) {
            level.setBlock(below, column.originalSurfaceBlock, Block.UPDATE_CLIENTS);
        }
    }

    private static void carveColumn(Config c, WorldGenLevel level, Long2ObjectOpenHashMap<CarveColumn> columns, CarveColumn column,
                                    int fillLevel, RandomSource random) {
        BlockState air = Blocks.AIR.defaultBlockState();
        int bottom = column.getBottomY();
        boolean carved = false;
        BlockPos.MutableBlockPos cursor = column.surfacePos.mutable();
        while (cursor.getY() >= bottom) {
            BlockState fill = c.fillBlock.getState(random, cursor);
            boolean filled = cursor.getY() <= fillLevel;
            if (!filled && wouldExposeSideLiquid(level, cursor)) {
                break;
            }
            Block block = filled ? fill.getBlock() : air.getBlock();
            sealExternalSides(c, level, columns, column, cursor, block);
            level.setBlock(cursor, filled ? fill : air, Block.UPDATE_CLIENTS);
            if (filled && cursor.getY() == bottom) {
                sealFilledBottom(c, level, column, cursor, block);
            }
            carved = true;
            cursor.move(Direction.DOWN);
        }
        if (carved) {
            level.setBlock(column.surfacePos, c.surfaceBlock.getState(random, column.surfacePos), Block.UPDATE_CLIENTS);
        }
    }

    public record Config(int maxWidth, int maxLength, int minFootprint, int cursorSurfaceSearchRange, int columnSurfaceSearchRange,
                         float twistiness, float tapering, float turnFactor, IntProvider carveDepth, IntProvider fillDepth,
                         BlockStateProvider surfaceBlock, BlockStateProvider fillBlock, BlockPredicate carvableBlocks,
                         BlockPredicate acceptableBarrier) implements FeatureConfiguration {
        public static final Codec<Config> CODEC = RecordCodecBuilder.create(i -> i.group(
                Codec.intRange(2, 8).fieldOf("max_width").forGetter(Config::maxWidth),
                Codec.intRange(4, 16).fieldOf("max_length").forGetter(Config::maxLength),
                Codec.intRange(1, 32).fieldOf("min_footprint").forGetter(Config::minFootprint),
                ExtraCodecs.POSITIVE_INT.fieldOf("cursor_surface_search_range").forGetter(Config::cursorSurfaceSearchRange),
                ExtraCodecs.POSITIVE_INT.fieldOf("column_surface_search_range").forGetter(Config::columnSurfaceSearchRange),
                Codec.floatRange(0.0F, 16.0F).fieldOf("twistiness").forGetter(Config::twistiness),
                Codec.floatRange(0.0F, 1.0F).fieldOf("tapering").forGetter(Config::tapering),
                Codec.floatRange(0.0F, 1.0F).fieldOf("turn_factor").forGetter(Config::turnFactor),
                IntProvider.POSITIVE_CODEC.fieldOf("carve_depth").forGetter(Config::carveDepth),
                IntProvider.POSITIVE_CODEC.fieldOf("fill_depth").forGetter(Config::fillDepth),
                BlockStateProvider.CODEC.fieldOf("surface_block").forGetter(Config::surfaceBlock),
                BlockStateProvider.CODEC.fieldOf("fill_block").forGetter(Config::fillBlock),
                BlockPredicate.CODEC.fieldOf("carvable_blocks").forGetter(Config::carvableBlocks),
                BlockPredicate.CODEC.fieldOf("acceptable_barrier").forGetter(Config::acceptableBarrier)
        ).apply(i, Config::new));
    }

    private record CarveColumn(BlockPos surfacePos, BlockState originalSurfaceBlock, int depth) implements Comparable<CarveColumn> {
        int getBottomY() {
            return this.surfacePos.getY() - this.depth;
        }

        boolean containsY(int y) {
            return y >= this.getBottomY() && y <= this.surfacePos.getY();
        }

        @Override
        public int compareTo(CarveColumn other) {
            int dx = this.surfacePos.getX() - other.surfacePos.getX();
            return dx == 0 ? this.surfacePos.getZ() - other.surfacePos.getZ() : dx;
        }
    }

    private record Surface(BlockPos pos, BlockState block) {
    }
}
