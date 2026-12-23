package fr.frostbreker.twentysix.common.gen;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import fr.frostbreker.twentysix.TwentySixMod;
import fr.frostbreker.twentysix.common.compat.C;
import net.minecraft.block.Block;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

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
    public static IBlockState state(JsonElement json) {
        JsonObject object = json.getAsJsonObject();
        IBlockState state = block(object.get("Name").getAsString()).getDefaultState();
        if (object.has("Properties")) {
            for (Map.Entry<String, JsonElement> entry : object.getAsJsonObject("Properties").entrySet()) {
                IProperty<?> property = state.getBlock().getBlockState().getProperty(entry.getKey());
                if (property != null) {
                    state = with(state, property, entry.getValue().getAsString());
                }
            }
        }
        return state;
    }

    private static <T extends Comparable<T>> IBlockState with(IBlockState state, IProperty<T> property, String value) {
        com.google.common.base.Optional<T> parsed = property.parseValue(value);
        return parsed.isPresent() ? state.withProperty(property, parsed.get()) : state;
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
    public static boolean isTreeReplaceable(IBlockState state) {
        return C.isAir(state) || state.getMaterial() == net.minecraft.block.material.Material.LEAVES || state.getMaterial() == net.minecraft.block.material.Material.VINE
                || state.getMaterial() == net.minecraft.block.material.Material.PLANTS
                || C.is(state, net.minecraft.init.Blocks.WATER);
    }
}
