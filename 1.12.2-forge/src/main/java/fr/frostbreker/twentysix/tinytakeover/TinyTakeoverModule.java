package fr.frostbreker.twentysix.tinytakeover;

import fr.frostbreker.frostbackport.api.BackportCapabilities;
import fr.frostbreker.twentysix.common.TwentySixConfig;
import fr.frostbreker.twentysix.common.compat.TabOutput;
import fr.frostbreker.twentysix.tinytakeover.init.TTRegistries;
import net.minecraft.init.Blocks;
import net.minecraftforge.common.MinecraftForge;

/**
 * Tiny Takeover (26.1): golden dandelion, sound variants, baby sounds and models, trumpet, vanilla changes.
 */
public final class TinyTakeoverModule {
    public static final String FEATURE = "twentysix:tiny_takeover";

    private TinyTakeoverModule() {
    }

    public static boolean enabled() {
        return TwentySixConfig.get(TwentySixConfig.TT_ENABLED, true);
    }

    public static void init() {
        TTRegistries.register();
        MinecraftForge.EVENT_BUS.register(TinyTakeoverEvents.class);
        BackportCapabilities.registerFeature(FEATURE, TinyTakeoverModule::enabled);
        BackportCapabilities.registerFeature("twentysix:tiny_takeover_golden_dandelion",
                () -> enabled() && TwentySixConfig.get(TwentySixConfig.TT_ENABLE_GOLDEN_DANDELION, true));
        BackportCapabilities.registerFeature("twentysix:tiny_takeover_name_tag", TinyTakeoverModule::nameTagChanges);
        BackportCapabilities.registerFeature("twentysix:tiny_takeover_stonecutter",
                () -> enabled() && TwentySixConfig.get(TwentySixConfig.TT_ENABLE_STONECUTTER_RECIPES, true));
    }

    public static boolean nameTagChanges() {
        return enabled() && TwentySixConfig.get(TwentySixConfig.TT_ENABLE_NAME_TAG_CHANGES, true);
    }

    /** 01 §1: flower pot, flammability 60/100 (as the dandelion). */
    public static void setup() {
        Blocks.FIRE.setFireInfo(TTRegistries.GOLDEN_DANDELION.get(), 60, 100);
    }

    /** 07 §4: Tiny Takeover section of the TwentySix tab. */
    public static void fillCreativeTab(TabOutput output) {
        TabOutput.acceptIfFeatureEnabled(output, TTRegistries.GOLDEN_DANDELION_ITEM.get(), FEATURE);
    }
}
