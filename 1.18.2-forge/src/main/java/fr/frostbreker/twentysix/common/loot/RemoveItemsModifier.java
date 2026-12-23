package fr.frostbreker.twentysix.common.loot;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraftforge.common.loot.GlobalLootModifierSerializer;
import net.minecraftforge.common.loot.LootModifier;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;

/**
 * Global loot modifier "twentysix:remove_items": removes the listed items from the generated loot (26.x tables
 * that dropped an entry). The config is read when the loot is rolled.
 */
public class RemoveItemsModifier extends LootModifier {
    /** Set by the module that owns the JSON: whether the removal applies now. */
    public static BooleanSupplier enabled = () -> true;

    private final List<Item> items;

    public RemoveItemsModifier(LootItemCondition[] conditions, List<Item> items) {
        super(conditions);
        this.items = items;
    }

    @Override
    protected List<ItemStack> doApply(List<ItemStack> loot, LootContext context) {
        if (enabled.getAsBoolean()) {
            loot.removeIf(stack -> this.items.contains(stack.getItem()));
        }
        return loot;
    }

    public static class Serializer extends GlobalLootModifierSerializer<RemoveItemsModifier> {
        @Override
        public RemoveItemsModifier read(ResourceLocation location, JsonObject json, LootItemCondition[] conditions) {
            List<Item> items = new ArrayList<>();
            for (JsonElement element : GsonHelper.getAsJsonArray(json, "items")) {
                items.add(ForgeRegistries.ITEMS.getValue(new ResourceLocation(element.getAsString())));
            }
            return new RemoveItemsModifier(conditions, items);
        }

        @Override
        public JsonObject write(RemoveItemsModifier modifier) {
            JsonObject json = this.makeConditions(modifier.conditions);
            JsonArray array = new JsonArray();
            modifier.items.forEach(item -> array.add(ForgeRegistries.ITEMS.getKey(item).toString()));
            json.add("items", array);
            return json;
        }
    }
}
