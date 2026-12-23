package fr.frostbreker.twentysix.chaoscubed;

import fr.frostbreker.frostbackport.api.BackportCapabilities;
import fr.frostbreker.frostbackport.api.CreativeVisibilityHelper;
import fr.frostbreker.twentysix.chaoscubed.client.ChaosCubedClient;
import fr.frostbreker.twentysix.chaoscubed.init.CCBlockEntities;
import fr.frostbreker.twentysix.chaoscubed.init.CCBlocks;
import fr.frostbreker.twentysix.chaoscubed.init.CCEntities;
import fr.frostbreker.twentysix.chaoscubed.init.CCParticles;
import fr.frostbreker.twentysix.chaoscubed.init.CCItems;
import fr.frostbreker.twentysix.chaoscubed.init.CCSounds;
import fr.frostbreker.twentysix.common.CreativeTabs;
import fr.frostbreker.twentysix.common.TwentySixConfig;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Items;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.IEventBus;
import fr.frostbreker.twentysix.common.compat.DeferredBlock;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;

import java.util.ArrayList;
import java.util.List;

/**
 * Chaos Cubed (Minecraft Java 26.2) module.
 */
public final class ChaosCubedModule {
    /** FrostBackportLib feature gating the recipes and Creative entries of this module. */
    public static final String FEATURE = "twentysix:chaos_cubed";

    private ChaosCubedModule() {
    }

    public static boolean enabled() {
        return TwentySixConfig.get(TwentySixConfig.CC_ENABLED, true);
    }

    public static void init(IEventBus modEventBus) {
        CCSounds.register(modEventBus);
        CCBlocks.register(modEventBus);
        CCItems.register(modEventBus);
        CCBlockEntities.register(modEventBus);
        CCEntities.register(modEventBus);
        CCParticles.register(modEventBus);
        if (FMLEnvironment.dist == Dist.CLIENT) {
            ChaosCubedClient.init(modEventBus);
        }
        modEventBus.addListener(ChaosCubedModule::onBuildCreativeTabs);
        modEventBus.addListener((net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent event) ->
                event.enqueueWork(fr.frostbreker.twentysix.chaoscubed.entity.EquipSulfurCubeDispenseBehavior::registerAll));
        BackportCapabilities.registerFeature(FEATURE, ChaosCubedModule::enabled);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(fr.frostbreker.twentysix.chaoscubed.CCVanillaChanges.class);
    }

    /** Entries of the TwentySix tab (07 §5 order: sulfur family, potent sulfur, spike, cinnabar family, items). */
    public static void fillCreativeTab(CreativeModeTab.Output output) {
        List<DeferredBlock<?>> order = new ArrayList<>(CCItems.BLOCK_ITEMS.keySet());
        order.remove(CCBlocks.POTENT_SULFUR);
        order.remove(CCBlocks.SULFUR_SPIKE);
        order.add(order.indexOf(CCBlocks.CHISELED_SULFUR) + 1, CCBlocks.POTENT_SULFUR);
        order.add(order.indexOf(CCBlocks.POTENT_SULFUR) + 1, CCBlocks.SULFUR_SPIKE);
        for (DeferredBlock<?> block : order) {
            CreativeVisibilityHelper.acceptIfFeatureEnabled(output, CCItems.BLOCK_ITEMS.get(block).get(), FEATURE);
        }
        CreativeVisibilityHelper.acceptIfFeatureEnabled(output, CCItems.SULFUR_CUBE_BUCKET.get(), FEATURE);
        CreativeVisibilityHelper.acceptIfFeatureEnabled(output, CCItems.MUSIC_DISC_BOUNCE.get(), FEATURE);
        CreativeVisibilityHelper.acceptIfFeatureEnabled(output, CCItems.SULFUR_CUBE_SPAWN_EGG.get(), FEATURE);
    }

    /** Vanilla tabs: 26.2 puts the new stones after the tuff family and the spike after pointed dripstone. */
    private static void onBuildCreativeTabs(BuildCreativeModeTabContentsEvent event) {
        if (CreativeVisibilityHelper.shouldHideUnavailable() && !BackportCapabilities.isFeatureEnabled(FEATURE)) {
            return;
        }
        if (event.getTabKey() == CreativeModeTabs.BUILDING_BLOCKS) {
            CreativeTabs.insertAfter(event, Items.DEEPSLATE_TILE_WALL, List.of(
                    CCBlocks.SULFUR, CCBlocks.SULFUR_STAIRS, CCBlocks.SULFUR_SLAB, CCBlocks.SULFUR_WALL,
                    CCBlocks.POLISHED_SULFUR, CCBlocks.POLISHED_SULFUR_STAIRS, CCBlocks.POLISHED_SULFUR_SLAB, CCBlocks.POLISHED_SULFUR_WALL,
                    CCBlocks.SULFUR_BRICKS, CCBlocks.SULFUR_BRICK_STAIRS, CCBlocks.SULFUR_BRICK_SLAB, CCBlocks.SULFUR_BRICK_WALL,
                    CCBlocks.CHISELED_SULFUR,
                    CCBlocks.CINNABAR, CCBlocks.CINNABAR_STAIRS, CCBlocks.CINNABAR_SLAB, CCBlocks.CINNABAR_WALL,
                    CCBlocks.POLISHED_CINNABAR, CCBlocks.POLISHED_CINNABAR_STAIRS, CCBlocks.POLISHED_CINNABAR_SLAB, CCBlocks.POLISHED_CINNABAR_WALL,
                    CCBlocks.CINNABAR_BRICKS, CCBlocks.CINNABAR_BRICK_STAIRS, CCBlocks.CINNABAR_BRICK_SLAB, CCBlocks.CINNABAR_BRICK_WALL,
                    CCBlocks.CHISELED_CINNABAR));
        }
        if (event.getTabKey() == CreativeModeTabs.NATURAL_BLOCKS) {
            CreativeTabs.insertAfter(event, Items.TUFF, List.of(CCBlocks.SULFUR, CCBlocks.POTENT_SULFUR, CCBlocks.CINNABAR));
            CreativeTabs.insertAfter(event, Items.POINTED_DRIPSTONE, List.of(CCBlocks.SULFUR_SPIKE));
        }
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            CreativeTabs.insertAfter(event, Items.TADPOLE_BUCKET, List.of(CCItems.SULFUR_CUBE_BUCKET));
            CreativeTabs.insertAfter(event, Items.MUSIC_DISC_RELIC, List.of(CCItems.MUSIC_DISC_BOUNCE));
        }
        if (event.getTabKey() == CreativeModeTabs.SPAWN_EGGS) {
            CreativeTabs.insertAfter(event, Items.STRIDER_SPAWN_EGG, List.of(CCItems.SULFUR_CUBE_SPAWN_EGG));
        }
    }
}
