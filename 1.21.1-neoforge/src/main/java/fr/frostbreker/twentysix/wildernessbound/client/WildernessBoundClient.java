package fr.frostbreker.twentysix.wildernessbound.client;

import fr.frostbreker.twentysix.wildernessbound.init.WBBlocks;
import fr.frostbreker.twentysix.wildernessbound.init.WBEntities;
import fr.frostbreker.twentysix.wildernessbound.init.WBParticles;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.minecraft.client.renderer.Sheets;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;

/**
 * Client registrations of Wilderness Bound.
 */
public final class WildernessBoundClient {
    private WildernessBoundClient() {
    }

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(WildernessBoundClient::onRegisterParticles);
        modEventBus.addListener((EntityRenderersEvent.RegisterLayerDefinitions event) ->
                event.registerLayerDefinition(CushionModel.LAYER, CushionModel::createLayer));
        modEventBus.addListener((EntityRenderersEvent.RegisterRenderers event) ->
                event.registerEntityRenderer(WBEntities.CUSHION.get(), CushionRenderer::new));
        modEventBus.addListener((FMLClientSetupEvent event) -> event.enqueueWork(() -> Sheets.addWoodType(WBBlocks.POPLAR_WOOD_TYPE)));
    }

    private static void onRegisterParticles(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(WBParticles.RED_POPLAR_LEAVES.get(), PoplarLeafParticle.Provider::new);
        event.registerSpriteSet(WBParticles.ORANGE_POPLAR_LEAVES.get(), PoplarLeafParticle.Provider::new);
        event.registerSpriteSet(WBParticles.YELLOW_POPLAR_LEAVES.get(), PoplarLeafParticle.Provider::new);
    }
}
