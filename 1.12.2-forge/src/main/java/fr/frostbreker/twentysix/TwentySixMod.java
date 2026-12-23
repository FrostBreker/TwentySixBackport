package fr.frostbreker.twentysix;

import fr.frostbreker.twentysix.chaoscubed.ChaosCubedModule;
import fr.frostbreker.twentysix.common.HarvestTools;
import fr.frostbreker.twentysix.common.OreNames;
import fr.frostbreker.twentysix.common.TwentySixConfig;
import fr.frostbreker.twentysix.common.VanillaMaps;
import fr.frostbreker.twentysix.common.command.CommandTwentySix;
import fr.frostbreker.twentysix.common.compat.Frost;
import fr.frostbreker.twentysix.common.compat.KnownMovement;
import fr.frostbreker.twentysix.common.worldgen.ModWorldGen;
import fr.frostbreker.twentysix.deepfreeze.DeepFreezeModule;
import fr.frostbreker.twentysix.network.ModNetwork;
import fr.frostbreker.twentysix.proxy.CommonProxy;
import fr.frostbreker.twentysix.tinytakeover.TinyTakeoverModule;
import fr.frostbreker.twentysix.wildernessbound.WildernessBoundModule;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.event.FMLServerStartingEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(modid = TwentySixMod.MOD_ID, name = "TwentySix Backport", version = "1.3.1-1.12.2", dependencies = "required-after:frostbackport@[1.0.2,)")
public class TwentySixMod {
    public static final String MOD_ID = "twentysix";
    public static final Logger LOGGER = LogManager.getLogger(MOD_ID);

    @Mod.Instance(MOD_ID)
    public static TwentySixMod instance;

    @SidedProxy(clientSide = "fr.frostbreker.twentysix.proxy.ClientProxy", serverSide = "fr.frostbreker.twentysix.proxy.CommonProxy")
    public static CommonProxy proxy;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        TwentySixConfig.SPEC.load(event.getSuggestedConfigurationFile());
        ModNetwork.register();
        fr.frostbreker.twentysix.common.item.TreasureMapFunction.register();
        MinecraftForge.EVENT_BUS.register(VanillaMaps.class);
        MinecraftForge.EVENT_BUS.register(KnownMovement.class);
        MinecraftForge.EVENT_BUS.register(Frost.class);
        DeepFreezeModule.init();
        ChaosCubedModule.init();
        WildernessBoundModule.init();
        TinyTakeoverModule.init();
        proxy.preInit();
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        HarvestTools.apply();
        VanillaMaps.load();
        OreNames.register();
        DeepFreezeModule.setup();
        ChaosCubedModule.setup();
        WildernessBoundModule.setup();
        TinyTakeoverModule.setup();
        ModWorldGen.setup();
        proxy.init();
    }

    @Mod.EventHandler
    public void onServerStarting(FMLServerStartingEvent event) {
        event.registerServerCommand(new CommandTwentySix());
    }

    public static ResourceLocation id(String path) {
        return new ResourceLocation(MOD_ID, path);
    }
}
