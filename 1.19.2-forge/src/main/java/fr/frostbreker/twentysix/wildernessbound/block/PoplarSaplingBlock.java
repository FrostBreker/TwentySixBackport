package fr.frostbreker.twentysix.wildernessbound.block;

import net.minecraft.world.level.chunk.ChunkGenerator;
import fr.frostbreker.twentysix.TwentySixMod;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.grower.AbstractTreeGrower;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraftforge.event.ForgeEventFactory;

import java.util.List;
import java.util.Optional;

/**
 * Poplar sapling (02 §2.2): 26.4.1 TreeGrower.POPLAR is a weighted list red / orange / yellow poplar, 1 each (no 2x2 tree, no bees).
 */
public class PoplarSaplingBlock extends SaplingBlock {
    public static final List<ResourceKey<ConfiguredFeature<?, ?>>> TREES = List.of(tree("red_poplar"), tree("orange_poplar"),
            tree("yellow_poplar"));
    public static final AbstractTreeGrower GROWER = new AbstractTreeGrower() {
        @Override
        protected Holder<? extends ConfiguredFeature<?, ?>> getConfiguredFeature(RandomSource random, boolean flowers) {
            return null;
        }

        /** The trees are data pack features: read from the registries of the level. */
        @Override
        public boolean growTree(ServerLevel level, ChunkGenerator generator, BlockPos pos, BlockState state, RandomSource random) {
            ConfiguredFeature<?, ?> tree = level.registryAccess().registryOrThrow(Registry.CONFIGURED_FEATURE_REGISTRY)
                    .get(TREES.get(random.nextInt(TREES.size())));
            if (tree == null) {
                return false;
            }
            BlockState empty = level.getFluidState(pos).createLegacyBlock();
            level.setBlock(pos, empty, 4);
            if (tree.place(level, generator, random, pos)) {
                if (level.getBlockState(pos) == empty) {
                    level.sendBlockUpdated(pos, state, empty, 2);
                }
                return true;
            }
            level.setBlock(pos, state, 4);
            return false;
        }
    };

    public PoplarSaplingBlock(Properties properties) {
        super(GROWER, properties);
    }

    private static ResourceKey<ConfiguredFeature<?, ?>> tree(String name) {
        return ResourceKey.create(Registry.CONFIGURED_FEATURE_REGISTRY, TwentySixMod.id(name));
    }
}
