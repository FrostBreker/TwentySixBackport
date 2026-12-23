package fr.frostbreker.twentysix.wildernessbound.worldgen;

import fr.frostbreker.twentysix.TwentySixMod;
import fr.frostbreker.twentysix.common.TwentySixConfig;
import fr.frostbreker.twentysix.common.compat.C;
import fr.frostbreker.twentysix.common.compat.DeferredHolder;
import fr.frostbreker.twentysix.common.compat.DeferredRegister;
import fr.frostbreker.twentysix.common.gen.BlockPredicate;
import fr.frostbreker.twentysix.common.gen.CaveZones;
import fr.frostbreker.twentysix.common.gen.Heightmap;
import fr.frostbreker.twentysix.common.worldgen.ModWorldGen;
import fr.frostbreker.twentysix.wildernessbound.WildernessBoundModule;
import net.minecraft.block.BlockDirt;
import net.minecraft.entity.passive.EntityRabbit;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.common.BiomeManager;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.Random;

/** The dappled forest biome (26.3): poplars, red shrubs and patches of coarse dirt. */
public final class DappledForest extends Biome {
    private static final DeferredRegister<Biome> BIOMES = DeferredRegister.create(Biome.class, TwentySixMod.MOD_ID);
    public static final DeferredHolder<Biome, DappledForest> DAPPLED_FOREST = BIOMES.register("dappled_forest", DappledForest::new);

    private DappledForest() {
        super(new BiomeProperties("Dappled Forest").setBaseHeight(0.1F).setHeightVariation(0.2F).setTemperature(0.6F).setRainfall(0.6F)
                .setWaterColor(3625300));
        this.decorator.treesPerChunk = -999;
        this.decorator.flowersPerChunk = 0;
        this.decorator.grassPerChunk = 2;
        this.spawnableCreatureList.add(new SpawnListEntry(EntityRabbit.class, 4, 2, 4));
    }

    public static void register() {
        BIOMES.register();
    }

    /** After the registration of the biome. */
    public static void registerTypes() {
        Biome biome = DAPPLED_FOREST.get();
        BiomeDictionary.addTypes(biome, BiomeDictionary.Type.FOREST);
        if (WildernessBoundModule.enabled() && TwentySixConfig.get(TwentySixConfig.WB_ENABLE_DAPPLED_FOREST, true)) {
            BiomeManager.addBiome(BiomeManager.BiomeType.WARM, new BiomeManager.BiomeEntry(biome, 6));
            BiomeManager.addBiome(BiomeManager.BiomeType.COOL, new BiomeManager.BiomeEntry(biome, 6));
            BiomeManager.addSpawnBiome(biome);
            BiomeManager.addVillageBiome(biome, false);
        }
    }

    @Override
    public int getGrassColorAtPos(BlockPos pos) {
        return this.getModdedBiomeGrassColor(14641191);
    }

    @Override
    public int getFoliageColorAtPos(BlockPos pos) {
        return this.getModdedBiomeFoliageColor(15109680);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public int getSkyColorByTemp(float temperature) {
        return 8168447;
    }

    private static BlockPredicate biome() {
        return (level, pos) -> level.getBiome(pos) == DAPPLED_FOREST.get();
    }

    /** Coarse dirt in zones of the surface noise (26.3 surface rule). */
    public static void ground(World level, BlockPos chunk) {
        CaveZones zones = CaveZones.of(level.getSeed());
        BlockPredicate biome = biome();
        for (int x = chunk.getX(); x < chunk.getX() + 16; x++) {
            for (int z = chunk.getZ(); z < chunk.getZ() + 16; z++) {
                if (!zones.isCoarseDirt(x, z) || !biome.test(level, new BlockPos(x, 0, z))) {
                    continue;
                }
                BlockPos pos = new BlockPos(x, C.getHeight(level, Heightmap.OCEAN_FLOOR, x, z) - 1, z);
                if (level.getBlockState(pos).getBlock() == Blocks.GRASS) {
                    level.setBlockState(pos, Blocks.DIRT.getDefaultState().withProperty(BlockDirt.VARIANT, BlockDirt.DirtType.COARSE_DIRT), 2 | 16);
                }
            }
        }
    }

    public static void plants(World level, Random random, BlockPos start) {
        ModWorldGen.run(level, random, start, biome(), "trees_dappled_forest", "brown_mushroom_dappled_forest", "patch_red_shrub");
    }
}
