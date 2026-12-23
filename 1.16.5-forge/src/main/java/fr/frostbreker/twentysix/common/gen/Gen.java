package fr.frostbreker.twentysix.common.gen;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import fr.frostbreker.twentysix.TwentySixMod;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.state.Property;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.registries.ForgeRegistries;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Reads the world generation files of the later versions (data/twentysix/worldgen), which this version cannot load itself:
 * block states, block tags and JSON resources of the mod jar.
 */
public final class Gen {
    private static final Map<String, Set<Block>> TAGS = new ConcurrentHashMap<>();
    private static JsonObject tagFile;

    private Gen() {
    }

    public static JsonObject json(String path) {
        try (InputStream in = Gen.class.getResourceAsStream(path)) {
            if (in == null) {
                throw new IllegalStateException("Missing resource " + path);
            }
            return new JsonParser().parse(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read " + path, e);
        }
    }

    public static Block block(String name) {
        Block block = ForgeRegistries.BLOCKS.getValue(new ResourceLocation(name));
        if (block == null || block == Blocks.AIR && !name.equals("minecraft:air")) {
            block = ForgeRegistries.BLOCKS.getValue(new ResourceLocation(replacement(name)));
        }
        return block == null ? Blocks.AIR : block;
    }

    /** Blocks that came after this version: the Caves and Cliffs backport has some of them, else the closest vanilla block. */
    private static String replacement(String name) {
        ResourceLocation id = new ResourceLocation(name);
        ResourceLocation backport = new ResourceLocation("cavesandcliffs", id.getPath());
        if (ForgeRegistries.BLOCKS.containsKey(backport)) {
            return backport.toString();
        }
        switch (id.getPath()) {
            case "deepslate":
                return "minecraft:stone";
            case "calcite":
                return "minecraft:diorite";
            case "tuff":
                return "minecraft:andesite";
            case "copper_ore":
                return "minecraft:iron_ore";
            default:
                return "minecraft:" + id.getPath().replace("deepslate_", "").replace("copper_ore", "iron_ore");
        }
    }

    /** {"Name": ..., "Properties": {...}}; unknown properties are left out. */
    public static BlockState state(JsonElement json) {
        JsonObject object = json.getAsJsonObject();
        BlockState state = block(object.get("Name").getAsString()).defaultBlockState();
        if (object.has("Properties")) {
            for (Map.Entry<String, JsonElement> entry : object.getAsJsonObject("Properties").entrySet()) {
                Property<?> property = state.getBlock().getStateDefinition().getProperty(entry.getKey());
                if (property != null) {
                    state = with(state, property, entry.getValue().getAsString());
                }
            }
        }
        return state;
    }

    private static <T extends Comparable<T>> BlockState with(BlockState state, Property<T> property, String value) {
        return property.getValue(value).map(v -> state.setValue(property, v)).orElse(state);
    }

    /** The blocks of a tag of the later versions, resolved by tools/downport.py (data/twentysix/gen_tags.json). */
    public static Set<Block> tag(String name) {
        return TAGS.computeIfAbsent(name, key -> {
            synchronized (Gen.class) {
                if (tagFile == null) {
                    tagFile = json("/data/twentysix/gen_tags.json");
                }
            }
            if (!tagFile.has(key)) {
                TwentySixMod.LOGGER.error("Unknown block tag {}", key);
                return new HashSet<>();
            }
            Set<Block> blocks = new HashSet<>();
            for (JsonElement element : tagFile.getAsJsonArray(key)) {
                Block block = ForgeRegistries.BLOCKS.getValue(new ResourceLocation(element.getAsString()));
                if (block != null && (block != Blocks.AIR || element.getAsString().equals("minecraft:air"))) {
                    blocks.add(block);
                }
            }
            return blocks;
        });
    }

    public static int getInt(JsonObject o, String key, int fallback) {
        return o.has(key) ? o.get(key).getAsInt() : fallback;
    }

    public static float getFloat(JsonObject o, String key, float fallback) {
        return o.has(key) ? o.get(key).getAsFloat() : fallback;
    }

    /** The type of a JSON object without the minecraft namespace. */
    public static String type(JsonObject o, String key) {
        String type = o.get(key).getAsString();
        return type.startsWith("minecraft:") ? type.substring(10) : type;
    }

    /** What a tree may grow through: air, leaves, plants and water. */
    public static boolean isTreeReplaceable(BlockState state) {
        return state.isAir() || state.is(net.minecraft.tags.BlockTags.LEAVES) || state.getMaterial() == net.minecraft.block.material.Material.REPLACEABLE_PLANT
                || state.is(net.minecraft.block.Blocks.WATER);
    }
}
