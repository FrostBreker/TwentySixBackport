package fr.frostbreker.twentysix.deepfreeze;

import fr.frostbreker.frostbackport.api.BackportCapabilities;
import fr.frostbreker.twentysix.common.TwentySixConfig;
import fr.frostbreker.twentysix.common.compat.TabOutput;
import fr.frostbreker.twentysix.deepfreeze.effect.FreezingEvents;
import fr.frostbreker.twentysix.deepfreeze.entity.FreezeConversions;
import fr.frostbreker.twentysix.deepfreeze.entity.IceBall;
import fr.frostbreker.twentysix.deepfreeze.init.ModBlocks;
import fr.frostbreker.twentysix.deepfreeze.init.ModEffects;
import fr.frostbreker.twentysix.deepfreeze.init.ModEntities;
import fr.frostbreker.twentysix.deepfreeze.init.ModItems;
import fr.frostbreker.twentysix.deepfreeze.init.ModParticles;
import fr.frostbreker.twentysix.deepfreeze.init.ModSounds;
import fr.frostbreker.twentysix.deepfreeze.jukebox.JukeboxPlaylist;
import net.minecraft.block.BlockDispenser;
import net.minecraft.dispenser.BehaviorProjectileDispense;
import net.minecraft.dispenser.IPosition;
import net.minecraft.entity.IProjectile;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;

/**
 * Deep Freeze (Minecraft Java 26.4) module.
 */
public final class DeepFreezeModule {
    /** FrostBackportLib feature gating the recipes and Creative entries of this module. */
    public static final String FEATURE = "twentysix:deep_freeze";

    private DeepFreezeModule() {
    }

    public static void init() {
        ModSounds.register();
        ModBlocks.register();
        ModItems.register();
        ModParticles.register();
        ModEffects.register();
        ModEntities.register();
        MinecraftForge.EVENT_BUS.register(FreezingEvents.class);
        MinecraftForge.EVENT_BUS.register(FreezeConversions.class);
        MinecraftForge.EVENT_BUS.register(VanillaChanges.class);
        MinecraftForge.EVENT_BUS.register(JukeboxPlaylist.class);

        BackportCapabilities.registerFeature(FEATURE, () -> TwentySixConfig.get(TwentySixConfig.DF_ENABLE_RECIPES, true));
        BackportCapabilities.registerFeature("twentysix:frostbite_spawns", () -> TwentySixConfig.get(TwentySixConfig.DF_ENABLE_FROSTBITE, true));
        BackportCapabilities.registerFeature("twentysix:stray_extra_biomes", () -> TwentySixConfig.get(TwentySixConfig.DF_ENABLE_STRAY_EXTRA_BIOMES, true));
    }

    public static void setup() {
        IceChanges.setup();
        FreezingEvents.registerBrewing();
        BlockDispenser.DISPENSE_BEHAVIOR_REGISTRY.putObject(ModItems.ICE_BALL.get(), new BehaviorProjectileDispense() {
            @Override
            protected IProjectile getProjectileEntity(World level, IPosition position, ItemStack stack) {
                return new IceBall(level, position.getX(), position.getY(), position.getZ());
            }
        });
    }

    private static boolean showChiseledSoulshale() {
        return TwentySixConfig.get(TwentySixConfig.DF_SHOW_CHISELED_SOULSHALE_IN_CREATIVE, false);
    }

    /** Entries of the TwentySix tab, in module order. */
    public static void fillCreativeTab(TabOutput output) {
        for (var item : ModItems.BLOCK_ITEMS.values()) {
            if (item.get() == ModItems.BLOCK_ITEMS.get(ModBlocks.CHISELED_SOULSHALE).get() && !showChiseledSoulshale()) {
                continue;
            }
            TabOutput.acceptIfFeatureEnabled(output, item.get(), FEATURE);
        }
        output.accept(ModItems.ICE_BALL.get());
        output.accept(ModItems.FROSTBITE_SPAWN_EGG.get());
        output.accept(ModItems.MUSIC_DISC_FLURRY.get());
    }
}
