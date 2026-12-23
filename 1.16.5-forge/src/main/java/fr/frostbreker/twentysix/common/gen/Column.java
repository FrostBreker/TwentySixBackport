package fr.frostbreker.twentysix.common.gen;

import net.minecraft.block.BlockState;
import net.minecraft.util.Direction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.ISeedReader;

import java.util.Optional;
import java.util.OptionalInt;
import java.util.function.Predicate;

/** Free space between a floor and a ceiling; either can be missing. */
public final class Column {
    private final OptionalInt floor;
    private final OptionalInt ceiling;

    public Column(OptionalInt floor, OptionalInt ceiling) {
        this.floor = floor;
        this.ceiling = ceiling;
    }

    public OptionalInt getFloor() {
        return this.floor;
    }

    public OptionalInt getCeiling() {
        return this.ceiling;
    }

    /** Free blocks between both ends. */
    public OptionalInt getHeight() {
        return this.floor.isPresent() && this.ceiling.isPresent()
                ? OptionalInt.of(this.ceiling.getAsInt() - this.floor.getAsInt() - 1) : OptionalInt.empty();
    }

    public Column withFloor(OptionalInt y) {
        return new Column(y, this.ceiling);
    }

    public Column withCeiling(OptionalInt y) {
        return new Column(this.floor, y);
    }

    public static Optional<Column> scan(ISeedReader level, BlockPos pos, int range, Predicate<BlockState> free, Predicate<BlockState> end) {
        if (!free.test(level.getBlockState(pos))) {
            return Optional.empty();
        }
        return Optional.of(new Column(scan(level, pos, range, free, end, Direction.DOWN), scan(level, pos, range, free, end, Direction.UP)));
    }

    private static OptionalInt scan(ISeedReader level, BlockPos pos, int range, Predicate<BlockState> free, Predicate<BlockState> end,
                                    Direction direction) {
        BlockPos.Mutable cursor = pos.mutable();
        for (int i = 1; i < range && free.test(level.getBlockState(cursor)); i++) {
            cursor.move(direction);
        }
        return end.test(level.getBlockState(cursor)) ? OptionalInt.of(cursor.getY()) : OptionalInt.empty();
    }
}
