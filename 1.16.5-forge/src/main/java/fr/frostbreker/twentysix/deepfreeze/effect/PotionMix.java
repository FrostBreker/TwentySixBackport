package fr.frostbreker.twentysix.deepfreeze.effect;

import fr.frostbreker.twentysix.common.compat.Compat;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionUtils;
import net.minecraftforge.common.brewing.BrewingRecipeRegistry;
import net.minecraftforge.common.brewing.IBrewingRecipe;

/** One potion + ingredient = other potion, for drinkable, splash and lingering bottles. */
public final class PotionMix implements IBrewingRecipe {
    private final Potion from;
    private final Item ingredient;
    private final Potion to;

    private PotionMix(Potion from, Item ingredient, Potion to) {
        this.from = from;
        this.ingredient = ingredient;
        this.to = to;
    }

    public static void register(Potion from, Item ingredient, Potion to) {
        BrewingRecipeRegistry.addRecipe(new PotionMix(from, ingredient, to));
    }

    @Override
    public boolean isInput(ItemStack input) {
        return (Compat.is(input, Items.POTION) || Compat.is(input, Items.SPLASH_POTION) || Compat.is(input, Items.LINGERING_POTION))
                && PotionUtils.getPotion(input) == this.from;
    }

    @Override
    public boolean isIngredient(ItemStack stack) {
        return stack.getItem() == this.ingredient;
    }

    @Override
    public ItemStack getOutput(ItemStack input, ItemStack stack) {
        return this.isInput(input) && this.isIngredient(stack) ? PotionUtils.setPotion(new ItemStack(input.getItem()), this.to) : ItemStack.EMPTY;
    }
}
