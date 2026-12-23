package fr.frostbreker.twentysix.common.loot;

import fr.frostbreker.twentysix.common.compat.Compat;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.loot.LootContext;
import net.minecraft.loot.LootFunction;
import net.minecraft.loot.LootFunctionType;
import net.minecraft.loot.conditions.ILootCondition;

import java.util.List;

/**
 * 26.x "filtered (map_id) on_fail discard" (Wilderness Bound 05 §3.1): after exploration_map, an item still
 * minecraft:map means that no structure was found, and the entry gives nothing.
 */
public class DiscardUnfilledMapFunction extends LootFunction {
    private static LootFunctionType type;

    public static void register() {
        type = net.minecraft.util.registry.Registry.register(net.minecraft.util.registry.Registry.LOOT_FUNCTION_TYPE,
                fr.frostbreker.twentysix.TwentySixMod.id("discard_unfilled_map"), new LootFunctionType(new Serializer()));
    }

    public DiscardUnfilledMapFunction(ILootCondition[] conditions) {
        super(conditions);
    }

    @Override
    protected ItemStack run(ItemStack stack, LootContext context) {
        return Compat.is(stack, Items.MAP) ? ItemStack.EMPTY : stack;
    }

    @Override
    public LootFunctionType getType() {
        return type;
    }

    public static class Serializer extends LootFunction.Serializer<DiscardUnfilledMapFunction> {
        @Override
        public DiscardUnfilledMapFunction deserialize(com.google.gson.JsonObject json, com.google.gson.JsonDeserializationContext context,
                                                      ILootCondition[] conditions) {
            return new DiscardUnfilledMapFunction(conditions);
        }
    }
}
