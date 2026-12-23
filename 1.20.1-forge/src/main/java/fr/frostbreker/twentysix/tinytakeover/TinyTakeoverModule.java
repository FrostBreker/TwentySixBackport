package fr.frostbreker.twentysix.tinytakeover;

import fr.frostbreker.frostbackport.api.BackportCapabilities;
import fr.frostbreker.frostbackport.api.CreativeVisibilityHelper;
import fr.frostbreker.twentysix.common.CreativeTabs;
import fr.frostbreker.twentysix.common.TwentySixConfig;
import fr.frostbreker.twentysix.common.loot.RemoveItemsModifier;
import fr.frostbreker.twentysix.tinytakeover.client.TinyTakeoverClient;
import fr.frostbreker.twentysix.tinytakeover.init.TTRegistries;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FireBlock;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;

import java.util.List;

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

    public static void init(IEventBus modEventBus) {
        TTRegistries.register(modEventBus);
        MinecraftForge.EVENT_BUS.register(TinyTakeoverEvents.class);
        if (FMLEnvironment.dist == Dist.CLIENT) {
            TinyTakeoverClient.init(modEventBus);
        }
        modEventBus.addListener(TinyTakeoverModule::onBuildCreativeTabs);
        modEventBus.addListener((FMLCommonSetupEvent event) -> event.enqueueWork(TinyTakeoverModule::setup));
        BackportCapabilities.registerFeature(FEATURE, TinyTakeoverModule::enabled);
        BackportCapabilities.registerFeature("twentysix:tiny_takeover_golden_dandelion",
                () -> enabled() && TwentySixConfig.get(TwentySixConfig.TT_ENABLE_GOLDEN_DANDELION, true));
        BackportCapabilities.registerFeature("twentysix:tiny_takeover_name_tag", TinyTakeoverModule::nameTagChanges);
        BackportCapabilities.registerFeature("twentysix:tiny_takeover_stonecutter",
                () -> enabled() && TwentySixConfig.get(TwentySixConfig.TT_ENABLE_STONECUTTER_RECIPES, true));
        RemoveItemsModifier.enabled = TinyTakeoverModule::nameTagChanges;
    }

    private static boolean nameTagChanges() {
        return enabled() && TwentySixConfig.get(TwentySixConfig.TT_ENABLE_NAME_TAG_CHANGES, true);
    }

    /** 01 §1: flower pot, flammability 60/100 (as the dandelion). */
    private static void setup() {
        ((FlowerPotBlock) Blocks.FLOWER_POT).addPlant(TTRegistries.GOLDEN_DANDELION.getId(), TTRegistries.POTTED_GOLDEN_DANDELION);
        ((FireBlock) Blocks.FIRE).setFlammable(TTRegistries.GOLDEN_DANDELION.get(), 60, 100);
    }

    /** 07 §4: Tiny Takeover section of the TwentySix tab. */
    public static void fillCreativeTab(CreativeModeTab.Output output) {
        CreativeVisibilityHelper.acceptIfFeatureEnabled(output, TTRegistries.GOLDEN_DANDELION_ITEM.get(), FEATURE);
    }

    private static void onBuildCreativeTabs(BuildCreativeModeTabContentsEvent event) {
        if (CreativeVisibilityHelper.shouldHideUnavailable() && !BackportCapabilities.isFeatureEnabled(FEATURE)) {
            return;
        }
        if (event.getTabKey() == CreativeModeTabs.NATURAL_BLOCKS) {
            CreativeTabs.insertAfter(event, Items.DANDELION, List.of(TTRegistries.GOLDEN_DANDELION));
        }
    }
}
