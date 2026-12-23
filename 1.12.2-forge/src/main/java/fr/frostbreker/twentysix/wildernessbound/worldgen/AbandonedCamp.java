package fr.frostbreker.twentysix.wildernessbound.worldgen;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import fr.frostbreker.twentysix.common.TwentySixConfig;
import fr.frostbreker.twentysix.common.compat.J8;
import fr.frostbreker.twentysix.common.gen.BlockPredicate;
import fr.frostbreker.twentysix.common.gen.Gen;
import fr.frostbreker.twentysix.common.gen.GenFeatures;
import fr.frostbreker.twentysix.common.gen.Heightmap;
import fr.frostbreker.twentysix.common.worldgen.FlatTemplate;
import net.minecraft.block.BlockLeaves;
import net.minecraft.block.BlockOldLeaf;
import net.minecraft.block.BlockOldLog;
import net.minecraft.block.BlockPlanks;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Biomes;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Rotation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.gen.feature.WorldGenBigTree;
import net.minecraft.world.gen.feature.WorldGenBirchTree;
import net.minecraft.world.gen.feature.WorldGenMegaJungle;
import net.minecraft.world.gen.feature.WorldGenMegaPineTree;
import net.minecraft.world.gen.feature.WorldGenSavannaTree;
import net.minecraft.world.gen.feature.WorldGenTaiga1;
import net.minecraft.world.gen.feature.WorldGenTaiga2;
import net.minecraft.world.gen.feature.WorldGenTrees;
import net.minecraft.world.gen.feature.WorldGenerator;
import net.minecraft.world.gen.structure.StructureBoundingBox;

import java.util.Map;
import java.util.Random;
import javax.annotation.Nullable;

/** Abandoned camps: a tent, a campsite at its side and the trees of the biome. */
public final class AbandonedCamp {
    private static final String POOLS = "/data/twentysix/worldgen/template_pool/";
    private static final int SALT = 91231127;
    private static final int MAX_SLOPE = 14;
    /** The biomes with a camp and the variant of each. */
    public static final Map<String, String> CAMPS = J8.mapOf("minecraft:birch_forest", "birch_forest",
            "twentysix:dappled_forest", "dappled_forest", "minecraft:mutated_forest", "flower_forest", "minecraft:forest", "forest",
            "minecraft:mutated_birch_forest", "old_growth_birch_forest", "minecraft:redwood_taiga", "old_growth_pine_taiga",
            "minecraft:mutated_redwood_taiga", "old_growth_spruce_taiga", "minecraft:savanna", "savanna", "minecraft:taiga_cold", "snowy_taiga",
            "minecraft:jungle_edge", "sparse_jungle", "minecraft:swampland", "swamp", "minecraft:taiga", "taiga",
            "minecraft:extreme_hills_with_trees", "windswept_forest", "minecraft:mesa_rock", "wooded_badlands");

    private AbandonedCamp() {
    }

    public static boolean enabled() {
        return TwentySixConfig.get(TwentySixConfig.WB_ENABLED, true) && TwentySixConfig.get(TwentySixConfig.WB_ENABLE_ABANDONED_CAMPS, true);
    }

    /** The only chunk of its grid cell where a camp may start. */
    private static ChunkPos candidate(World level, int cellX, int cellZ, int spacing) {
        int separation = Math.min(spacing - 1, TwentySixConfig.get(TwentySixConfig.WB_ABANDONED_CAMP_SEPARATION, 8));
        Random random = new Random(cellX * 341873128712L + cellZ * 132897987541L + level.getSeed() + SALT);
        return new ChunkPos(cellX * spacing + random.nextInt(spacing - separation), cellZ * spacing + random.nextInt(spacing - separation));
    }

    private static @Nullable String variant(World level, ChunkPos chunk) {
        Biome biome = level.getBiomeProvider().getBiome(new BlockPos(chunk.x * 16 + 16, 0, chunk.z * 16 + 16), Biomes.PLAINS);
        return CAMPS.get(String.valueOf(biome.getRegistryName()));
    }

    private static int spacing() {
        return Math.max(2, TwentySixConfig.get(TwentySixConfig.WB_ABANDONED_CAMP_SPACING, 37));
    }

    /** The middle of the nearest camp, or null. */
    public static @Nullable BlockPos locate(World level, BlockPos from) {
        return locate(level, from, null, 100);
    }

    /** The middle of the nearest camp of this variant; null in a biome that has this variant itself, or without one nearby. */
    public static @Nullable BlockPos locateOther(World level, BlockPos from, String wanted, int maxCells) {
        Biome biome = level.getBiomeProvider().getBiome(from, Biomes.PLAINS);
        return wanted.equals(CAMPS.get(String.valueOf(biome.getRegistryName()))) ? null : locate(level, from, wanted, maxCells);
    }

