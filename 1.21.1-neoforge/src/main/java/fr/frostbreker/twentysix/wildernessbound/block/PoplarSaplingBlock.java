package fr.frostbreker.twentysix.wildernessbound.block;

import fr.frostbreker.twentysix.TwentySixMod;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.event.level.BlockGrowFeatureEvent;

import java.util.List;
import java.util.Optional;

/**
 * Poplar sapling (02 §2.2): 26.4.1 TreeGrower.POPLAR is a weighted list red / orange / yellow poplar, 1 each. The 1.21.1
 * TreeGrower has no weighted list, so the tree is picked here and placed like TreeGrower.growTree (no 2x2 tree, no bees).
 */
public class PoplarSaplingBlock extends SaplingBlock {
    public static final List<ResourceKey<ConfiguredFeature<?, ?>>> TREES = List.of(tree("red_poplar"), tree("orange_poplar"),
            tree("yellow_poplar"));
    public static final TreeGrower GROWER = new TreeGrower("twentysix_poplar", Optional.empty(), Optional.of(TREES.get(0)), Optional.empty());

    public PoplarSaplingBlock(Properties properties) {
        super(GROWER, properties);
    }

    private static ResourceKey<ConfiguredFeature<?, ?>> tree(String name) {
        return ResourceKey.create(Registries.CONFIGURED_FEATURE, TwentySixMod.id(name));
    }

    @Override
    public void advanceTree(ServerLevel level, BlockPos pos, BlockState state, RandomSource random) {
        if (state.getValue(STAGE) == 0) {
            level.setBlock(pos, state.cycle(STAGE), 4);
            return;
        }
        ResourceKey<ConfiguredFeature<?, ?>> key = TREES.get(random.nextInt(TREES.size()));
        Optional<Holder.Reference<ConfiguredFeature<?, ?>>> found = level.registryAccess()
                .registryOrThrow(Registries.CONFIGURED_FEATURE).getHolder(key);
        if (found.isEmpty()) {
            return;
        }
        BlockGrowFeatureEvent event = EventHooks.fireBlockGrowFeature(level, random, pos, found.get());
        if (event.isCanceled() || event.getFeature() == null) {
            return;
        }
        BlockState air = level.getFluidState(pos).createLegacyBlock();
        level.setBlock(pos, air, 4);
        if (event.getFeature().value().place(level, level.getChunkSource().getGenerator(), random, pos)) {
            if (level.getBlockState(pos) == air) {
                level.sendBlockUpdated(pos, state, air, 2);
            }
        } else {
            level.setBlock(pos, state, 4);
        }
    }
}
