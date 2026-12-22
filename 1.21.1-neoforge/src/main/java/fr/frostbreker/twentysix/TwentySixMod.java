package fr.frostbreker.twentysix;

import com.mojang.logging.LogUtils;
import fr.frostbreker.twentysix.chaoscubed.ChaosCubedModule;
import fr.frostbreker.twentysix.common.TwentySixConfig;
import fr.frostbreker.twentysix.common.TwentySixCreativeTab;
import fr.frostbreker.twentysix.common.worldgen.ModWorldgenTypes;
import fr.frostbreker.twentysix.deepfreeze.DeepFreezeModule;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import org.slf4j.Logger;

/**
 * TwentySixBackport: the Minecraft Java 2026 game drops (26.x) as modules of one mod.
 * Registers the shared config and creative tab, then initializes every module.
 */
@Mod(TwentySixMod.MOD_ID)
public class TwentySixMod {
    public static final String MOD_ID = "twentysix";
    public static final Logger LOGGER = LogUtils.getLogger();

    public TwentySixMod(IEventBus modEventBus, ModContainer modContainer) {
        modContainer.registerConfig(ModConfig.Type.COMMON, TwentySixConfig.SPEC, "twentysix-common.toml");
        TwentySixCreativeTab.register(modEventBus);

        ModWorldgenTypes.register(modEventBus);
        DeepFreezeModule.init(modEventBus);
        ChaosCubedModule.init(modEventBus);
        fr.frostbreker.twentysix.wildernessbound.WildernessBoundModule.init(modEventBus);
        fr.frostbreker.twentysix.tinytakeover.TinyTakeoverModule.init(modEventBus);
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
