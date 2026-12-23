package fr.frostbreker.twentysix.wildernessbound.crafting;

import fr.frostbreker.twentysix.common.compat.Compat;
import net.minecraft.block.FlowerBlock;
import net.minecraft.block.Block;
import fr.frostbreker.twentysix.wildernessbound.init.WBTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.inventory.CraftingInventory;
import net.minecraft.item.crafting.SpecialRecipe;
import net.minecraft.item.crafting.IRecipeSerializer;
import net.minecraft.item.crafting.SpecialRecipeSerializer;
import net.minecraft.world.World;

import java.util.function.Supplier;

/**
 * 26.4.1 suspicious stew = bowl + two #mushrooms + small flower (05 §4.1). The vanilla 1.21.1 recipe keeps
 * brown + red; this one takes the other pairs: two identical mushrooms, or at least one shelf mushroom.
 */
public class SuspiciousStewExtraRecipe extends SpecialRecipe {
    public static Supplier<IRecipeSerializer<SuspiciousStewExtraRecipe>> serializer;

    public SuspiciousStewExtraRecipe(net.minecraft.util.ResourceLocation id) {
        super(id);
    }

    @Override
    public boolean matches(CraftingInventory input, World level) {
        int bowls = 0;
        int flowers = 0;
        ItemStack first = ItemStack.EMPTY;
        ItemStack second = ItemStack.EMPTY;
        for (int i = 0; i < input.getContainerSize(); i++) {
            ItemStack stack = input.getItem(i);
            if (stack.isEmpty()) {
                continue;
            }
            if (Compat.is(stack, Items.BOWL)) {
                bowls++;
            } else if (Compat.is(stack, ItemTags.SMALL_FLOWERS)) {
                flowers++;
            } else if (Compat.is(stack, WBTags.MUSHROOMS)) {
                if (first.isEmpty()) {
                    first = stack;
                } else if (second.isEmpty()) {
                    second = stack;
                } else {
                    return false;
                }
            } else {
                return false;
            }
        }
        if (bowls != 1 || flowers != 1 || second.isEmpty()) {
            return false;
        }
        boolean vanillaPair = Compat.is(first, Items.BROWN_MUSHROOM) && Compat.is(second, Items.RED_MUSHROOM)
                || Compat.is(first, Items.RED_MUSHROOM) && Compat.is(second, Items.BROWN_MUSHROOM);
        return !vanillaPair;
    }

    @Override
    public ItemStack assemble(CraftingInventory input) {
        ItemStack stew = new ItemStack(Items.SUSPICIOUS_STEW);
        for (int i = 0; i < input.getContainerSize(); i++) {
            ItemStack stack = input.getItem(i);
            if (Block.byItem(stack.getItem()) instanceof FlowerBlock holder) {
                net.minecraft.item.SuspiciousStewItem.saveMobEffect(stew, holder.getSuspiciousStewEffect(), holder.getEffectDuration());
                break;
            }
        }
        return stew;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 4;
    }

    @Override
    public IRecipeSerializer<?> getSerializer() {
        return serializer.get();
    }

    public static IRecipeSerializer<SuspiciousStewExtraRecipe> createSerializer() {
        return new SpecialRecipeSerializer<>(SuspiciousStewExtraRecipe::new);
    }
}
