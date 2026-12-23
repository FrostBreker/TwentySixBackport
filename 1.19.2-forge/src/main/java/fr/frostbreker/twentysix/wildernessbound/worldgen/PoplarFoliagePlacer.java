package fr.frostbreker.twentysix.wildernessbound.worldgen;

import java.util.function.BiConsumer;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacerType;

import java.util.function.Function;

/**
 * Poplar canopy (04 §3.3, 26.4.1 PoplarFoliagePlacer): rhombus rows with random side holes and horizontal logs in
 * the middle of the canopy.
 */
public class PoplarFoliagePlacer extends FoliagePlacer {
    public static final Codec<PoplarFoliagePlacer> CODEC = RecordCodecBuilder.create(i -> foliagePlacerParts(i).and(i.group(
            IntProvider.codec(5, 16).fieldOf("height").forGetter(p -> p.height),
            Codec.floatRange(0.0F, 1.0F).fieldOf("side_hole_chance").forGetter(p -> p.sideHoleChance))).apply(i, PoplarFoliagePlacer::new));
    private final IntProvider height;
    private final float sideHoleChance;

    public PoplarFoliagePlacer(IntProvider radius, IntProvider offset, IntProvider height, float sideHoleChance) {
        super(radius, offset);
        this.height = height;
        this.sideHoleChance = sideHoleChance;
    }

    @Override
    protected FoliagePlacerType<?> type() {
        return WBWorldgen.POPLAR_FOLIAGE_PLACER.get();
    }

    @Override
    protected void createFoliage(LevelSimulatedReader level, BiConsumer<BlockPos, BlockState> setter, RandomSource random, TreeConfiguration config,
                                 int maxFreeTreeHeight, FoliageAttachment attachment, int foliageHeight, int foliageRadius, int offset) {
        boolean doubleTrunk = attachment.doubleTrunk();
        BlockPos pos = attachment.pos().above(offset);
        int r = foliageRadius + attachment.radiusOffset() - 1;
        boolean flip = random.nextBoolean();
        // 1.21.1 FoliageAttachment has no foliage height offset (26.x: 0 for the poplar).
        int h = foliageHeight;
        this.placeLeavesRow(level, setter, random, config, pos, r - 2, h - 1, doubleTrunk, h, flip);
        this.placeLeavesRow(level, setter, random, config, pos, r - 1, h - 2, doubleTrunk, h, flip);
        this.placeLeavesRow(level, setter, random, config, pos, r - 1, h - 3, doubleTrunk, h, flip);
        for (int y = h - 4; y >= 1; --y) {
            this.placeLeavesRow(level, setter, random, config, pos, r, y, doubleTrunk, h, flip);
        }
        this.replaceLeavesWithLog(level, setter, config, random, pos, r, h - 4, doubleTrunk, h, flip);
        this.placeLeavesRow(level, setter, random, config, pos, r - 1, 0, doubleTrunk, h, flip);
        this.placeLeavesRow(level, setter, random, config, pos, Mth.clamp(r - 2, 1, 2), -1, doubleTrunk, h, flip);
    }

    private void replaceLeavesWithLog(LevelSimulatedReader level, BiConsumer<BlockPos, BlockState> setter, TreeConfiguration config, RandomSource random,
                                      BlockPos origin, int r, int y, boolean doubleTrunk, int foliageHeight, boolean flip) {
        int extra = doubleTrunk ? 1 : 0;
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int dx = -r; dx <= r + extra; ++dx) {
            for (int dz = -r; dz <= r + extra; ++dz) {
                int absDz = Mth.abs(dz);
                int absDx = Mth.abs(dx);
                int corners = this.cornerBlocksToCut(dx, dz, r, this.isPartialRow(foliageHeight, y), flip);
                if (isWithinRhombus(r, absDx, absDz, corners, 2) && (absDz == 0 && r - absDx >= 4 || absDx == 0 && r - absDz >= 4)) {
                    pos.setWithOffset(origin, dx, y, dz);
                    Direction axis = Direction.fromAxisAndDirection(absDz == 0 ? Direction.Axis.X : Direction.Axis.Z, Direction.AxisDirection.POSITIVE);
                    tryPlaceLog(level, setter, random, config, pos, PoplarTrunkPlacer.sideways(axis));
                }
            }
        }
    }

    /** The log replaces a leaf of the tree's own foliage provider only. */
    private static void tryPlaceLog(LevelSimulatedReader level, BiConsumer<BlockPos, BlockState> setter, RandomSource random, TreeConfiguration config,
                                    BlockPos pos, Function<BlockState, BlockState> modifier) {
        BlockState leaf = config.foliageProvider.getState(random, pos);
        if (level.isStateAtPosition(pos, state -> state.equals(leaf))) {
            setter.accept(pos, modifier.apply(config.trunkProvider.getState(random, pos)));
        }
    }

    @Override
    public int foliageHeight(RandomSource random, int treeHeight, TreeConfiguration config) {
        return this.height.sample(random);
    }

    private void placeLeavesRow(LevelSimulatedReader level, BiConsumer<BlockPos, BlockState> setter, RandomSource random, TreeConfiguration config,
                                BlockPos origin, int r, int y, boolean doubleTrunk, int foliageHeight, boolean flip) {
        int extra = doubleTrunk ? 1 : 0;
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int dx = -r; dx <= r + extra; ++dx) {
            for (int dz = -r; dz <= r + extra; ++dz) {
                if (!this.shouldSkip(random, dx, y, dz, r, foliageHeight, flip)) {
                    pos.setWithOffset(origin, dx, y, dz);
                    tryPlaceLeaf(level, setter, random, config, pos);
                }
            }
        }
    }

    private boolean shouldSkip(RandomSource random, int dx, int y, int dz, int r, int foliageHeight, boolean flip) {
        boolean partial = this.isPartialRow(foliageHeight, y);
        int corners = this.cornerBlocksToCut(dx, dz, r, partial, flip);
        int absDx = Mth.abs(dx);
        int absDz = Mth.abs(dz);
        if (partial && (absDx == r || absDz == r)) {
            return true;
        }
        int hole = random.nextFloat() <= this.sideHoleChance ? 1 : 0;
        return !isWithinRhombus(r, absDx, absDz, corners, hole);
    }

    @Override
    protected boolean shouldSkipLocation(RandomSource random, int dx, int y, int dz, int radius, boolean doubleTrunk) {
        throw new IllegalStateException("Overridden method needs more context");
    }

    private int cornerBlocksToCut(int dx, int dz, int r, boolean partial, boolean flip) {
        boolean small = flip ? dx > 0 && dz > 0 || dz < 0 && dx < 0 : dx > 0 && dz < 0 || dz > 0 && dx < 0;
        return small ? r - 1 : (partial ? r + 1 : r);
    }

    private static boolean isWithinRhombus(int r, int absDx, int absDz, int corners, int extraRemoval) {
        return absDx + absDz <= r * 2 - (corners + extraRemoval);
    }

    private boolean isPartialRow(int foliageHeight, int y) {
        return foliageHeight - 1 == y || foliageHeight - 2 == y;
    }
}