    private static @Nullable BlockPos locate(World level, BlockPos from, @Nullable String wanted, int maxCells) {
        int spacing = spacing();
        int cellX = Math.floorDiv(from.getX() >> 4, spacing);
        int cellZ = Math.floorDiv(from.getZ() >> 4, spacing);
        for (int radius = 0; enabled() && radius < maxCells; radius++) {
            BlockPos best = null;
            for (int x = cellX - radius; x <= cellX + radius; x++) {
                for (int z = cellZ - radius; z <= cellZ + radius; z++) {
                    if (Math.max(Math.abs(x - cellX), Math.abs(z - cellZ)) != radius) {
                        continue;
                    }
                    ChunkPos chunk = candidate(level, x, z, spacing);
                    BlockPos pos = new BlockPos(chunk.x * 16 + 16, from.getY(), chunk.z * 16 + 16);
                    if (best != null && pos.distanceSq(from) >= best.distanceSq(from)) {
                        continue;
                    }
                    String variant = variant(level, chunk);
                    if (variant != null && (wanted == null || wanted.equals(variant))) {
                        best = pos;
                    }
                }
            }
            if (best != null) {
                return best;
            }
        }
        return null;
    }

    /** Called when the chunk and its three neighbours to the south and east exist. */
    public static void generate(World level, int chunkX, int chunkZ) {
        int spacing = spacing();
        ChunkPos chunk = new ChunkPos(chunkX, chunkZ);
        if (!enabled() || !chunk.equals(candidate(level, Math.floorDiv(chunkX, spacing), Math.floorDiv(chunkZ, spacing), spacing))) {
            return;
        }
        String variant = variant(level, chunk);
        if (variant != null) {
            place(level, new BlockPos(chunkX * 16 + 16, 0, chunkZ * 16 + 16), variant, new Random(level.getSeed() + ChunkPos.asLong(chunkX, chunkZ)));
        }
    }

    /** Puts a camp with its middle at the column of the position. */
    public static boolean place(World level, BlockPos middle, String variant, Random random) {
        FlatTemplate tent = piece(pick(POOLS + "abandoned_camp/tent/" + variant, random));
        Rotation rotation = Rotation.values()[random.nextInt(4)];
        FlatTemplate camp = null;
        BlockPos campOffset = BlockPos.ORIGIN;
        for (FlatTemplate.Jigsaw from : tent.jigsaws()) {
            if (from.front().getAxis().isVertical() || camp != null) {
                continue;
            }
            FlatTemplate candidate = piece(pick(POOLS + new ResourceLocation(from.pool()).getPath(), random));
            for (FlatTemplate.Jigsaw to : candidate.jigsaws()) {
                if (to.front() == from.front().getOpposite() && to.name().equals(from.target())) {
                    camp = candidate;
                    campOffset = from.pos().offset(from.front()).subtract(to.pos());
                    break;
                }
            }
        }
        StructureBoundingBox bounds = tent.bounds(BlockPos.ORIGIN, rotation);
        if (camp != null) {
            bounds.expandTo(camp.bounds(FlatTemplate.rotate(campOffset, rotation), rotation));
        }
        int x = middle.getX() - (bounds.minX + bounds.maxX + 1) / 2;
        int z = middle.getZ() - (bounds.minZ + bounds.maxZ + 1) / 2;
        StructureBoundingBox tentBox = tent.bounds(new BlockPos(x, 0, z), rotation);
        int ground = groundHeight(level, (tentBox.minX + tentBox.maxX) / 2, (tentBox.minZ + tentBox.maxZ) / 2);
        BlockPos origin = new BlockPos(x, ground - 1, z);
        BlockPos campOrigin = origin.add(FlatTemplate.rotate(campOffset, rotation));
        bounds.offset(x, 0, z);
        int low = ground;
        int high = ground;
        for (int cx = bounds.minX; cx <= bounds.maxX; cx += 3) {
            for (int cz = bounds.minZ; cz <= bounds.maxZ; cz += 3) {
                int height = groundHeight(level, cx, cz);
                low = Math.min(low, height);
                high = Math.max(high, height);
            }
        }
        if (high - low > MAX_SLOPE || ground < 10) {
            return false;
        }
        prepareGround(level, tent.bounds(origin, rotation));
        if (camp != null) {
            prepareGround(level, camp.bounds(campOrigin, rotation));
            camp.place(level, campOrigin, rotation, random, false);
        }
        tent.place(level, origin, rotation, random, false);
        trees(level, tent, origin, rotation, random);
        if (camp != null) {
            trees(level, camp, campOrigin, rotation, random);
        }
        return true;
    }

