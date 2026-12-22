package fr.frostbreker.twentysix.common.loot;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;

import java.util.List;
import java.util.function.BooleanSupplier;

/**
 * Global loot modifier "twentysix:remove_items": removes the listed items from the generated loot (26.x tables
 * that dropped an entry). The config is read when the loot is rolled.
 */
public class RemoveItemsModifier extends LootModifier {
    public static final MapCodec<RemoveItemsModifier> CODEC = RecordCodecBuilder.mapCodec(i -> codecStart(i)
            .and(BuiltInRegistries.ITEM.holderByNameCodec().listOf().fieldOf("items").forGetter(m -> m.items))
            .apply(i, RemoveItemsModifier::new));
    /** Set by the module that owns the JSON: whether the removal applies now. */
    public static BooleanSupplier enabled = () -> true;

    private final List<Holder<Item>> items;

    public RemoveItemsModifier(LootItemCondition[] conditions, List<Holder<Item>> items) {
        super(conditions);
        this.items = items;
    }

    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, LootContext context) {
        if (enabled.getAsBoolean()) {
            loot.removeIf(stack -> items.stream().anyMatch(stack::is));
        }
        return loot;
    }

    @Override
    public MapCodec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }
}
