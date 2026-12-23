package fr.frostbreker.twentysix.common.gen;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import fr.frostbreker.twentysix.TwentySixMod;
import fr.frostbreker.twentysix.common.compat.C;
import fr.frostbreker.twentysix.common.worldgen.FallenTreeFeature;
import fr.frostbreker.twentysix.common.worldgen.LakeFeature;
import fr.frostbreker.twentysix.common.worldgen.LargeSpeleothemFeature;
import fr.frostbreker.twentysix.common.worldgen.RootSystemFeature;
import fr.frostbreker.twentysix.common.worldgen.SpeleothemClusterFeature;
import fr.frostbreker.twentysix.common.worldgen.SpeleothemFeature;
import fr.frostbreker.twentysix.common.worldgen.TemplateFeature;
import fr.frostbreker.twentysix.deepfreeze.worldgen.CrevasseFeature;
import fr.frostbreker.twentysix.wildernessbound.worldgen.PoplarTreeFeature;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

/** The feature types and the features of data/twentysix/worldgen, read from the mod jar when they are first used. */
public final class GenFeatures {
    private static final String ROOT = "/data/twentysix/gen/";
    private static final Map<String, GenFeature<?>> TYPES = new HashMap<>();
    private static final Map<String, PlacedFeature> PLACED = new ConcurrentHashMap<>();
    private static final Map<String, GenFeature.Configured> CONFIGURED = new ConcurrentHashMap<>();

    static {
        TYPES.put("ore", new OreGenFeature());
        TYPES.put("tree", new PoplarTreeFeature());
        TYPES.put("twentysix:fallen_tree", new FallenTreeFeature());
        TYPES.put("twentysix:lake", new LakeFeature());
        TYPES.put("twentysix:speleothem", new SpeleothemFeature());
        TYPES.put("twentysix:speleothem_cluster", new SpeleothemClusterFeature());
        TYPES.put("twentysix:large_speleothem", new LargeSpeleothemFeature());
        TYPES.put("twentysix:root_system", new RootSystemFeature());
        TYPES.put("twentysix:template", new TemplateFeature());
        TYPES.put("twentysix:crevasse", new CrevasseFeature());
    }

    private GenFeatures() {
    }

    public static PlacedFeature placed(String id) {
        PlacedFeature feature = PLACED.get(id);
        if (feature == null) {
            feature = PlacedFeature.parse(Gen.json(ROOT + "placed_feature/" + path(id) + ".json"));
            PLACED.put(id, feature);
        }
        return feature;
    }

    private static String path(String id) {
        if (!id.startsWith("twentysix:")) {
            throw new IllegalStateException("Not a feature of the mod: " + id);
        }
        return id.substring(id.indexOf(':') + 1);
    }

    /** A configured feature id or an inline {type, config}. */
    public static GenFeature.Configured configured(JsonElement json) {
        if (!json.isJsonPrimitive()) {
            return configure(json.getAsJsonObject());
        }
        String id = json.getAsString();
        if (id.startsWith("minecraft:")) {
            return VanillaFeatures.configured(id);
        }
        GenFeature.Configured feature = CONFIGURED.get(id);
        if (feature == null) {
            feature = configure(Gen.json(ROOT + "configured_feature/" + path(id) + ".json"));
            CONFIGURED.put(id, feature);
        }
        return feature;
    }

    /** A feature of the later versions, or null when it is a vanilla one that this version places itself. */
    private static PlacedFeature optional(JsonElement json) {
        if (json.isJsonPrimitive() && !json.getAsString().startsWith("twentysix:")) {
            return VanillaFeatures.placed(json.getAsString());
        }
        return PlacedFeature.parse(json);
    }

    private static GenFeature.Configured configure(JsonObject o) {
        String type = Gen.type(o, "type");
        JsonObject config = o.getAsJsonObject("config");
        GenFeature<?> feature = TYPES.get(type);
        if (feature != null) {
            return feature.configure(config);
        }
        switch (type) {
            case "simple_block": {
                StateProvider provider = StateProvider.parse(config.get("to_place"));
                return (level, random, pos, biome) -> simpleBlock(level, pos, provider.getState(random, pos));
            }
            case "twentysix:sequence": {
                List<PlacedFeature> list = list(config.getAsJsonArray("features"));
                return (level, random, pos, biome) -> {
                    for (PlacedFeature f : list) {
                        if (!f.place(level, random, pos, biome)) {
                            return false;
                        }
                    }
                    return true;
                };
            }
            case "simple_random_selector": {
                List<PlacedFeature> list = list(config.getAsJsonArray("features"));
                return (level, random, pos, biome) -> list.get(random.nextInt(list.size())).place(level, random, pos, biome);
            }
            case "random_selector": {
                JsonArray array = config.getAsJsonArray("features");
                List<PlacedFeature> list = new ArrayList<>();
                float[] chances = new float[array.size()];
                for (int i = 0; i < chances.length; i++) {
                    JsonObject entry = array.get(i).getAsJsonObject();
                    list.add(optional(entry.get("feature")));
                    chances[i] = entry.get("chance").getAsFloat();
                }
                PlacedFeature fallback = optional(config.get("default"));
                return (level, random, pos, biome) -> {
                    for (int i = 0; i < chances.length; i++) {
                        if (random.nextFloat() < chances[i]) {
                            return list.get(i).place(level, random, pos, biome);
                        }
                    }
                    return fallback.place(level, random, pos, biome);
                };
            }
            case "random_patch": {
                int tries = config.get("tries").getAsInt();
                int xz = config.get("xz_spread").getAsInt() + 1;
                int y = config.get("y_spread").getAsInt() + 1;
                PlacedFeature inner = PlacedFeature.parse(config.get("feature"));
                return (level, random, pos, biome) -> {
                    boolean placed = false;
                    for (int i = 0; i < tries; i++) {
                        placed |= inner.place(level, random, pos.add(random.nextInt(xz) - random.nextInt(xz),
                                random.nextInt(y) - random.nextInt(y), random.nextInt(xz) - random.nextInt(xz)), biome);
                    }
                    return placed;
                };
            }
            default:
                throw new IllegalStateException("Unknown feature type " + type);
        }
    }

    private static List<PlacedFeature> list(JsonArray array) {
        List<PlacedFeature> list = new ArrayList<>();
        for (JsonElement e : array) {
            list.add(PlacedFeature.parse(e));
        }
        return list;
    }

    private static boolean simpleBlock(World level, BlockPos pos, IBlockState state) {
        if (!C.canSurvive(state, level, pos)) {
            return false;
        }
        level.setBlockState(pos, state, 2 | 16);
        return true;
    }

    /** Places a feature of a biome file; an error in one feature does not stop the world generation. */
    public static void placeSafely(String id, World level, Random random, BlockPos pos, BlockPredicate biome) {
        try {
            placed(id).place(level, random, pos, biome);
        } catch (RuntimeException e) {
            TwentySixMod.LOGGER.error("Feature {} failed at {}", id, pos, e);
        }
    }

    /** A tree grown from a sapling. */
    public static boolean growTree(String id, World level, Random random, BlockPos pos) {
        return configured(new com.google.gson.JsonPrimitive(id)).place(level, random, pos, (l, p) -> true);
    }
}
