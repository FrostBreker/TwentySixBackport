package fr.frostbreker.twentysix.wildernessbound.init;

import fr.frostbreker.twentysix.TwentySixMod;
import net.minecraft.util.registry.Registry;
import net.minecraft.util.ResourceLocation;
import net.minecraft.stats.Stat;
import net.minecraft.stats.IStatFormatter;
import net.minecraft.stats.Stats;
import net.minecraftforge.eventbus.api.IEventBus;
import fr.frostbreker.twentysix.common.compat.DeferredRegister;

import java.util.function.Supplier;

/**
 * Custom statistic of Wilderness Bound (01 §9): twentysix:sleep_in_straw_bed.
 */
public final class WBStats {
    public static final DeferredRegister<net.minecraft.item.crafting.IRecipeSerializer<?>> RECIPE_SERIALIZERS =
            DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.RECIPE_SERIALIZERS, TwentySixMod.MOD_ID);
    public static final Supplier<net.minecraft.item.crafting.IRecipeSerializer<fr.frostbreker.twentysix.wildernessbound.crafting.SuspiciousStewExtraRecipe>>
            SUSPICIOUS_STEW_EXTRA = RECIPE_SERIALIZERS.register("suspicious_stew_extra",
                    fr.frostbreker.twentysix.wildernessbound.crafting.SuspiciousStewExtraRecipe::createSerializer);
    private static final ResourceLocation SLEEP_IN_STRAW_BED_ID = TwentySixMod.id("sleep_in_straw_bed");
    public static final Supplier<Stat<ResourceLocation>> SLEEP_IN_STRAW_BED = () -> Stats.CUSTOM.get(SLEEP_IN_STRAW_BED_ID,
            IStatFormatter.DEFAULT);

    private WBStats() {
    }

    public static void register(IEventBus modEventBus) {
        modEventBus.addListener((net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent event) -> event.enqueueWork(() ->
                Registry.register(Registry.CUSTOM_STAT, SLEEP_IN_STRAW_BED_ID, SLEEP_IN_STRAW_BED_ID)));
        RECIPE_SERIALIZERS.register(modEventBus);
        fr.frostbreker.twentysix.wildernessbound.crafting.SuspiciousStewExtraRecipe.serializer = SUSPICIOUS_STEW_EXTRA;
    }
}
