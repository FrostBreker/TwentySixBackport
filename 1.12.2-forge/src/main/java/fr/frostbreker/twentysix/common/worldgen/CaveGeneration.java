package fr.frostbreker.twentysix.common.worldgen;

import fr.frostbreker.twentysix.chaoscubed.init.CCBlocks;
import fr.frostbreker.twentysix.common.TwentySixConfig;
import fr.frostbreker.twentysix.common.gen.BlockPredicate;
import fr.frostbreker.twentysix.common.gen.CaveZones;
import fr.frostbreker.twentysix.common.gen.Gen;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Biomes;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.storage.ExtendedBlockStorage;

import java.util.HashSet;
import java.util.Random;
import java.util.Set;

/** The Sulfur Caves and the Ice Caves: material bands, ores and decoration, in the zones of {@link CaveZones}. */
public final class CaveGeneration {
    private static final String[] ICE_ORES = {"ice_cave_ore_coal_upper", "ice_cave_ore_coal_lower", "ice_cave_ore_iron_upper",
            "ice_cave_ore_iron_middle", "ice_cave_ore_iron_small", "ice_cave_ore_gold", "ice_cave_ore_gold_lower", "ice_cave_ore_redstone",
            "ice_cave_ore_redstone_lower", "ice_cave_ore_diamond", "ice_cave_ore_diamond_medium", "ice_cave_ore_diamond_large",
            "ice_cave_ore_diamond_buried", "ice_cave_ore_lapis", "ice_cave_ore_lapis_buried", "ice_cave_ore_gravel",
            "ice_cave_ore_diorite_upper", "ice_cave_ore_diorite_lower", "ice_cave_ore_andesite_upper", "ice_cave_ore_andesite_lower"};

    /** Chunks whose bands are made in this session. */
    private static final Set<Long> DONE = new HashSet<>();

    private CaveGeneration() {
    }

    public static boolean sulfurEnabled() {
        return TwentySixConfig.get(TwentySixConfig.CC_ENABLED, true) && TwentySixConfig.get(TwentySixConfig.CC_ENABLE_SULFUR_CAVES, true);
    }

    public static boolean iceEnabled() {
        return TwentySixConfig.get(TwentySixConfig.DF_ENABLE_ICE_CAVES, true);
    }

    /** Snowy land and frozen water. */
    private static boolean isCold(World level, int x, int z) {
        Biome biome = level.getBiomeProvider().getBiome(new BlockPos(x, 0, z), Biomes.PLAINS);
        return biome.isSnowyBiome() || biome.getDefaultTemperature() < 0.1F;
    }

    public static boolean isSulfur(World level, long seed, BlockPos pos) {
        CaveZones zones = CaveZones.of(seed);
        return sulfurEnabled() && pos.getY() >= CaveZones.MIN_Y && zones.isSulfurColumn(pos.getX(), pos.getZ())
                && pos.getY() <= zones.top(pos.getX(), pos.getZ(), false);
    }

    public static boolean isIce(World level, long seed, BlockPos pos) {
        CaveZones zones = CaveZones.of(seed);
        return iceEnabled() && pos.getY() >= CaveZones.MIN_Y && zones.isIceColumn(pos.getX(), pos.getZ())
                && pos.getY() <= zones.top(pos.getX(), pos.getZ(), true) && isCold(level, pos.getX(), pos.getZ());
    }

    /** Whether a zone touches the chunk: its corners and its center are tested. */
    private static boolean near(World level, BlockPos chunk, boolean ice) {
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

    /**
     * Before the decoration of a chunk: the bands of the four chunks that the decoration can reach. A chunk that is done twice
     * keeps the same blocks.
     */
    public static void bands(World level, int chunkX, int chunkZ) {
        for (int x = chunkX; x <= chunkX + 1; x++) {
            for (int z = chunkZ; z <= chunkZ + 1; z++) {
                if (level.isChunkGeneratedAt(x, z) && DONE.add(level.getSeed() * 31L + ChunkPos.asLong(x, z))) {
                    bands(level, level.getChunk(x, z));
                }
            }
        }
        if (DONE.size() > 4096) {
            DONE.clear();
        }
    }

    private static void bands(World level, Chunk chunk) {
        BlockPos start = new BlockPos(chunk.x * 16, 0, chunk.z * 16);
        boolean sulfur = near(level, start, false);
        boolean ice = near(level, start, true);
        if (!sulfur && !ice) {
            return;
        }
        long seed = level.getSeed();
        CaveZones zones = CaveZones.of(seed);
        Set<Block> stone = Gen.tag("minecraft:base_stone_overworld");
        IBlockState[] sulfurStates = {null, CCBlocks.SULFUR.get().getDefaultState(), CCBlocks.CINNABAR.get().getDefaultState()};
        IBlockState[] iceStates = {null, Blocks.PACKED_ICE.getDefaultState(), Gen.block("minecraft:calcite").getDefaultState()};
        ExtendedBlockStorage[] sections = chunk.getBlockStorageArray();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int x = start.getX(); x < start.getX() + 16; x++) {
            for (int z = start.getZ(); z < start.getZ() + 16; z++) {
                pos.setPos(x, CaveZones.MIN_Y, z);
                boolean inSulfur = sulfur && isSulfur(level, seed, pos);
                if (!inSulfur && !(ice && isIce(level, seed, pos))) {
                    continue;
                }
                int top = zones.top(x, z, !inSulfur);
                for (int y = CaveZones.MIN_Y; y <= top; y++) {
                    ExtendedBlockStorage section = sections[y >> 4];
                    IBlockState state = inSulfur ? sulfurStates[zones.sulfurBand(x, y, z)] : iceStates[zones.iceBand(x, y, z)];
                    // All these blocks are opaque: the light does not change.
                    if (state != null && section != Chunk.NULL_BLOCK_STORAGE && stone.contains(section.get(x & 15, y & 15, z & 15).getBlock())) {
                        section.set(x & 15, y & 15, z & 15, state);
                    }
                }
            }
        }
        chunk.markDirty();
    }

    private static BlockPredicate sulfur() {
        return (level, pos) -> isSulfur(level, level.getSeed(), pos);
    }

    private static BlockPredicate ice() {
        return (level, pos) -> isIce(level, level.getSeed(), pos);
    }

    public static void ores(World level, Random random, BlockPos chunk) {
        if (near(level, chunk, true)) {
            ModWorldGen.run(level, random, chunk, ice(), ICE_ORES);
        }
    }

    /** Steps lakes, local modifications and underground decoration of both caves. */
    public static void decoration(World level, Random random, BlockPos chunk) {
        if (near(level, chunk, false)) {
            ModWorldGen.run(level, random, chunk, sulfur(), "rooted_sulfur_spring", "sulfur_pool", "sulfur_spike_cluster", "sulfur_spike");
        }
        if (near(level, chunk, true)) {
            ModWorldGen.run(level, random, chunk, ice(), "large_icicle", "snow_layers", "ice_crystals", "icicle_cluster", "ice_crevasse");
        }
    }
}
