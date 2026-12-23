package fr.frostbreker.twentysix.deepfreeze;

import fr.frostbreker.frostbackport.api.BackportCapabilities;
import fr.frostbreker.frostbackport.api.CreativeVisibilityHelper;
import fr.frostbreker.twentysix.common.TwentySixConfig;
import fr.frostbreker.twentysix.deepfreeze.init.ModBlocks;
import fr.frostbreker.twentysix.deepfreeze.init.ModItems;
import fr.frostbreker.twentysix.deepfreeze.init.ModSounds;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import fr.frostbreker.twentysix.deepfreeze.client.DeepFreezeClient;
import fr.frostbreker.twentysix.deepfreeze.effect.FreezingEvents;
import fr.frostbreker.twentysix.deepfreeze.entity.FreezeConversions;
import fr.frostbreker.twentysix.deepfreeze.init.ModEffects;
import fr.frostbreker.twentysix.deepfreeze.init.ModEntities;
import fr.frostbreker.twentysix.deepfreeze.init.ModFeatures;
import fr.frostbreker.twentysix.deepfreeze.init.ModMenus;
import fr.frostbreker.twentysix.deepfreeze.init.ModParticles;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;

import java.util.List;

/**
 * Deep Freeze (Minecraft Java 26.4) module.
 */
public final class DeepFreezeModule {
    /** FrostBackportLib feature gating the recipes and Creative entries of this module. */
    public static final String FEATURE = "twentysix:deep_freeze";

    private DeepFreezeModule() {
    }

    public static void init(IEventBus modEventBus) {
        ModSounds.register(modEventBus);
        ModBlocks.register(modEventBus);
        ModItems.register(modEventBus);
        ModParticles.register(modEventBus);
        ModEffects.register(modEventBus);
        ModEntities.register(modEventBus);
        ModFeatures.register(modEventBus);
        ModMenus.register(modEventBus);
        MinecraftForge.EVENT_BUS.register(FreezingEvents.class);
        MinecraftForge.EVENT_BUS.register(FreezeConversions.class);
        MinecraftForge.EVENT_BUS.register(VanillaChanges.class);
        if (FMLEnvironment.dist == Dist.CLIENT) {
            DeepFreezeClient.init(modEventBus);
        }
        modEventBus.addListener(DeepFreezeModule::onBuildCreativeTabs);
        modEventBus.addListener((FMLCommonSetupEvent event) -> event.enqueueWork(() -> {
            IceChanges.setup();
            fr.frostbreker.twentysix.deepfreeze.effect.FreezingEvents.registerBrewing();
            DispenserBlock.registerBehavior(ModItems.ICE_BALL.get(), new net.minecraft.core.dispenser.AbstractProjectileDispenseBehavior() {
                @Override
                protected net.minecraft.world.entity.projectile.Projectile getProjectile(net.minecraft.world.level.Level level,
                                                                                         net.minecraft.core.Position position,
                                                                                         net.minecraft.world.item.ItemStack stack) {
                    return new fr.frostbreker.twentysix.deepfreeze.entity.IceBall(level, position.x(), position.y(), position.z(), stack);
                }
            });
        }));

        BackportCapabilities.registerFeature(FEATURE, () -> TwentySixConfig.get(TwentySixConfig.DF_ENABLE_RECIPES, true));
        // Biome modifiers (data/twentysix/neoforge/biome_modifier) are gated by these features.
        BackportCapabilities.registerFeature("twentysix:frostbite_spawns", () -> TwentySixConfig.get(TwentySixConfig.DF_ENABLE_FROSTBITE, true));
        BackportCapabilities.registerFeature("twentysix:stray_extra_biomes", () -> TwentySixConfig.get(TwentySixConfig.DF_ENABLE_STRAY_EXTRA_BIOMES, true));
    }

    private static boolean showChiseledSoulshale() {
        return TwentySixConfig.get(TwentySixConfig.DF_SHOW_CHISELED_SOULSHALE_IN_CREATIVE, false);
    }

    /** Entries of the TwentySix tab, in module order. */
    public static void fillCreativeTab(CreativeModeTab.Output output) {
        for (var item : ModItems.BLOCK_ITEMS.values()) {
            if (item.get() == ModBlocks.CHISELED_SOULSHALE.asItem() && !showChiseledSoulshale()) {
                continue;
            }
            CreativeVisibilityHelper.acceptIfFeatureEnabled(output, item.get(), FEATURE);
        }
        output.accept(ModItems.ICE_BALL.get());
        output.accept(ModItems.FROSTBITE_SPAWN_EGG.get());
        output.accept(ModItems.MUSIC_DISC_FLURRY.get());
    }

    /** Vanilla tabs: after the vanilla blocks they extend (26.4 order). */
    private static void onBuildCreativeTabs(BuildCreativeModeTabContentsEvent event) {
        if (!CreativeVisibilityHelper.shouldHideUnavailable() || BackportCapabilities.isFeatureEnabled(FEATURE)) {
            if (event.getTabKey() == CreativeModeTabs.BUILDING_BLOCKS) {
                insertAfter(event, Items.CALCITE, List.of(ModBlocks.CALCITE_STAIRS, ModBlocks.CALCITE_SLAB, ModBlocks.CALCITE_WALL,
                        ModBlocks.CALCITE_PILLAR, ModBlocks.POLISHED_CALCITE, ModBlocks.POLISHED_CALCITE_STAIRS,
                        ModBlocks.POLISHED_CALCITE_SLAB, ModBlocks.POLISHED_CALCITE_WALL, ModBlocks.POLISHED_CALCITE_BRICKS,
                        ModBlocks.POLISHED_CALCITE_BRICK_STAIRS, ModBlocks.POLISHED_CALCITE_BRICK_SLAB, ModBlocks.POLISHED_CALCITE_BRICK_WALL));
                insertAfter(event, Items.PACKED_ICE, List.of(ModBlocks.PACKED_ICE_BRICKS, ModBlocks.PACKED_ICE_BRICK_STAIRS,
                        ModBlocks.PACKED_ICE_BRICK_SLAB, ModBlocks.PACKED_ICE_BRICK_WALL, ModBlocks.CHISELED_PACKED_ICE,
                        ModBlocks.SNOW_BRICKS, ModBlocks.SNOW_BRICK_STAIRS, ModBlocks.SNOW_BRICK_SLAB, ModBlocks.SNOW_BRICK_WALL));
            }
            if (event.getTabKey() == CreativeModeTabs.NATURAL_BLOCKS) {
                insertAfter(event, Items.BLUE_ICE, List.of(ModBlocks.BRITTLE_ICE));
                insertAfter(event, Items.POINTED_DRIPSTONE, List.of(ModBlocks.ICE_CRYSTAL, ModBlocks.ICICLE));
            }
        }
        if (event.getTabKey() == CreativeModeTabs.COMBAT) {
            insertAfter(event, Items.SNOWBALL, List.of(ModItems.ICE_BALL));
        }
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            insertAfter(event, Items.MUSIC_DISC_PIGSTEP, List.of(ModItems.MUSIC_DISC_FLURRY));
        }
        if (event.getTabKey() == CreativeModeTabs.SPAWN_EGGS) {
            insertAfter(event, Items.FROG_SPAWN_EGG, List.of(ModItems.FROSTBITE_SPAWN_EGG));
        }
    }

    static void insertAfter(BuildCreativeModeTabContentsEvent event, ItemLike anchor, List<? extends ItemLike> items) {
        fr.frostbreker.twentysix.common.CreativeTabs.insertAfter(event, anchor, items);
    }
}
