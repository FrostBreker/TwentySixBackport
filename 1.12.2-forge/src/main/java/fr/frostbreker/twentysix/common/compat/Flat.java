package fr.frostbreker.twentysix.common.compat;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import fr.frostbreker.twentysix.common.gen.Gen;
import net.minecraft.block.Block;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

import java.util.HashMap;
import java.util.Map;
import javax.annotation.Nullable;

/** Blocks and items by their 1.13+ name (the data files of the mod use them). */
public final class Flat {
    private static final JsonObject TABLE = Gen.json("/data/twentysix/flattening.json");
    private static final JsonObject BLOCKS = TABLE.getAsJsonObject("blocks");
    private static final JsonObject ITEMS = TABLE.getAsJsonObject("items");
    /** Later blocks with a near equivalent: the name of a block that the table knows. */
    private static final Map<String, String> REPLACEMENTS = new HashMap<>();

    static {
        String[] pairs = {"barrel", "chest", "campfire", "cobblestone_slab", "lantern", "torch", "seagrass", "water", "sweet_berry_bush", "fern",
                "lily_of_the_valley", "oxeye_daisy", "cornflower", "blue_orchid", "stripped_spruce_log", "spruce_log", "deepslate", "stone",
                "tuff", "andesite", "calcite", "diorite", "copper_ore", "iron_ore", "cave_air", "air", "jigsaw", "air", "blue_ice", "packed_ice",
                "bamboo", "air", "tall_seagrass", "water", "kelp", "water", "kelp_plant", "water", "mossy_cobblestone_slab", "cobblestone_slab"};
        for (int i = 0; i < pairs.length; i += 2) {
            REPLACEMENTS.put("minecraft:" + pairs[i], "minecraft:" + pairs[i + 1]);
        }
    }

    private Flat() {
    }

    /** The block, or null without an equivalent in 1.12.2. */
    public static @Nullable Block block(String name) {
        IBlockState state = state(name, new HashMap<>());
        return state == null ? null : state.getBlock();
    }

    public static @Nullable IBlockState state(String name, Map<String, String> properties) {
        ResourceLocation id = new ResourceLocation(name);
        if (!id.getNamespace().equals("minecraft")) {
            Block block = ForgeRegistries.BLOCKS.containsKey(id) ? ForgeRegistries.BLOCKS.getValue(id) : null;
            if (block == null) {
                String replacement = REPLACEMENTS.get("minecraft:" + id.getPath());
                return replacement == null || id.getNamespace().equals("twentysix") ? null : state(replacement, properties);
            }
            return with(block.getDefaultState(), properties);
        }
        JsonElement entries = BLOCKS.get(name);
        if (entries == null) {
            String replacement = REPLACEMENTS.get(name);
            return replacement == null ? null : state(replacement, properties);
        }
        JsonArray best = null;
        int bestScore = -1;
        for (JsonElement element : entries.getAsJsonArray()) {
            JsonArray entry = element.getAsJsonArray();
            int score = 0;
            for (Map.Entry<String, JsonElement> property : entry.get(0).getAsJsonObject().entrySet()) {
                if (property.getValue().getAsString().equals(properties.get(property.getKey()))) {
                    score++;
                }
            }
            if (score > bestScore) {
                bestScore = score;
                best = entry;
            }
        }
        Block block = Block.getBlockFromName(best.get(1).getAsString());
        return block == null || block == Blocks.AIR && !name.equals("minecraft:air") && !name.endsWith("_air")
                ? null : with(block.getStateFromMeta(best.get(2).getAsInt()), properties);
    }

    private static IBlockState with(IBlockState state, Map<String, String> properties) {
        for (Map.Entry<String, String> entry : properties.entrySet()) {
            IProperty<?> property = state.getBlock().getBlockState().getProperty(entry.getKey());
            if (property != null) {
                state = with(state, property, entry.getValue());
            }
        }
        return state;
    }

    private static <T extends Comparable<T>> IBlockState with(IBlockState state, IProperty<T> property, String value) {
        com.google.common.base.Optional<T> parsed = property.parseValue(value);
        return parsed.isPresent() ? state.withProperty(property, parsed.get()) : state;
    }

    /** One item of that name, or the empty stack without an equivalent in 1.12.2. */
    public static ItemStack item(String name) {
        JsonElement old = ITEMS.get(name);
        ResourceLocation id = new ResourceLocation(old == null ? name : old.getAsJsonArray().get(0).getAsString());
        Item item = ForgeRegistries.ITEMS.containsKey(id) ? ForgeRegistries.ITEMS.getValue(id) : null;
        return item == null ? ItemStack.EMPTY : new ItemStack(item, 1, old == null ? 0 : old.getAsJsonArray().get(1).getAsInt());
    }
}
