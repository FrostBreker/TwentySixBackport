package fr.frostbreker.twentysix.chaoscubed;

import fr.frostbreker.frostbackport.api.BackportCapabilities;
import fr.frostbreker.twentysix.TwentySixMod;
import fr.frostbreker.twentysix.chaoscubed.block.PotentSulfurBlockEntity;
import fr.frostbreker.twentysix.chaoscubed.entity.EquipSulfurCubeDispenseBehavior;
import fr.frostbreker.twentysix.chaoscubed.init.CCBlocks;
import fr.frostbreker.twentysix.chaoscubed.init.CCEntities;
import fr.frostbreker.twentysix.chaoscubed.init.CCItems;
import fr.frostbreker.twentysix.chaoscubed.init.CCParticles;
import fr.frostbreker.twentysix.chaoscubed.init.CCSounds;
import fr.frostbreker.twentysix.common.TwentySixConfig;
import fr.frostbreker.twentysix.common.compat.DeferredBlock;
import fr.frostbreker.twentysix.common.compat.TabOutput;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.registry.GameRegistry;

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

    public static void init() {
        CCSounds.register();
        CCBlocks.register();
        CCItems.register();
        CCEntities.register();
        CCParticles.register();
        BackportCapabilities.registerFeature(FEATURE, ChaosCubedModule::enabled);
        MinecraftForge.EVENT_BUS.register(BedBounce.class);
        MinecraftForge.EVENT_BUS.register(CCVanillaChanges.class);
    }

    public static void setup() {
        GameRegistry.registerTileEntity(PotentSulfurBlockEntity.class, TwentySixMod.id("potent_sulfur"));
        EquipSulfurCubeDispenseBehavior.registerAll();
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
