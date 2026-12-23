package fr.frostbreker.twentysix.deepfreeze.client;

import fr.frostbreker.twentysix.deepfreeze.init.ModEntities;
import fr.frostbreker.twentysix.deepfreeze.init.ModParticles;
import net.minecraft.client.renderer.entity.SpriteRenderer;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.client.event.ParticleFactoryRegisterEvent;

/**
 * Client registrations of Deep Freeze (only called on the physical client).
 */
public final class DeepFreezeClient {
    private DeepFreezeClient() {
    }

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(DeepFreezeClient::onRegisterParticles);
        modEventBus.addListener(DeepFreezeClient::onClientSetup);
    }

    private static void onRegisterParticles(ParticleFactoryRegisterEvent event) {
        net.minecraft.client.Minecraft.getInstance().particleEngine.register(ModParticles.FREEZING_TYPE, FreezingParticle.Provider::new);
    }

    private static void onClientSetup(net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent event) {
        net.minecraftforge.fml.client.registry.RenderingRegistry.registerEntityRenderingHandler(ModEntities.ICE_BALL.get(),
                manager -> new SpriteRenderer<>(manager, net.minecraft.client.Minecraft.getInstance().getItemRenderer()));
        net.minecraftforge.fml.client.registry.RenderingRegistry.registerEntityRenderingHandler(ModEntities.FROSTBITE.get(), FrostbiteRenderer::new);
        // ContainerScreen is a MenuAccess<ChestMenu>: register with ChestMenu as the menu type.
        event.enqueueWork(() -> net.minecraft.client.gui.ScreenManager.<net.minecraft.inventory.container.ChestContainer, JukeboxPlaylistScreen>register(
                fr.frostbreker.twentysix.deepfreeze.init.ModMenus.JUKEBOX.get(),
                (menu, inventory, title) -> new JukeboxPlaylistScreen((fr.frostbreker.twentysix.deepfreeze.jukebox.JukeboxPlaylistMenu) menu, inventory, title)));
    }
}
