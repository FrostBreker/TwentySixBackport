package fr.frostbreker.twentysix.wildernessbound.worldgen;

import com.mojang.serialization.Codec;
import fr.frostbreker.twentysix.common.TwentySixConfig;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadType;

/**
 * The 26.4.1 abandoned_camp random_spread (spacing 37, separation 8, linear), with the spacing and separation read
 * from the config (04 §5.2) when the world is loaded. The placement is the vanilla record, the only one that /locate
 * knows here; RandomSpreadPlacementMixin stops it when the camps are disabled.
 */
public final class CampSpreadPlacement {
    public static final int SALT = 91231127;
    public static final Codec<RandomSpreadStructurePlacement> CODEC = Codec.INT.fieldOf("salt")
            .xmap(CampSpreadPlacement::create, RandomSpreadStructurePlacement::salt).codec();

    private CampSpreadPlacement() {
    }

    private static RandomSpreadStructurePlacement create(int salt) {
        int spacing = TwentySixConfig.get(TwentySixConfig.WB_ABANDONED_CAMP_SPACING, 37);
        int separation = Math.min(TwentySixConfig.get(TwentySixConfig.WB_ABANDONED_CAMP_SEPARATION, 8), spacing - 1);
        return new RandomSpreadStructurePlacement(spacing, separation, RandomSpreadType.LINEAR, salt);
    }

    public static boolean enabled() {
        return TwentySixConfig.get(TwentySixConfig.WB_ENABLED, true) && TwentySixConfig.get(TwentySixConfig.WB_ENABLE_ABANDONED_CAMPS, true);
    }
}
