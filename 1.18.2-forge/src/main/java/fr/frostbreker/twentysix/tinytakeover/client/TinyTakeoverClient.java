package fr.frostbreker.twentysix.tinytakeover.client;

import fr.frostbreker.twentysix.tinytakeover.client.baby.BabyModels;
import fr.frostbreker.twentysix.tinytakeover.init.TTRegistries;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.client.event.ParticleFactoryRegisterEvent;

/**
 * Client side of Tiny Takeover: particles and baby models (04).
 */
public final class TinyTakeoverClient {
    private TinyTakeoverClient() {
    }

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(TinyTakeoverClient::onRegisterParticles);
        BabyModels.init(modEventBus);
    }

    private static void onRegisterParticles(ParticleFactoryRegisterEvent event) {
        net.minecraft.client.Minecraft.getInstance().particleEngine.register(TTRegistries.PAUSE_MOB_GROWTH.get(), MobGrowthParticle.PauseProvider::new);
        net.minecraft.client.Minecraft.getInstance().particleEngine.register(TTRegistries.RESET_MOB_GROWTH.get(), MobGrowthParticle.ResetProvider::new);
    }
}