    /** The surface without the trees and the plants. */
    private static int groundHeight(World level, int x, int z) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos(x, Heightmap.MOTION_BLOCKING.height(level, x, z), z);
        while (pos.getY() > 1 && !isGround(level.getBlockState(pos.move(EnumFacing.DOWN)))) {
            // Down to the ground.
        }
        return pos.getY() + 1;
    }

    private static boolean isGround(IBlockState state) {
        Material material = state.getMaterial();
        return material.isLiquid() || material.blocksMovement() && material != Material.LEAVES && material != Material.WOOD
                && material != Material.GOURD && material != Material.CACTUS;
    }

    /** The pieces are flat: takes away the ground and the trees inside of them and fills the holes below. */
    private static void prepareGround(World level, StructureBoundingBox box) {
        for (int x = box.minX; x <= box.maxX; x++) {
            for (int z = box.minZ; z <= box.maxZ; z++) {
                int top = Math.max(box.maxY, Heightmap.WORLD_SURFACE.height(level, x, z));
                for (int y = box.minY + 1; y <= top; y++) {
                    BlockPos pos = new BlockPos(x, y, z);
                    if (!level.isAirBlock(pos)) {
                        level.setBlockState(pos, Blocks.AIR.getDefaultState(), 2 | 16);
                    }
                }
                Biome biome = level.getBiome(new BlockPos(x, 0, z));
                BlockPos surface = new BlockPos(x, box.minY, z);
                if (!level.getBlockState(surface).isFullBlock() && !level.getBlockState(surface).getMaterial().isLiquid()) {
                    level.setBlockState(surface, biome.topBlock, 2 | 16);
                }
                for (int y = box.minY - 1; y > box.minY - 16; y--) {
                    BlockPos pos = new BlockPos(x, y, z);
                    IBlockState state = level.getBlockState(pos);
                    if (state.getMaterial().isLiquid() || state.isFullBlock()) {
                        if (state.getBlock() == Blocks.GRASS) {
                            level.setBlockState(pos, Blocks.DIRT.getDefaultState(), 2 | 16);
                        }
                        break;
                    }
                    level.setBlockState(pos, biome.fillerBlock, 2 | 16);
                }
            }
        }
    }

    private static void trees(World level, FlatTemplate template, BlockPos origin, Rotation rotation, Random random) {
        for (FlatTemplate.Jigsaw jigsaw : template.jigsaws()) {
            if (jigsaw.front() != EnumFacing.UP || jigsaw.pool().equals("minecraft:empty")) {
                continue;
            }
            JsonObject element = pick(POOLS + new ResourceLocation(jigsaw.pool()).getPath(), random);
            if (element.has("feature")) {
                BlockPos pos = origin.add(FlatTemplate.rotate(jigsaw.pos(), rotation)).up();
                tree(level, element.get("feature").getAsString(), pos, random);
            }
        }
    }

    private static void tree(World level, String feature, BlockPos pos, Random random) {
        WorldGenerator tree = switch (new ResourceLocation(feature).getPath()) {
            case "oak" -> new WorldGenTrees(true);
            case "fancy_oak", "fancy_oak_bees_002" -> new WorldGenBigTree(true);
            case "birch", "birch_bees_002" -> new WorldGenBirchTree(true, false);
            case "super_birch_bees_0002" -> new WorldGenBirchTree(true, true);
            case "spruce", "spruce_snowy" -> new WorldGenTaiga2(true);
            case "pine" -> new WorldGenTaiga1();
            case "mega_pine" -> new WorldGenMegaPineTree(true, false);
            case "mega_spruce" -> new WorldGenMegaPineTree(true, true);
            case "acacia" -> new WorldGenSavannaTree(true);
            case "jungle_tree" -> new WorldGenTrees(true, 4 + random.nextInt(7),
                    Blocks.LOG.getDefaultState().withProperty(BlockOldLog.VARIANT, BlockPlanks.EnumType.JUNGLE),
                    Blocks.LEAVES.getDefaultState().withProperty(BlockOldLeaf.VARIANT, BlockPlanks.EnumType.JUNGLE)
                            .withProperty(BlockLeaves.CHECK_DECAY, false), true);
            case "mega_jungle_tree" -> new WorldGenMegaJungle(true, 10, 20,
                    Blocks.LOG.getDefaultState().withProperty(BlockOldLog.VARIANT, BlockPlanks.EnumType.JUNGLE),
                    Blocks.LEAVES.getDefaultState().withProperty(BlockOldLeaf.VARIANT, BlockPlanks.EnumType.JUNGLE)
                            .withProperty(BlockLeaves.CHECK_DECAY, false));
            default -> null;
        };
        if (tree == null) {
            GenFeatures.placeSafely(feature, level, random, pos, BlockPredicate.ALWAYS);
        } else {
            tree.setDecorationDefaults();
            tree.generate(level, random, pos);
        }
    }

    private static FlatTemplate piece(JsonObject element) {
        return FlatTemplate.get(new ResourceLocation(element.get("location").getAsString()));
    }

    private static JsonObject pick(String pool, Random random) {
        JsonArray elements = Gen.json(pool + ".json").getAsJsonArray("elements");
        int total = 0;
        for (JsonElement element : elements) {
            total += element.getAsJsonObject().get("weight").getAsInt();
        }
        int roll = random.nextInt(total);
        for (JsonElement element : elements) {
            roll -= element.getAsJsonObject().get("weight").getAsInt();
            if (roll < 0) {
                return element.getAsJsonObject().getAsJsonObject("element");
            }
        }
        throw new IllegalStateException("Empty pool " + pool);
    }
}
