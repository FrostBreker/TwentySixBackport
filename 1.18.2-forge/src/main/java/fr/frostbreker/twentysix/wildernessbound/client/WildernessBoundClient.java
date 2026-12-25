package fr.frostbreker.twentysix.wildernessbound.client;

import fr.frostbreker.twentysix.wildernessbound.init.WBBlocks;
import fr.frostbreker.twentysix.wildernessbound.init.WBEntities;
import fr.frostbreker.twentysix.wildernessbound.init.WBParticles;
import net.minecraft.client.renderer.Sheets;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.ParticleFactoryRegisterEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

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
        modEventBus.addListener((EntityRenderersEvent.RegisterLayerDefinitions event) ->
                event.registerLayerDefinition(HangingSignRenderer.LAYER, HangingSignRenderer::createLayer));
        modEventBus.addListener((EntityRenderersEvent.RegisterLayerDefinitions event) ->
                event.registerLayerDefinition(PoplarChestBoatModel.CHEST_BOAT_LAYER, PoplarChestBoatModel::createChestBoatLayer));
        modEventBus.addListener((EntityRenderersEvent.RegisterRenderers event) -> {
            event.registerEntityRenderer(WBEntities.CUSHION.get(), CushionRenderer::new);
            event.registerEntityRenderer(WBEntities.POPLAR_BOAT.get(), context -> new PoplarBoatRenderer(context, false));
            event.registerEntityRenderer(WBEntities.POPLAR_CHEST_BOAT.get(), context -> new PoplarBoatRenderer(context, true));
            event.registerBlockEntityRenderer(WBBlocks.HANGING_SIGN_ENTITY.get(), HangingSignRenderer::new);
        });
        modEventBus.addListener((FMLClientSetupEvent event) -> event.enqueueWork(() -> Sheets.addWoodType(WBBlocks.POPLAR_WOOD_TYPE)));
    }

    private static void onRegisterParticles(ParticleFactoryRegisterEvent event) {
        net.minecraft.client.Minecraft.getInstance().particleEngine.register(WBParticles.RED_POPLAR_LEAVES.get(), PoplarLeafParticle.Provider::new);
        net.minecraft.client.Minecraft.getInstance().particleEngine.register(WBParticles.ORANGE_POPLAR_LEAVES.get(), PoplarLeafParticle.Provider::new);
        net.minecraft.client.Minecraft.getInstance().particleEngine.register(WBParticles.YELLOW_POPLAR_LEAVES.get(), PoplarLeafParticle.Provider::new);
    }
}
