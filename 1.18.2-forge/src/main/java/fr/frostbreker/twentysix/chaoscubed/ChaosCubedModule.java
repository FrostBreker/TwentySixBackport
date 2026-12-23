package fr.frostbreker.twentysix.chaoscubed;

import fr.frostbreker.twentysix.common.compat.TabOutput;
import fr.frostbreker.frostbackport.api.BackportCapabilities;
import fr.frostbreker.twentysix.chaoscubed.client.ChaosCubedClient;
import fr.frostbreker.twentysix.chaoscubed.init.CCBlockEntities;
import fr.frostbreker.twentysix.chaoscubed.init.CCBlocks;
import fr.frostbreker.twentysix.chaoscubed.init.CCEntities;
import fr.frostbreker.twentysix.chaoscubed.init.CCParticles;
import fr.frostbreker.twentysix.chaoscubed.init.CCItems;
import fr.frostbreker.twentysix.chaoscubed.init.CCSounds;
import fr.frostbreker.twentysix.common.TwentySixConfig;
import net.minecraft.world.item.Items;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.IEventBus;
import fr.frostbreker.twentysix.common.compat.DeferredBlock;
import net.minecraftforge.fml.loading.FMLEnvironment;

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
        modEventBus.addListener((net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent event) ->
                event.enqueueWork(fr.frostbreker.twentysix.chaoscubed.entity.EquipSulfurCubeDispenseBehavior::registerAll));
        BackportCapabilities.registerFeature(FEATURE, ChaosCubedModule::enabled);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(fr.frostbreker.twentysix.chaoscubed.CCVanillaChanges.class);
    }

    /** Entries of the TwentySix tab (07 §5 order: sulfur family, potent sulfur, spike, cinnabar family, items). */
    public static void fillCreativeTab(TabOutput output) {
        List<DeferredBlock<?>> order = new ArrayList<>(CCItems.BLOCK_ITEMS.keySet());
        order.remove(CCBlocks.POTENT_SULFUR);
        order.remove(CCBlocks.SULFUR_SPIKE);
        order.add(order.indexOf(CCBlocks.CHISELED_SULFUR) + 1, CCBlocks.POTENT_SULFUR);
        order.add(order.indexOf(CCBlocks.POTENT_SULFUR) + 1, CCBlocks.SULFUR_SPIKE);
        for (DeferredBlock<?> block : order) {
            TabOutput.acceptIfFeatureEnabled(output, CCItems.BLOCK_ITEMS.get(block).get(), FEATURE);
        }
        TabOutput.acceptIfFeatureEnabled(output, CCItems.SULFUR_CUBE_BUCKET.get(), FEATURE);
        TabOutput.acceptIfFeatureEnabled(output, CCItems.MUSIC_DISC_BOUNCE.get(), FEATURE);
        TabOutput.acceptIfFeatureEnabled(output, CCItems.SULFUR_CUBE_SPAWN_EGG.get(), FEATURE);
    }
}
