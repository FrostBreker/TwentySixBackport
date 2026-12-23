package fr.frostbreker.twentysix.wildernessbound.worldgen;

import com.github.bsideup.jabel.Desugar;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import fr.frostbreker.twentysix.common.gen.BlockPredicate;
import fr.frostbreker.twentysix.common.gen.FeaturePlaceContext;
import fr.frostbreker.twentysix.common.gen.GenFeature;
import fr.frostbreker.twentysix.common.gen.IntProvider;
import fr.frostbreker.twentysix.common.gen.StateProvider;
import fr.frostbreker.twentysix.common.gen.TreeDecorators;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.LeavesBlock;
import net.minecraft.block.RotatedPillarBlock;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Direction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.ISeedReader;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Poplar tree (04 §3): the straight trunk with one to four short branches of 26.4.1 PoplarTrunkPlacer and the rhombus rows
 * with side holes and inner logs of PoplarFoliagePlacer.
 */
public class PoplarTreeFeature extends GenFeature<PoplarTreeFeature.Config> {
    public PoplarTreeFeature() {
        super(Config::parse);
    }

    /** The values of the feature file that the poplar uses. */
    @Desugar
    public record Config(StateProvider trunk, StateProvider foliage, int baseHeight, int heightRandA, int heightRandB,
                         IntProvider trunkHeightAboveBranches, IntProvider branchAmount, IntProvider foliageRadius,
                         IntProvider foliageOffset, IntProvider foliageHeight, float sideHoleChance, JsonArray decorators) {
        static Config parse(JsonObject o) {
            JsonObject trunk = o.getAsJsonObject("trunk_placer");
            JsonObject foliage = o.getAsJsonObject("foliage_placer");
            return new Config(StateProvider.parse(o.get("trunk_provider")), StateProvider.parse(o.get("foliage_provider")),
                    trunk.get("base_height").getAsInt(), trunk.get("height_rand_a").getAsInt(), trunk.get("height_rand_b").getAsInt(),
                    IntProvider.parse(trunk.get("trunk_height_above_branches")), IntProvider.parse(trunk.get("branch_amount")),
                    IntProvider.parse(foliage.get("radius")), IntProvider.parse(foliage.get("offset")),
                    IntProvider.parse(foliage.get("height")), foliage.get("side_hole_chance").getAsFloat(), o.getAsJsonArray("decorators"));
        }
    }

    @Override
    public boolean place(FeaturePlaceContext<Config> context) {
        return new Tree(context.level(), context.random(), context.config()).grow(context.origin());
    }

    private static boolean isFree(ISeedReader level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return state.isAir() || state.is(BlockTags.LEAVES) || state.getMaterial().isReplaceable() || state.is(Blocks.WATER)
                || state.getBlock() instanceof net.minecraft.block.SaplingBlock;
    }

    private static final class Tree {
        private final ISeedReader level;
        private final Random random;
        private final Config config;
        private final Map<BlockPos, BlockState> logs = new HashMap<>();
        private final Map<BlockPos, BlockState> leaves = new HashMap<>();

        private Tree(ISeedReader level, Random random, Config config) {
            this.level = level;
            this.random = random;
            this.config = config;
        }

        private boolean grow(BlockPos origin) {
            Config c = this.config;
            int height = c.baseHeight() + this.random.nextInt(c.heightRandA() + 1) + this.random.nextInt(c.heightRandB() + 1);
            int foliageHeight = c.foliageHeight().sample(this.random);
            int radius = c.foliageRadius().sample(this.random);
            if (origin.getY() < 1 || origin.getY() + height + 1 > 255 || !isSoil(this.level.getBlockState(origin.below()))) {
                return false;
            }
            for (int y = 0; y <= height + 1; y++) {
                int size = y < 1 ? 0 : 2;
                for (int dx = -size; dx <= size; dx++) {
                    for (int dz = -size; dz <= size; dz++) {
                        BlockPos pos = origin.offset(dx, y, dz);
                        if (!isFree(this.level, pos) && !this.level.getBlockState(pos).is(BlockTags.LOGS)) {
                            return false;
                        }
                    }
                }
            }
            this.level.setBlock(origin.below(), Blocks.DIRT.defaultBlockState(), 19);
            int branchesHeight = height - c.trunkHeightAboveBranches().sample(this.random);
            this.trunk(origin, height, branchesHeight);
            this.foliage(origin.above(branchesHeight + c.foliageOffset().sample(this.random)), foliageHeight, radius - 1);
            this.logs.forEach((pos, state) -> this.level.setBlock(pos, state, 19));
            this.placeLeaves();
            List<BlockPos> sorted = new ArrayList<>(this.logs.keySet());
            sorted.sort(java.util.Comparator.<BlockPos>comparingInt(BlockPos::getY).thenComparing(java.util.Comparator.naturalOrder()));
            TreeDecorators.place(c.decorators(), this.level, this.random, sorted);
            return true;
        }

