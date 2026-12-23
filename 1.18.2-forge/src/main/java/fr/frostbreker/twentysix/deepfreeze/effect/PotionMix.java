package fr.frostbreker.twentysix.deepfreeze.effect;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionUtils;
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
        return (input.is(Items.POTION) || input.is(Items.SPLASH_POTION) || input.is(Items.LINGERING_POTION))
                && PotionUtils.getPotion(input) == this.from;
    }

    @Override
    public boolean isIngredient(ItemStack stack) {
        return stack.is(this.ingredient);
    }

    @Override
    public ItemStack getOutput(ItemStack input, ItemStack stack) {
        return this.isInput(input) && this.isIngredient(stack) ? PotionUtils.setPotion(new ItemStack(input.getItem()), this.to) : ItemStack.EMPTY;
    }
}
