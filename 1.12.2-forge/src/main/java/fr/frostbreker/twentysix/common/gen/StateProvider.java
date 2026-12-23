package fr.frostbreker.twentysix.common.gen;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.BlockPos;

import java.util.Random;

/** simple_state_provider, the only kind that the mod uses. */
public interface StateProvider {
    IBlockState getState(Random random, BlockPos pos);

    static StateProvider parse(JsonElement json) {
        JsonObject o = json.getAsJsonObject();
        if (!Gen.type(o, "type").equals("simple_state_provider")) {
            throw new IllegalStateException("Unknown block state provider " + o);
        }
        IBlockState state = Gen.state(o.get("state"));
        return (random, pos) -> state;
    }
}
