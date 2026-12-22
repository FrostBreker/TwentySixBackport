package fr.frostbreker.twentysix.common.loot;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

import java.util.List;
import java.util.function.Supplier;

/**
 * 26.x "filtered (map_id) on_fail discard" (Wilderness Bound 05 §3.1): after exploration_map, an item still
 * minecraft:map means that no structure was found, and the entry gives nothing.
 */
public class DiscardUnfilledMapFunction extends LootItemConditionalFunction {
    public static final MapCodec<DiscardUnfilledMapFunction> CODEC = RecordCodecBuilder.mapCodec(
            i -> commonFields(i).apply(i, DiscardUnfilledMapFunction::new));
    public static Supplier<LootItemFunctionType<DiscardUnfilledMapFunction>> type;

    public DiscardUnfilledMapFunction(List<LootItemCondition> conditions) {
        super(conditions);
    }

    @Override
    protected ItemStack run(ItemStack stack, LootContext context) {
        return stack.is(Items.MAP) ? ItemStack.EMPTY : stack;
    }

    @Override
    public LootItemFunctionType<DiscardUnfilledMapFunction> getType() {
        return type.get();
    }
}
