package fr.frostbreker.twentysix.common.worldgen;

import fr.frostbreker.twentysix.common.gen.BlockPredicate;
import fr.frostbreker.twentysix.common.gen.GenFeatures;
import fr.frostbreker.twentysix.wildernessbound.worldgen.AbandonedCamp;
import fr.frostbreker.twentysix.wildernessbound.worldgen.DappledForest;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.DimensionType;
import net.minecraft.world.World;
import net.minecraft.world.WorldType;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.IChunkGenerator;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.terraingen.PopulateChunkEvent;
import net.minecraftforge.fml.common.IWorldGenerator;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.registry.GameRegistry;

import java.util.Random;

/** Starts the steps of the mod for every chunk of the overworld. */
public final class ModWorldGen implements IWorldGenerator {
    private ModWorldGen() {
    }

    public static void setup() {
        GameRegistry.registerWorldGenerator(new ModWorldGen(), 0);
        MinecraftForge.TERRAIN_GEN_BUS.register(ModWorldGen.class);
        MinecraftForge.EVENT_BUS.register(ModWorldGen.class);
        BiomeSpawns.setup();
        MinecraftForge.EVENT_BUS.register(BiomeSpawns.class);
    }

    private static boolean isOverworld(World level) {
        return !level.isRemote && level.provider.getDimensionType() == DimensionType.OVERWORLD && level.getWorldType() != WorldType.FLAT;
    }

    /** Before the vanilla ores and lakes. */
    @SubscribeEvent
    public static void onPopulate(PopulateChunkEvent.Pre event) {
        World level = event.getWorld();
        if (isOverworld(level)) {
            CaveGeneration.bands(level, event.getChunkX(), event.getChunkZ());
            DappledForest.ground(level, new BlockPos(event.getChunkX() * 16, 0, event.getChunkZ() * 16));
        }
    }

    @Override
    public void generate(Random random, int chunkX, int chunkZ, World level, IChunkGenerator generator, IChunkProvider provider) {
        if (!isOverworld(level)) {
            return;
        }
        // The middle of the four chunks that exist: a feature can reach 8 blocks further.
        BlockPos start = new BlockPos(chunkX * 16 + 8, 0, chunkZ * 16 + 8);
        CaveGeneration.ores(level, random, start);
        CaveGeneration.decoration(level, random, start);
        if (level.getWorldInfo().isMapFeaturesEnabled()) {
            AbandonedCamp.generate(level, chunkX, chunkZ);
        }
        DappledForest.plants(level, random, start);
    }

    /** Places the features at the 16x16 columns from the start. */
    public static void run(World level, Random random, BlockPos start, BlockPredicate biome, String... features) {
        for (String feature : features) {
            GenFeatures.placeSafely("twentysix:" + feature, level, random, start, biome);
        }
    }
}
