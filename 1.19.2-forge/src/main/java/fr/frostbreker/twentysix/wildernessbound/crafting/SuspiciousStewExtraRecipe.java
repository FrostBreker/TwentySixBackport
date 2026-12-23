package fr.frostbreker.twentysix.wildernessbound.crafting;

import net.minecraft.world.level.block.FlowerBlock;
import net.minecraft.world.level.block.Block;
import fr.frostbreker.twentysix.wildernessbound.init.WBTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleRecipeSerializer;
import net.minecraft.world.level.Level;

import java.util.function.Supplier;

/**
 * 26.4.1 suspicious stew = bowl + two #mushrooms + small flower (05 §4.1). The vanilla 1.21.1 recipe keeps
 * brown + red; this one takes the other pairs: two identical mushrooms, or at least one shelf mushroom.
 */
public class SuspiciousStewExtraRecipe extends CustomRecipe {
    public static Supplier<RecipeSerializer<SuspiciousStewExtraRecipe>> serializer;

    public SuspiciousStewExtraRecipe(net.minecraft.resources.ResourceLocation id) {
        super(id);
    }

    @Override
    public boolean matches(CraftingContainer input, Level level) {
        int bowls = 0;
        int flowers = 0;
        ItemStack first = ItemStack.EMPTY;
        ItemStack second = ItemStack.EMPTY;
        for (int i = 0; i < input.getContainerSize(); i++) {
            ItemStack stack = input.getItem(i);
            if (stack.isEmpty()) {
                continue;
            }
            if (stack.is(Items.BOWL)) {
                bowls++;
            } else if (stack.is(ItemTags.SMALL_FLOWERS)) {
                flowers++;
            } else if (stack.is(WBTags.MUSHROOMS)) {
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
        boolean vanillaPair = first.is(Items.BROWN_MUSHROOM) && second.is(Items.RED_MUSHROOM)
                || first.is(Items.RED_MUSHROOM) && second.is(Items.BROWN_MUSHROOM);
        return !vanillaPair;
    }

    @Override
    public ItemStack assemble(CraftingContainer input) {
        ItemStack stew = new ItemStack(Items.SUSPICIOUS_STEW);
        for (int i = 0; i < input.getContainerSize(); i++) {
            ItemStack stack = input.getItem(i);
            if (Block.byItem(stack.getItem()) instanceof FlowerBlock holder) {
                net.minecraft.world.item.SuspiciousStewItem.saveMobEffect(stew, holder.getSuspiciousStewEffect(), holder.getEffectDuration());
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
    public RecipeSerializer<?> getSerializer() {
        return serializer.get();
    }

    public static RecipeSerializer<SuspiciousStewExtraRecipe> createSerializer() {
        return new SimpleRecipeSerializer<>(SuspiciousStewExtraRecipe::new);
    }
}
