package fr.frostbreker.twentysix.common.worldgen;

import com.mojang.serialization.Codec;
import fr.frostbreker.twentysix.common.TwentySixConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.placement.PlacementContext;
import net.minecraft.world.level.levelgen.placement.PlacementFilter;
import net.minecraft.world.level.levelgen.placement.PlacementModifierType;

import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

/**
 * Placement filter "twentysix:config_flag": keeps the position only while a config switch is on (features that the
 * config turns off without removing their biome).
 */
public class ConfigFlagFilter extends PlacementFilter {
    public static final Codec<ConfigFlagFilter> CODEC = com.mojang.serialization.Codec.STRING.fieldOf("flag")
            .xmap(ConfigFlagFilter::new, (ConfigFlagFilter f) -> f.flag).codec();
    static Supplier<PlacementModifierType<ConfigFlagFilter>> type;
    private final String flag;

    public ConfigFlagFilter(String flag) {
        this.flag = flag;
    }

    private static BooleanSupplier flag(String name) {
        return switch (name) {
            case "sulfur_springs" -> () -> TwentySixConfig.get(TwentySixConfig.CC_ENABLED, true)
                    && TwentySixConfig.get(TwentySixConfig.CC_ENABLE_SULFUR_SPRINGS, true);
            default -> () -> true;
        };
    }

    @Override
    protected boolean shouldPlace(PlacementContext context, RandomSource random, BlockPos pos) {
        return flag(this.flag).getAsBoolean();
    }

    @Override
    public PlacementModifierType<?> type() {
        return type.get();
    }
}
