package fr.frostbreker.twentysix.wildernessbound.client;

import fr.frostbreker.twentysix.wildernessbound.init.WBBlocks;
import fr.frostbreker.twentysix.wildernessbound.init.WBEntities;
import fr.frostbreker.twentysix.wildernessbound.init.WBParticles;
import net.minecraft.client.renderer.Atlases;
import net.minecraftforge.client.event.ParticleFactoryRegisterEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

/**
 * Client registrations of Wilderness Bound.
 */
public final class WildernessBoundClient {
    private WildernessBoundClient() {
    }

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(WildernessBoundClient::onRegisterParticles);
        modEventBus.addListener((FMLClientSetupEvent event) -> {
            RenderingRegistry.registerEntityRenderingHandler(WBEntities.CUSHION.get(), CushionRenderer::new);
            RenderingRegistry.registerEntityRenderingHandler(WBEntities.POPLAR_BOAT.get(), manager -> new PoplarBoatRenderer(manager, false));
            RenderingRegistry.registerEntityRenderingHandler(WBEntities.POPLAR_CHEST_BOAT.get(), manager -> new PoplarBoatRenderer(manager, true));
            net.minecraftforge.fml.client.registry.ClientRegistry.bindTileEntityRenderer(WBBlocks.HANGING_SIGN_ENTITY.get(), HangingSignRenderer::new);
        });
        modEventBus.addListener((FMLClientSetupEvent event) -> event.enqueueWork(() -> Atlases.addWoodType(WBBlocks.POPLAR_WOOD_TYPE)));
    }

    private static void onRegisterParticles(ParticleFactoryRegisterEvent event) {
        net.minecraft.client.Minecraft.getInstance().particleEngine.register(WBParticles.RED_POPLAR_LEAVES.get(), PoplarLeafParticle.Provider::new);
        net.minecraft.client.Minecraft.getInstance().particleEngine.register(WBParticles.ORANGE_POPLAR_LEAVES.get(), PoplarLeafParticle.Provider::new);
        net.minecraft.client.Minecraft.getInstance().particleEngine.register(WBParticles.YELLOW_POPLAR_LEAVES.get(), PoplarLeafParticle.Provider::new);
    }
}
