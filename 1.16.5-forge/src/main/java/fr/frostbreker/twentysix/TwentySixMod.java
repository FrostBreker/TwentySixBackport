package fr.frostbreker.twentysix;

import org.apache.logging.log4j.LogManager;
import fr.frostbreker.twentysix.chaoscubed.ChaosCubedModule;
import fr.frostbreker.twentysix.common.TwentySixConfig;
import fr.frostbreker.twentysix.deepfreeze.DeepFreezeModule;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import org.apache.logging.log4j.Logger;

/**
 * TwentySixBackport: the Minecraft Java 2026 game drops (26.x) as modules of one mod.
 * Registers the shared config and creative tab, then initializes every module.
 */
@Mod(TwentySixMod.MOD_ID)
public class TwentySixMod {
    public static final String MOD_ID = "twentysix";
    public static final Logger LOGGER = LogManager.getLogger();

    public TwentySixMod() {
        IEventBus modEventBus = net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext.get().getModEventBus();
        net.minecraftforge.fml.ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, TwentySixConfig.SPEC, "twentysix-common.toml");

        fr.frostbreker.twentysix.common.worldgen.ModWorldGen.register(modEventBus);
        modEventBus.addListener((net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent event) ->
                event.enqueueWork(() -> {
                    fr.frostbreker.twentysix.common.VanillaMaps.register();
                    fr.frostbreker.twentysix.common.HarvestTools.apply();
                }));
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(fr.frostbreker.twentysix.common.VanillaMaps.class);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(fr.frostbreker.twentysix.common.worldgen.BiomeSpawns.class);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(fr.frostbreker.twentysix.common.compat.KnownMovement.class);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(fr.frostbreker.twentysix.common.compat.Frost.class);
        if (net.minecraftforge.fml.loading.FMLEnvironment.dist.isClient()) {
            modEventBus.addListener((net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent event) ->
                    event.enqueueWork(() -> fr.frostbreker.twentysix.common.client.RenderLayers.register()));
        }
        DeepFreezeModule.init(modEventBus);
        ChaosCubedModule.init(modEventBus);
        fr.frostbreker.twentysix.wildernessbound.WildernessBoundModule.init(modEventBus);
        fr.frostbreker.twentysix.tinytakeover.TinyTakeoverModule.init(modEventBus);
    }

    public static ResourceLocation id(String path) {
        return new ResourceLocation(MOD_ID, path);
    }
}
