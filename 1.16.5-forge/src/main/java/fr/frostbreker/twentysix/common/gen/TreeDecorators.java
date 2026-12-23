package fr.frostbreker.twentysix.common.gen;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import fr.frostbreker.twentysix.wildernessbound.worldgen.ShelfMushrooms;
import net.minecraft.util.Direction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.ISeedReader;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/** Tree decorators attached_to_logs and shelf_mushroom (Wilderness Bound 04 §3.4 and §4). */
public final class TreeDecorators {
    private TreeDecorators() {
    }

    /** The logs are sorted by height. */
    public static void place(JsonArray decorators, ISeedReader level, Random random, List<BlockPos> logs) {
        for (JsonElement element : decorators) {
            JsonObject o = element.getAsJsonObject();
            String type = Gen.type(o, "type");
            float probability = o.get("probability").getAsFloat();
            if (type.equals("twentysix:shelf_mushroom")) {
                ShelfMushrooms.place(level, random, logs, probability);
            } else if (type.equals("twentysix:attached_to_logs")) {
                attach(o, level, random, logs, probability);
            } else {
                throw new IllegalStateException("Unknown tree decorator " + type);
            }
        }
    }

    private static void attach(JsonObject o, ISeedReader level, Random random, List<BlockPos> logs, float probability) {
        StateProvider provider = StateProvider.parse(o.get("block_provider"));
        JsonArray directions = o.getAsJsonArray("directions");
        List<BlockPos> shuffled = new ArrayList<>(logs);
        Collections.shuffle(shuffled, random);
        for (BlockPos log : shuffled) {
            Direction direction = Direction.byName(directions.get(random.nextInt(directions.size())).getAsString());
            BlockPos pos = log.relative(direction);
            if (random.nextFloat() <= probability && level.getBlockState(pos).isAir()) {
                level.setBlock(pos, provider.getState(random, pos), 19);
            }
        }
    }
}
