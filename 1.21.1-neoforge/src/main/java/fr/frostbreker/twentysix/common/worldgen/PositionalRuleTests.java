package fr.frostbreker.twentysix.common.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.RuleTest;
import net.minecraft.world.level.levelgen.structure.templatesystem.RuleTestType;

import java.util.List;
import java.util.function.Supplier;

/**
 * 26.x rule tests that 1.21.1 lacks: height_match, any_of, all_of. In 1.21.1 a RuleTest gets no position:
 * the ore feature mixin calls {@link Positional#test(BlockState, RandomSource, BlockPos)} instead.
 */
public final class PositionalRuleTests {
    public static Supplier<RuleTestType<HeightMatch>> heightMatchType;
    public static Supplier<RuleTestType<AnyOf>> anyOfType;
    public static Supplier<RuleTestType<AllOf>> allOfType;

    private PositionalRuleTests() {
    }

    /** Tests a rule with the block position when the rule supports it. */
    public static boolean test(RuleTest rule, BlockState state, RandomSource random, BlockPos pos) {
        return rule instanceof Positional positional ? positional.test(state, random, pos) : rule.test(state, random);
    }

    public interface Positional {
        boolean test(BlockState state, RandomSource random, BlockPos pos);
    }

    public static final class HeightMatch extends RuleTest implements Positional {
        public static final MapCodec<HeightMatch> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
                Codec.INT.fieldOf("min_inclusive").forGetter(t -> t.minInclusive),
                Codec.INT.fieldOf("max_inclusive").forGetter(t -> t.maxInclusive)
        ).apply(i, HeightMatch::new));
        private final int minInclusive;
        private final int maxInclusive;

        public HeightMatch(int minInclusive, int maxInclusive) {
            this.minInclusive = minInclusive;
            this.maxInclusive = maxInclusive;
        }

        @Override
        public boolean test(BlockState state, RandomSource random) {
            return false;
        }

        @Override
        public boolean test(BlockState state, RandomSource random, BlockPos pos) {
            return pos.getY() >= this.minInclusive && pos.getY() <= this.maxInclusive;
        }

        @Override
        protected RuleTestType<?> getType() {
            return heightMatchType.get();
        }
    }

    public static final class AnyOf extends RuleTest implements Positional {
        public static final MapCodec<AnyOf> CODEC = RuleTest.CODEC.listOf().fieldOf("rules").xmap(AnyOf::new, t -> t.rules);
        private final List<RuleTest> rules;

        public AnyOf(List<RuleTest> rules) {
            this.rules = rules;
        }

        @Override
        public boolean test(BlockState state, RandomSource random) {
            for (RuleTest rule : this.rules) {
                if (rule.test(state, random)) {
                    return true;
                }
            }
            return false;
        }

        @Override
        public boolean test(BlockState state, RandomSource random, BlockPos pos) {
            for (RuleTest rule : this.rules) {
                if (PositionalRuleTests.test(rule, state, random, pos)) {
                    return true;
                }
            }
            return false;
        }

        @Override
        protected RuleTestType<?> getType() {
            return anyOfType.get();
        }
    }

    public static final class AllOf extends RuleTest implements Positional {
        public static final MapCodec<AllOf> CODEC = RuleTest.CODEC.listOf().fieldOf("rules").xmap(AllOf::new, t -> t.rules);
        private final List<RuleTest> rules;

        public AllOf(List<RuleTest> rules) {
            this.rules = rules;
        }

        @Override
        public boolean test(BlockState state, RandomSource random) {
            for (RuleTest rule : this.rules) {
                if (!rule.test(state, random)) {
                    return false;
                }
            }
            return true;
        }

        @Override
        public boolean test(BlockState state, RandomSource random, BlockPos pos) {
            for (RuleTest rule : this.rules) {
                if (!PositionalRuleTests.test(rule, state, random, pos)) {
                    return false;
                }
            }
            return true;
        }

        @Override
        protected RuleTestType<?> getType() {
            return allOfType.get();
        }
    }
}
