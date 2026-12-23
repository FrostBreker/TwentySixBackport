package fr.frostbreker.twentysix.wildernessbound.init;

import fr.frostbreker.twentysix.TwentySixMod;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.stats.Stat;
import net.minecraft.stats.StatFormatter;
import net.minecraft.stats.Stats;
import net.minecraftforge.eventbus.api.IEventBus;
import fr.frostbreker.twentysix.common.compat.DeferredRegister;

import java.util.function.Supplier;

/**
 * Custom statistic of Wilderness Bound (01 §9): twentysix:sleep_in_straw_bed.
 */
public final class WBStats {
    public static final DeferredRegister<net.minecraft.world.item.crafting.RecipeSerializer<?>> RECIPE_SERIALIZERS =
            DeferredRegister.create(Registry.RECIPE_SERIALIZER_REGISTRY, TwentySixMod.MOD_ID);
    public static final Supplier<net.minecraft.world.item.crafting.RecipeSerializer<fr.frostbreker.twentysix.wildernessbound.crafting.SuspiciousStewExtraRecipe>>
            SUSPICIOUS_STEW_EXTRA = RECIPE_SERIALIZERS.register("suspicious_stew_extra",
                    fr.frostbreker.twentysix.wildernessbound.crafting.SuspiciousStewExtraRecipe::createSerializer);
    public static final DeferredRegister<ResourceLocation> STATS = DeferredRegister.create(Registry.CUSTOM_STAT_REGISTRY, TwentySixMod.MOD_ID);
    private static final ResourceLocation SLEEP_IN_STRAW_BED_ID = TwentySixMod.id("sleep_in_straw_bed");
    public static final Supplier<Stat<ResourceLocation>> SLEEP_IN_STRAW_BED = () -> Stats.CUSTOM.get(SLEEP_IN_STRAW_BED_ID,
            StatFormatter.DEFAULT);

    static {
        STATS.register("sleep_in_straw_bed", () -> SLEEP_IN_STRAW_BED_ID);
    }

    private WBStats() {
    }

    public static void register(IEventBus modEventBus) {
        STATS.register(modEventBus);
        RECIPE_SERIALIZERS.register(modEventBus);
        fr.frostbreker.twentysix.wildernessbound.crafting.SuspiciousStewExtraRecipe.serializer = SUSPICIOUS_STEW_EXTRA;
    }
}
