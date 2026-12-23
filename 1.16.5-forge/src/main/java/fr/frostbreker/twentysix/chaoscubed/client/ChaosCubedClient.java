package fr.frostbreker.twentysix.chaoscubed.client;

import fr.frostbreker.twentysix.chaoscubed.init.CCEntities;
import fr.frostbreker.twentysix.chaoscubed.init.CCParticles;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.client.event.ParticleFactoryRegisterEvent;

/**
 * Client setup of Chaos Cubed: particle providers (render layers are in the models).
 */
public final class ChaosCubedClient {
    private ChaosCubedClient() {
    }

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(ChaosCubedClient::onRegisterParticles);
        modEventBus.addListener((net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent event) ->
                net.minecraftforge.fml.client.registry.RenderingRegistry.registerEntityRenderingHandler(CCEntities.SULFUR_CUBE.get(), SulfurCubeRenderer::new));
    }

    private static void onRegisterParticles(ParticleFactoryRegisterEvent event) {
        net.minecraft.client.Minecraft.getInstance().particleEngine.register(CCParticles.SULFUR_BUBBLES.get(), SulfurBubbleParticle.Provider::new);
        net.minecraft.client.Minecraft.getInstance().particleEngine.register(CCParticles.SULFUR_CUBE_GOO.get(), SulfurCubeGooParticle.Provider::new);
        net.minecraft.client.Minecraft.getInstance().particleEngine.register(CCParticles.NOXIOUS_GAS.get(), NoxiousGasParticle.Provider::new);
        net.minecraft.client.Minecraft.getInstance().particleEngine.register(CCParticles.NOXIOUS_GAS_CLOUD.get(), new NoxiousGasCloudParticle.Provider());
        net.minecraft.client.Minecraft.getInstance().particleEngine.register(CCParticles.GEYSER.get(), new GeyserEruptionParticle.Provider());
        net.minecraft.client.Minecraft.getInstance().particleEngine.register(CCParticles.GEYSER_PLUME.get(), GeyserPlumeParticle.Provider::new);
        net.minecraft.client.Minecraft.getInstance().particleEngine.register(CCParticles.GEYSER_BASE.get(), GeyserBaseParticle.Provider::new);
        net.minecraft.client.Minecraft.getInstance().particleEngine.register(CCParticles.GEYSER_POOF.get(), GeyserBaseParticle.Provider::new);
    }
}
