package fr.frostbreker.twentysix.deepfreeze.worldgen;

import com.github.bsideup.jabel.Desugar;
import com.google.gson.JsonObject;
import fr.frostbreker.twentysix.common.TwentySixConfig;
import fr.frostbreker.twentysix.common.compat.C;
import fr.frostbreker.twentysix.common.gen.BlockPredicate;
import fr.frostbreker.twentysix.common.gen.FeaturePlaceContext;
import fr.frostbreker.twentysix.common.gen.GenFeature;
import fr.frostbreker.twentysix.common.gen.IntProvider;
import fr.frostbreker.twentysix.common.gen.StateProvider;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import javax.annotation.Nullable;

/**
 * 26.4 crevasse: a twisting crack in the ice cave floor, partly filled with water and covered with brittle ice.
 * Rewritten for 1.21.1 from the 26.4 algorithm (05 §4.1).
 */
public class CrevasseFeature extends GenFeature<CrevasseFeature.Config> {
    private static final int MAX_STEP_HEIGHT_DIFFERENCE = 1;

    public CrevasseFeature() {
        super(Config::parse);
    }

    @Override
    public boolean place(FeaturePlaceContext<Config> context) {
        if (!TwentySixConfig.get(TwentySixConfig.DF_ENABLE_CREVASSES, true)) {
            return false;
        }
        Config c = context.config();
        World level = context.level();
        Random random = context.random();
        BlockPos pos = context.origin();
        int carveDepth = c.carveDepth.sample(random);
        if (pos.getY() <= 0 + carveDepth) {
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
        for (CarveColumn column : columns.values().stream().sorted().collect(java.util.stream.Collectors.toList())) {
            carveColumn(c, level, columns, column, fillLevel, random);
        }
        return true;
    }

    private static boolean wouldExposeSideLiquid(World level, BlockPos pos) {
        for (EnumFacing direction : EnumFacing.Plane.HORIZONTAL) {
            if (!C.getFluidState(level, pos.offset(direction)).isEmpty()) {
                return true;
            }
        }
        return false;
    }

    private static Optional<Surface> findCarvableSurface(Config c, World level, BlockPos center, int searchRange) {
        BlockPos top = center.up(searchRange / 2);
        boolean airAbove = C.isAir(level.getBlockState(top.up()));
        int minY = Math.max(0, top.getY() - searchRange);
        BlockPos.MutableBlockPos cursor = C.mutable(top);
        while (cursor.getY() >= minY) {
            IBlockState state = level.getBlockState(cursor);
            if (c.carvableBlocks.test(level, cursor) && airAbove) {
                return Optional.of(new Surface(cursor.toImmutable(), state));
            }
            airAbove = C.isAir(state);
            cursor.move(EnumFacing.DOWN);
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
        for (EnumFacing direction : EnumFacing.Plane.HORIZONTAL) {
            BlockPos next = column.surfacePos.offset(direction);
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
            for (EnumFacing direction : EnumFacing.Plane.HORIZONTAL) {
                BlockPos next = current.surfacePos.offset(direction);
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

    private static void appendBranchColumns(Config c, Long2ObjectOpenHashMap<CarveColumn> columns, World level, BlockPos origin,
                                            int branchLength, int carveDepth, float yaw, Random random) {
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
            int cx = MathHelper.floor(x);
            int cz = MathHelper.floor(z);
            Optional<Surface> cursorSurface = findCarvableSurface(c, level, new BlockPos(cx, y, cz), c.cursorSurfaceSearchRange);
            if (!cursorSurface.isPresent()) {
                continue;
            }
            float progress = (float) step / branchLength;
            float taper = 1.0F - progress * c.tapering;
            float width = Math.max(c.maxWidth * 0.5F * taper, 0.5F);
            float widthSqr = width * width;
            int depth = Math.max((int) (carveDepth * taper), 1);
            int reach = MathHelper.ceil(width);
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
                    if (!surface.isPresent()) {
                        continue;
                    }
                    int count = 1;
                    BlockPos.MutableBlockPos below = C.mutable(surface.get().pos).move(EnumFacing.DOWN);
                    while (count < depth && c.carvableBlocks.test(level, below)) {
                        below.move(EnumFacing.DOWN);
                        count++;
                    }
                    columns.put(key, new CarveColumn(surface.get().pos, surface.get().block, count - 1));
                }
            }
            y = cursorSurface.get().pos.getY();
        }
    }

    private static void sealExternalSides(Config c, World level, Long2ObjectOpenHashMap<CarveColumn> columns, CarveColumn column,
                                          BlockPos pos, Block placementBlock) {
        for (EnumFacing direction : EnumFacing.Plane.HORIZONTAL) {
            BlockPos side = pos.offset(direction);
            if (c.acceptableBarrier.test(level, side)) {
                continue;
            }
            CarveColumn neighbour = findColumn(columns, side.getX(), side.getZ());
            if ((neighbour == null || !neighbour.containsY(pos.getY())) && !C.is(level.getBlockState(side), placementBlock)) {
                level.setBlockState(side, column.originalSurfaceBlock, 2 | 16);
            }
        }
    }

    private static void sealFilledBottom(Config c, World level, CarveColumn column, BlockPos pos, Block fillBlock) {
        BlockPos below = pos.down();
        if (!c.acceptableBarrier.test(level, below) && !C.is(level.getBlockState(below), fillBlock)) {
            level.setBlockState(below, column.originalSurfaceBlock, 2 | 16);
        }
    }

    private static void carveColumn(Config c, World level, Long2ObjectOpenHashMap<CarveColumn> columns, CarveColumn column,
                                    int fillLevel, Random random) {
        IBlockState air = Blocks.AIR.getDefaultState();
        int bottom = column.getBottomY();
        boolean carved = false;
        BlockPos.MutableBlockPos cursor = C.mutable(column.surfacePos);
        while (cursor.getY() >= bottom) {
            IBlockState fill = c.fillBlock.getState(random, cursor);
            boolean filled = cursor.getY() <= fillLevel;
            if (!filled && wouldExposeSideLiquid(level, cursor)) {
                break;
            }
            Block block = filled ? fill.getBlock() : air.getBlock();
            sealExternalSides(c, level, columns, column, cursor, block);
            level.setBlockState(cursor, filled ? fill : air, 2 | 16);
            if (filled && cursor.getY() == bottom) {
                sealFilledBottom(c, level, column, cursor, block);
            }
            carved = true;
            cursor.move(EnumFacing.DOWN);
        }
        if (carved) {
            level.setBlockState(column.surfacePos, c.surfaceBlock.getState(random, column.surfacePos), 2 | 16);
        }
    }

    @Desugar
    public record Config(int maxWidth, int maxLength, int minFootprint, int cursorSurfaceSearchRange, int columnSurfaceSearchRange,
                         float twistiness, float tapering, float turnFactor, IntProvider carveDepth, IntProvider fillDepth,
                         StateProvider surfaceBlock, StateProvider fillBlock, BlockPredicate carvableBlocks,
                         BlockPredicate acceptableBarrier) {
        /** Reads the config of the later versions' feature file. */
        static Config parse(JsonObject o) {
            return new Config(o.get("max_width").getAsInt(),
                    o.get("max_length").getAsInt(),
                    o.get("min_footprint").getAsInt(),
                    o.get("cursor_surface_search_range").getAsInt(),
                    o.get("column_surface_search_range").getAsInt(),
                    o.get("twistiness").getAsFloat(),
                    o.get("tapering").getAsFloat(),
                    o.get("turn_factor").getAsFloat(),
                    IntProvider.parse(o.get("carve_depth")),
                    IntProvider.parse(o.get("fill_depth")),
                    StateProvider.parse(o.get("surface_block")),
                    StateProvider.parse(o.get("fill_block")),
                    BlockPredicate.parse(o.get("carvable_blocks")),
                    BlockPredicate.parse(o.get("acceptable_barrier")));
        }
    }

    @Desugar
    private record CarveColumn(BlockPos surfacePos, IBlockState originalSurfaceBlock, int depth) implements Comparable<CarveColumn> {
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

    @Desugar
    private record Surface(BlockPos pos, IBlockState block) {
    }
}
