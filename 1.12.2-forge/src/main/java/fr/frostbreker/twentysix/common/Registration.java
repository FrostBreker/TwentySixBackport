package fr.frostbreker.twentysix.common;

import fr.frostbreker.twentysix.TwentySixMod;
import fr.frostbreker.twentysix.common.compat.DeferredRegister;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionType;
import net.minecraft.util.SoundEvent;
import net.minecraft.world.biome.Biome;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.registry.EntityEntry;

/** Fills the registries of the game from the {@link DeferredRegister} lists. */
@Mod.EventBusSubscriber(modid = TwentySixMod.MOD_ID)
public final class Registration {
    private Registration() {
    }

    @SubscribeEvent
    public static void onBlocks(RegistryEvent.Register<Block> event) {
        DeferredRegister.onRegister(event);
    }

    @SubscribeEvent
    public static void onItems(RegistryEvent.Register<Item> event) {
        DeferredRegister.onRegister(event);
    }

    @SubscribeEvent
    public static void onSounds(RegistryEvent.Register<SoundEvent> event) {
        DeferredRegister.onRegister(event);
    }

    @SubscribeEvent
    public static void onPotions(RegistryEvent.Register<Potion> event) {
        DeferredRegister.onRegister(event);
    }

    @SubscribeEvent
    public static void onPotionTypes(RegistryEvent.Register<PotionType> event) {
        DeferredRegister.onRegister(event);
    }

    @SubscribeEvent
    public static void onBiomes(RegistryEvent.Register<Biome> event) {
        DeferredRegister.onRegister(event);
        fr.frostbreker.twentysix.wildernessbound.worldgen.DappledForest.registerTypes();
    }

    @SubscribeEvent
    public static void onEntities(RegistryEvent.Register<EntityEntry> event) {
        DeferredRegister.onRegister(event);
    }

    @SubscribeEvent
    public static void onRecipes(RegistryEvent.Register<IRecipe> event) {
        // The recipes of the mod use the ore names.
        OreNames.register();
        fr.frostbreker.twentysix.common.item.VanillaWoodRecipe.replace(event.getRegistry());
    }
}
