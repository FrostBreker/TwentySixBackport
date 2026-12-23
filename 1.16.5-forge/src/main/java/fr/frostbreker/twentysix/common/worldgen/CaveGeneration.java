package fr.frostbreker.twentysix.common.worldgen;

import fr.frostbreker.twentysix.chaoscubed.init.CCBlocks;
import fr.frostbreker.twentysix.common.TwentySixConfig;
import fr.frostbreker.twentysix.common.gen.BlockPredicate;
import fr.frostbreker.twentysix.common.gen.CaveZones;
import fr.frostbreker.twentysix.common.gen.Gen;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.ISeedReader;
import net.minecraft.world.IWorldReader;
import net.minecraft.world.biome.Biome;

import java.util.Random;
import java.util.Set;

/** The Sulfur Caves and the Ice Caves: material bands, ores and decoration, in the zones of {@link CaveZones}. */
public final class CaveGeneration {
    private static final String[] ICE_ORES = {"ice_cave_ore_coal_upper", "ice_cave_ore_coal_lower", "ice_cave_ore_iron_upper",
            "ice_cave_ore_iron_middle", "ice_cave_ore_iron_small", "ice_cave_ore_gold", "ice_cave_ore_gold_lower", "ice_cave_ore_redstone",
            "ice_cave_ore_redstone_lower", "ice_cave_ore_diamond", "ice_cave_ore_diamond_medium", "ice_cave_ore_diamond_large",
            "ice_cave_ore_diamond_buried", "ice_cave_ore_lapis", "ice_cave_ore_lapis_buried", "ice_cave_ore_gravel",
            "ice_cave_ore_diorite_upper", "ice_cave_ore_diorite_lower", "ice_cave_ore_andesite_upper", "ice_cave_ore_andesite_lower"};

    private CaveGeneration() {
    }

    public static boolean sulfurEnabled() {
        return TwentySixConfig.get(TwentySixConfig.CC_ENABLED, true) && TwentySixConfig.get(TwentySixConfig.CC_ENABLE_SULFUR_CAVES, true);
    }

    public static boolean iceEnabled() {
        return TwentySixConfig.get(TwentySixConfig.DF_ENABLE_ICE_CAVES, true);
    }

    /** Snowy land and frozen water. */
    private static boolean isCold(IWorldReader level, int x, int z) {
        Biome biome = level.getNoiseBiome(x >> 2, 0, z >> 2);
        return biome.getPrecipitation() == Biome.RainType.SNOW || biome.getBaseTemperature() < 0.1F
                || biome.getBiomeCategory() == Biome.Category.ICY;
    }

    public static boolean isSulfur(IWorldReader level, long seed, BlockPos pos) {
        CaveZones zones = CaveZones.of(seed);
        return sulfurEnabled() && pos.getY() >= CaveZones.MIN_Y && zones.isSulfurColumn(pos.getX(), pos.getZ())
                && pos.getY() <= zones.top(pos.getX(), pos.getZ(), false);
    }

    public static boolean isIce(IWorldReader level, long seed, BlockPos pos) {
        CaveZones zones = CaveZones.of(seed);
        return iceEnabled() && pos.getY() >= CaveZones.MIN_Y && zones.isIceColumn(pos.getX(), pos.getZ())
                && pos.getY() <= zones.top(pos.getX(), pos.getZ(), true) && isCold(level, pos.getX(), pos.getZ());
    }

    /** Whether a zone touches the chunk: its corners and its center are tested. */
    private static boolean near(ISeedReader level, BlockPos chunk, boolean ice) {
        for (int dx = 0; dx <= 16; dx += 4) {
            for (int dz = 0; dz <= 16; dz += 4) {
                BlockPos pos = new BlockPos(chunk.getX() + Math.min(dx, 15), 20, chunk.getZ() + Math.min(dz, 15));
                if (ice ? isIce(level, level.getSeed(), pos) : isSulfur(level, level.getSeed(), pos)) {
                    return true;
                }
            }
        }
        return false;
    }

    /** First step: the stone of the zones becomes sulfur and cinnabar, or packed ice and calcite. */
    public static void bands(ISeedReader level, Random random, BlockPos chunk) {
        boolean sulfur = near(level, chunk, false);
        boolean ice = near(level, chunk, true);
        if (!sulfur && !ice) {
            return;
        }
        long seed = level.getSeed();
        CaveZones zones = CaveZones.of(seed);
        Set<Block> stone = Gen.tag("minecraft:base_stone_overworld");
        BlockState[] sulfurStates = {null, CCBlocks.SULFUR.get().defaultBlockState(), CCBlocks.CINNABAR.get().defaultBlockState()};
        BlockState[] iceStates = {null, Blocks.PACKED_ICE.defaultBlockState(), Gen.block("minecraft:calcite").defaultBlockState()};
        BlockPos.Mutable pos = new BlockPos.Mutable();
        for (int x = chunk.getX(); x < chunk.getX() + 16; x++) {
            for (int z = chunk.getZ(); z < chunk.getZ() + 16; z++) {
                pos.set(x, CaveZones.MIN_Y, z);
                boolean inSulfur = sulfur && isSulfur(level, seed, pos);
                if (!inSulfur && !(ice && isIce(level, seed, pos))) {
                    continue;
                }
                int top = zones.top(x, z, !inSulfur);
                for (int y = CaveZones.MIN_Y; y <= top; y++) {
                    BlockState state = inSulfur ? sulfurStates[zones.sulfurBand(x, y, z)] : iceStates[zones.iceBand(x, y, z)];
                    pos.set(x, y, z);
                    if (state != null && stone.contains(level.getBlockState(pos).getBlock())) {
                        level.setBlock(pos, state, 2);
                    }
                }
            }
        }
    }

    private static BlockPredicate sulfur() {
        return (level, pos) -> isSulfur(level, level.getSeed(), pos);
    }

    private static BlockPredicate ice() {
        return (level, pos) -> isIce(level, level.getSeed(), pos);
    }

    public static void ores(ISeedReader level, Random random, BlockPos chunk) {
        if (near(level, chunk, true)) {
            EngineFeature.run(level, random, chunk, ice(), ICE_ORES);
        }
    }

    /** Steps lakes, local modifications and underground decoration of both caves. */
    public static void decoration(ISeedReader level, Random random, BlockPos chunk) {
        if (near(level, chunk, false)) {
            EngineFeature.run(level, random, chunk, sulfur(), "rooted_sulfur_spring", "sulfur_pool", "sulfur_spike_cluster", "sulfur_spike");
        }
        if (near(level, chunk, true)) {
            EngineFeature.run(level, random, chunk, ice(), "large_icicle", "snow_layers", "ice_crystals", "icicle_cluster", "ice_crevasse");
        }
    }
}
