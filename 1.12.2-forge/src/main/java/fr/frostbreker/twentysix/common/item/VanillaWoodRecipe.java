package fr.frostbreker.twentysix.common.item;

import fr.frostbreker.twentysix.wildernessbound.WildernessBoundModule;
import fr.frostbreker.twentysix.wildernessbound.init.WBBlocks;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.Item;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraftforge.common.crafting.CraftingHelper;
import net.minecraftforge.common.crafting.IShapedRecipe;
import net.minecraftforge.oredict.ShapedOreRecipe;
import net.minecraftforge.registries.IForgeRegistry;

/**
 * The vanilla recipes that take any planks come before those of the mod: poplar planks would give an oak button.
 * They are replaced with the same recipes that leave poplar planks to the mod.
 */
public final class VanillaWoodRecipe extends ShapedOreRecipe {
    private static final String[] NAMES = {"wooden_button", "wooden_pressure_plate", "trapdoor", "sign"};

    private VanillaWoodRecipe(IRecipe vanilla, CraftingHelper.ShapedPrimer primer) {
        super(vanilla.getGroup().isEmpty() ? null : new ResourceLocation(vanilla.getGroup()), vanilla.getRecipeOutput(), primer);
    }

    public static void replace(IForgeRegistry<IRecipe> registry) {
        for (String name : NAMES) {
            ResourceLocation id = new ResourceLocation(name);
            IRecipe vanilla = registry.getValue(id);
            if (vanilla == null || vanilla.getRecipeOutput().isEmpty()) {
                continue;
            }
            CraftingHelper.ShapedPrimer primer = new CraftingHelper.ShapedPrimer();
            primer.width = vanilla instanceof IShapedRecipe shaped ? shaped.getRecipeWidth() : vanilla.getIngredients().size();
            primer.height = vanilla instanceof IShapedRecipe shaped ? shaped.getRecipeHeight() : 1;
            primer.input = vanilla.getIngredients();
            registry.register(new VanillaWoodRecipe(vanilla, primer).setRegistryName(id));
        }
    }

    @Override
    public boolean matches(InventoryCrafting grid, World level) {
        if (WildernessBoundModule.enabled()) {
            Item poplar = Item.getItemFromBlock(WBBlocks.POPLAR_PLANKS.get());
            for (int i = 0; i < grid.getSizeInventory(); i++) {
                if (grid.getStackInSlot(i).getItem() == poplar) {
                    return false;
                }
            }
        }
        return super.matches(grid, level);
    }
}
