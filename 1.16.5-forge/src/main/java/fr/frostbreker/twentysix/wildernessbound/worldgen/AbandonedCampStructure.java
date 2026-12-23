package fr.frostbreker.twentysix.wildernessbound.worldgen;

import fr.frostbreker.twentysix.common.TwentySixConfig;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SharedSeedRandom;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.MutableBoundingBox;
import net.minecraft.util.registry.DynamicRegistries;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.provider.BiomeProvider;
import net.minecraft.world.gen.ChunkGenerator;
import net.minecraft.world.gen.GenerationStage;
import net.minecraft.world.gen.feature.jigsaw.JigsawManager;
import net.minecraft.world.gen.feature.jigsaw.JigsawPattern;
import net.minecraft.world.gen.feature.structure.AbstractVillagePiece;
import net.minecraft.world.gen.feature.structure.Structure;
import net.minecraft.world.gen.feature.structure.StructureStart;
import net.minecraft.world.gen.feature.structure.VillageConfig;
import net.minecraft.world.gen.feature.template.TemplateManager;

/** Abandoned camps (04 §5): one structure, the biome gives the start pool. */
public class AbandonedCampStructure extends Structure<VillageConfig> {
    public AbandonedCampStructure() {
        super(VillageConfig.CODEC);
    }

    @Override
    public GenerationStage.Decoration step() {
        return GenerationStage.Decoration.SURFACE_STRUCTURES;
    }

    @Override
    protected boolean isFeatureChunk(ChunkGenerator generator, BiomeProvider biomes, long seed, SharedSeedRandom random, int chunkX, int chunkZ,
                                     Biome biome, ChunkPos chunkPos, VillageConfig config) {
        return TwentySixConfig.get(TwentySixConfig.WB_ENABLED, true) && TwentySixConfig.get(TwentySixConfig.WB_ENABLE_ABANDONED_CAMPS, true);
    }

    @Override
    public IStartFactory<VillageConfig> getStartFactory() {
        return Start::new;
    }

    public static class Start extends StructureStart<VillageConfig> {
        public Start(Structure<VillageConfig> structure, int chunkX, int chunkZ, MutableBoundingBox bounds, int references, long seed) {
            super(structure, chunkX, chunkZ, bounds, references, seed);
        }

        @Override
        public void generatePieces(DynamicRegistries registries, ChunkGenerator generator, TemplateManager templates, int chunkX, int chunkZ,
                                   Biome biome, VillageConfig config) {
            // The configured pool is a placeholder: the data file of the same id is in the registry of the world.
            ResourceLocation id = config.startPool().get().getName();
            JigsawPattern pool = registries.registryOrThrow(Registry.TEMPLATE_POOL_REGISTRY).get(id);
            VillageConfig live = pool == null ? config : new VillageConfig(() -> pool, config.maxDepth());
            JigsawManager.addPieces(registries, live, AbstractVillagePiece::new, generator, templates,
                    new BlockPos(chunkX * 16, 0, chunkZ * 16), this.pieces, this.random, true, true);
            this.calculateBoundingBox();
        }
    }
}
