package fr.frostbreker.twentysix.chaoscubed.client;

import fr.frostbreker.twentysix.chaoscubed.init.CCEntities;
import fr.frostbreker.twentysix.chaoscubed.init.CCParticles;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;

/**
 * Client setup of Chaos Cubed: particle providers (render layers are in the models).
 */
public final class ChaosCubedClient {
    private ChaosCubedClient() {
    }

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(ChaosCubedClient::onRegisterParticles);
        modEventBus.addListener(ChaosCubedClient::onRegisterRenderers);
        modEventBus.addListener(ChaosCubedClient::onRegisterLayers);
    }

    private static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(CCEntities.SULFUR_CUBE.get(), SulfurCubeRenderer::new);
    }

    private static void onRegisterLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(SulfurCubeRenderer.SULFUR_CUBE, SulfurCubeModel::createOuterBodyLayer);
        event.registerLayerDefinition(SulfurCubeRenderer.SULFUR_CUBE_INNER, SulfurCubeModel::createInnerBodyLayer);
        event.registerLayerDefinition(SulfurCubeRenderer.SULFUR_CUBE_SMALL, SulfurCubeModel::createSmallOuterBodyLayer);
        event.registerLayerDefinition(SulfurCubeRenderer.SULFUR_CUBE_SMALL_INNER, SulfurCubeModel::createSmallInnerBodyLayer);
    }

    private static void onRegisterParticles(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(CCParticles.SULFUR_BUBBLES.get(), SulfurBubbleParticle.Provider::new);
        event.registerSpriteSet(CCParticles.SULFUR_CUBE_GOO.get(), SulfurCubeGooParticle.Provider::new);
        event.registerSpriteSet(CCParticles.NOXIOUS_GAS.get(), NoxiousGasParticle.Provider::new);
        event.registerSpecial(CCParticles.NOXIOUS_GAS_CLOUD.get(), new NoxiousGasCloudParticle.Provider());
        event.registerSpecial(CCParticles.GEYSER.get(), new GeyserEruptionParticle.Provider());
        event.registerSpriteSet(CCParticles.GEYSER_PLUME.get(), GeyserPlumeParticle.Provider::new);
        event.registerSpriteSet(CCParticles.GEYSER_BASE.get(), GeyserBaseParticle.Provider::new);
        event.registerSpriteSet(CCParticles.GEYSER_POOF.get(), GeyserBaseParticle.Provider::new);
    }
}
