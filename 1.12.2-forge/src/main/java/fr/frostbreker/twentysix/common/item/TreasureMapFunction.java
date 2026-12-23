package fr.frostbreker.twentysix.common.item;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import fr.frostbreker.twentysix.TwentySixMod;
import fr.frostbreker.twentysix.wildernessbound.worldgen.AbandonedCamp;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemMap;
import net.minecraft.item.ItemStack;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.storage.MapData;
import net.minecraft.world.storage.MapDecoration;
import net.minecraft.world.storage.loot.LootContext;
import net.minecraft.world.storage.loot.conditions.LootCondition;
import net.minecraft.world.storage.loot.functions.LootFunction;
import net.minecraft.world.storage.loot.functions.LootFunctionManager;
import net.minecraftforge.common.BiomeDictionary;

import java.util.Random;
import javax.annotation.Nullable;

/**
 * Loot function "twentysix:treasure_map": the map to a camp or to a structure, or nothing when there is none nearby.
 * The search starts at the player that opens the chest: the loot has no position in this version.
 */
public final class TreasureMapFunction extends LootFunction {
    private static final int CAMP_SEARCH_CELLS = 12;
    private final String destination;
    private final String name;

    private TreasureMapFunction(LootCondition[] conditions, String destination, String name) {
        super(conditions);
        this.destination = destination;
        this.name = name;
    }

    public static void register() {
        LootFunctionManager.registerFunction(new Serializer());
    }

    @Override
    public ItemStack apply(ItemStack stack, Random random, LootContext context) {
        Entity player = context.getKillerPlayer();
        World level = context.getWorld();
        if (player == null) {
            return ItemStack.EMPTY;
        }
        BlockPos target = this.find(level, new BlockPos(player));
        if (target == null) {
            return ItemStack.EMPTY;
        }
        ItemStack map = ItemMap.setupNewMap(level, target.getX(), target.getZ(), (byte) 2, true, true);
        ItemMap.renderBiomePreviewMap(level, map);
        MapData.addTargetDecoration(map, target, "+", this.destination.equals("Mansion") ? MapDecoration.Type.MANSION : MapDecoration.Type.TARGET_X);
        map.setTranslatableName(this.name);
        return map;
    }

    private @Nullable BlockPos find(World level, BlockPos from) {
        if (this.destination.startsWith("camp/")) {
            return AbandonedCamp.locateOther(level, from, this.destination.substring(5), CAMP_SEARCH_CELLS);
        }
        boolean desert = this.destination.equals("desert_pyramid");
        if (!desert && !this.destination.equals("jungle_pyramid")) {
            return level.findNearestStructure(this.destination, from, true);
        }
        // Both pyramids are the same structure in this version: the biome tells which one it is.
        BlockPos temple = level.findNearestStructure("Temple", from, true);
        if (temple == null) {
            return null;
        }
        Biome biome = level.getBiomeProvider().getBiome(temple);
        return BiomeDictionary.hasType(biome, desert ? BiomeDictionary.Type.SANDY : BiomeDictionary.Type.JUNGLE) ? temple : null;
    }

    private static final class Serializer extends LootFunction.Serializer<TreasureMapFunction> {
        Serializer() {
            super(TwentySixMod.id("treasure_map"), TreasureMapFunction.class);
        }

        @Override
        public void serialize(JsonObject object, TreasureMapFunction function, JsonSerializationContext context) {
            object.addProperty("destination", function.destination);
            object.addProperty("name", function.name);
        }

        @Override
        public TreasureMapFunction deserialize(JsonObject object, JsonDeserializationContext context, LootCondition[] conditions) {
            return new TreasureMapFunction(conditions, JsonUtils.getString(object, "destination"), JsonUtils.getString(object, "name"));
        }
    }
}