        private static boolean isSoil(BlockState state) {
            Block block = state.getBlock();
            return block == Blocks.GRASS_BLOCK || block == Blocks.DIRT || block == Blocks.COARSE_DIRT || block == Blocks.PODZOL
                    || block == Blocks.FARMLAND || block == Blocks.MYCELIUM;
        }

        private void trunk(BlockPos origin, int height, int branchesHeight) {
            for (int y = 0; y < height; y++) {
                this.log(origin.above(y), Direction.Axis.Y);
                if (branchesHeight - 1 == y) {
                    List<Direction> directions = new ArrayList<>();
                    for (Direction direction : Direction.Plane.HORIZONTAL) {
                        directions.add(direction);
                    }
                    Collections.shuffle(directions, this.random);
                    int branches = this.config.branchAmount().sample(this.random);
                    for (int i = 0; i < branches; i++) {
                        this.log(origin.above(y).relative(directions.get(i)), directions.get(i).getAxis());
                    }
                }
            }
        }

        private void log(BlockPos pos, Direction.Axis axis) {
            if (isFree(this.level, pos)) {
                this.logs.put(pos, this.config.trunk().getState(this.random, pos).setValue(RotatedPillarBlock.AXIS, axis));
            }
        }

        private void foliage(BlockPos pos, int h, int r) {
            boolean flip = this.random.nextBoolean();
            this.row(pos, r - 2, h - 1, h, flip);
            this.row(pos, r - 1, h - 2, h, flip);
            this.row(pos, r - 1, h - 3, h, flip);
            for (int y = h - 4; y >= 1; --y) {
                this.row(pos, r, y, h, flip);
            }
            this.innerLogs(pos, r, h - 4, h, flip);
            this.row(pos, r - 1, 0, h, flip);
            this.row(pos, MathHelper.clamp(r - 2, 1, 2), -1, h, flip);
        }

        private void row(BlockPos origin, int r, int y, int h, boolean flip) {
            boolean partial = isPartialRow(h, y);
            for (int dx = -r; dx <= r; ++dx) {
                for (int dz = -r; dz <= r; ++dz) {
                    int absDx = Math.abs(dx);
                    int absDz = Math.abs(dz);
                    if (partial && (absDx == r || absDz == r)) {
                        continue;
                    }
                    int hole = this.random.nextFloat() <= this.config.sideHoleChance() ? 1 : 0;
                    BlockPos pos = origin.offset(dx, y, dz);
                    if (isWithinRhombus(r, absDx, absDz, cornerBlocksToCut(dx, dz, r, partial, flip), hole)
                            && !this.logs.containsKey(pos) && isFree(this.level, pos)) {
                        this.leaves.put(pos, this.config.foliage().getState(this.random, pos));
                    }
                }
            }
        }

        private void innerLogs(BlockPos origin, int r, int y, int h, boolean flip) {
            for (int dx = -r; dx <= r; ++dx) {
                for (int dz = -r; dz <= r; ++dz) {
                    int absDx = Math.abs(dx);
                    int absDz = Math.abs(dz);
                    BlockPos pos = origin.offset(dx, y, dz);
                    if (isWithinRhombus(r, absDx, absDz, cornerBlocksToCut(dx, dz, r, isPartialRow(h, y), flip), 2)
                            && (absDz == 0 && r - absDx >= 4 || absDx == 0 && r - absDz >= 4) && this.leaves.remove(pos) != null) {
                        this.log(pos, absDz == 0 ? Direction.Axis.X : Direction.Axis.Z);
                    }
                }
            }
        }

        private static int cornerBlocksToCut(int dx, int dz, int r, boolean partial, boolean flip) {
            boolean small = flip ? dx > 0 && dz > 0 || dz < 0 && dx < 0 : dx > 0 && dz < 0 || dz > 0 && dx < 0;
            return small ? r - 1 : partial ? r + 1 : r;
        }

        private static boolean isWithinRhombus(int r, int absDx, int absDz, int corners, int extraRemoval) {
            return absDx + absDz <= r * 2 - (corners + extraRemoval);
        }

        private static boolean isPartialRow(int foliageHeight, int y) {
            return foliageHeight - 1 == y || foliageHeight - 2 == y;
        }

        /** Places the leaves with their distance to the nearest log. */
        private void placeLeaves() {
            Map<BlockPos, Integer> distances = new HashMap<>();
            Deque<BlockPos> queue = new ArrayDeque<>();
            for (BlockPos log : this.logs.keySet()) {
                distances.put(log, 0);
                queue.add(log);
            }
            while (!queue.isEmpty()) {
                BlockPos pos = queue.remove();
                int next = distances.get(pos) + 1;
                for (Direction direction : Direction.values()) {
                    BlockPos side = pos.relative(direction);
                    if (next < 7 && this.leaves.containsKey(side) && !distances.containsKey(side)) {
                        distances.put(side, next);
                        queue.add(side);
                    }
                }
            }
            this.leaves.forEach((pos, state) -> this.level.setBlock(pos,
                    state.setValue(LeavesBlock.DISTANCE, distances.getOrDefault(pos, 7)), 19));
        }
    }
}
