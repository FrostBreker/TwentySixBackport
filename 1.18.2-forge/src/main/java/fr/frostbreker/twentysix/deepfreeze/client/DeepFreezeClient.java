package fr.frostbreker.twentysix.deepfreeze.client;

import fr.frostbreker.twentysix.deepfreeze.init.ModEntities;
import fr.frostbreker.twentysix.deepfreeze.init.ModParticles;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.ParticleFactoryRegisterEvent;

/**
 * Client registrations of Deep Freeze (only called on the physical client).
 */
public final class DeepFreezeClient {
    private DeepFreezeClient() {
    }

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(DeepFreezeClient::onRegisterParticles);
        modEventBus.addListener(DeepFreezeClient::onRegisterRenderers);
        modEventBus.addListener(DeepFreezeClient::onRegisterLayers);
        modEventBus.addListener(DeepFreezeClient::onClientSetup);
    }

    private static void onRegisterParticles(ParticleFactoryRegisterEvent event) {
        net.minecraft.client.Minecraft.getInstance().particleEngine.register(ModParticles.FREEZING_TYPE, FreezingParticle.Provider::new);
    }

    private static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.ICE_BALL.get(), ThrownItemRenderer::new);
        event.registerEntityRenderer(ModEntities.FROSTBITE.get(), FrostbiteRenderer::new);
    }

    private static void onRegisterLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(FrostbiteRenderer.FROSTBITE, FrostbiteRenderer::createBodyLayer);
        event.registerLayerDefinition(FrostbiteRenderer.FROSTBITE_OUTER_LAYER, FrostbiteRenderer::createOuterLayer);
    }

    private static void onClientSetup(net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent event) {
        // ContainerScreen is a MenuAccess<ChestMenu>: register with ChestMenu as the menu type.
        event.enqueueWork(() -> net.minecraft.client.gui.screens.MenuScreens.<net.minecraft.world.inventory.ChestMenu, JukeboxPlaylistScreen>register(
                fr.frostbreker.twentysix.deepfreeze.init.ModMenus.JUKEBOX.get(),
                (menu, inventory, title) -> new JukeboxPlaylistScreen((fr.frostbreker.twentysix.deepfreeze.jukebox.JukeboxPlaylistMenu) menu, inventory, title)));
    }
}
