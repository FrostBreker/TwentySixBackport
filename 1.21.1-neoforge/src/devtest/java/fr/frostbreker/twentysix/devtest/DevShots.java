package fr.frostbreker.twentysix.devtest;

import com.mojang.logging.LogUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.slf4j.Logger;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Random;

/**
 * Dev-only showcase screenshot generator (source set devtest, never shipped in jar).
 * Run with: ./gradlew runClient -Pdevshots
 */
@EventBusSubscriber(modid = "twentysix", value = Dist.CLIENT)
public final class DevShots {
    private static final Logger LOG = LogUtils.getLogger();
    private static final Deque<Runnable> STEPS = new ArrayDeque<>();
    private static boolean started;
    private static boolean queued;
    private static int wait;

    private DevShots() {
    }

    @SubscribeEvent
    public static void onScreen(ScreenEvent.Init.Post event) {
        if (started || !(event.getScreen() instanceof TitleScreen) || !Boolean.getBoolean("twentysix.devtest.devshots")) {
            return;
        }
        started = true;
        Minecraft mc = Minecraft.getInstance();
        mc.options.pauseOnLostFocus = false;
        mc.options.fov().set(70);
        mc.options.renderDistance().set(12);
        String name = "devshots-" + System.currentTimeMillis();
        GameRules rules = new GameRules();
        rules.getRule(GameRules.RULE_DAYLIGHT).set(false, null);
        rules.getRule(GameRules.RULE_WEATHER_CYCLE).set(false, null);
        rules.getRule(GameRules.RULE_DOMOBSPAWNING).set(false, null);
        LevelSettings settings = new LevelSettings(name, GameType.CREATIVE, false, Difficulty.NORMAL, true, rules,
                WorldDataConfiguration.DEFAULT);
        LOG.info("DEVSHOTS creating fresh showcase world {}", name);
        mc.createWorldOpenFlows().createFreshLevel(name, settings, WorldOptions.defaultWithRandomSeed(),
                reg -> reg.registryOrThrow(net.minecraft.core.registries.Registries.WORLD_PRESET)
                        .getHolderOrThrow(WorldPresets.FLAT).value().createWorldDimensions(),
                new TitleScreen());
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        if (!Boolean.getBoolean("twentysix.devtest.devshots")) return;
        ServerLevel level = event.getServer().overworld();
        if (level.players().isEmpty()) return;
        ServerPlayer player = level.players().get(0);

        if (!queued) {
            queued = true;
            wait = 80;
            queueAllScenes(level, player);
        }
        if (wait > 0) {
            wait--;
            return;
        }
        Runnable next = STEPS.pollFirst();
        if (next != null) {
            try {
                next.run();
            } catch (Exception e) {
                LOG.error("DEVSHOTS step error", e);
            }
        }
    }

    private static void queueAllScenes(ServerLevel level, ServerPlayer player) {
        // Scene 3: Dappled Forest + Abandoned Camp (Wilderness Bound) on flat sunlit world
        STEPS.add(() -> {
            level.setDayTime(12300);
            level.setWeatherParameters(60000, 0, false, false);
            BlockPos campBase = new BlockPos(0, -60, 0);
            buildDappledForestCampScene(level, campBase);
            tpCamera(player, campBase.getX() + 7.5, campBase.getY() + 3.6, campBase.getZ() + 8.5, 138.0F, 16.0F);
            hideGui(true);
            wait = 80;
        });
        STEPS.add(() -> grab("twentysix-dappled_forest.png"));

        // Scene 4: Tiny Takeover (Babies + Golden Dandelion + Trumpet Note Block)
        STEPS.add(() -> {
            level.setDayTime(1500);
            BlockPos base = new BlockPos(200, -60, 0);
            buildTinyTakeoverScene(level, base);
            tpCamera(player, base.getX() + 0.5, base.getY() + 2.3, base.getZ() + 6.4, 180.0F, 14.0F);
            hideGui(true);
            wait = 80;
        });
        STEPS.add(() -> grab("twentysix-tiny_takeover.png"));

        // Scene 5: Building Blocks & Jukebox Showcase
        STEPS.add(() -> {
            level.setDayTime(2200);
            BlockPos base = new BlockPos(400, -60, 0);
            buildShowcasePavilion(level, base);
            tpCamera(player, base.getX() + 0.5, base.getY() + 4.2, base.getZ() + 10.8, 180.0F, 15.0F);
            hideGui(true);
            wait = 80;
        });
        STEPS.add(() -> grab("twentysix-building_blocks.png"));

        // Exit cleanly
        STEPS.add(() -> {
            LOG.info("DEVSHOTS all surface scenes captured, shutting down client.");
            Minecraft.getInstance().execute(() -> Minecraft.getInstance().stop());
        });
    }

    private static Block block(String path) {
        return BuiltInRegistries.BLOCK.get(ResourceLocation.fromNamespaceAndPath("twentysix", path));
    }

    private static BlockState state(String path) {
        return block(path).defaultBlockState();
    }

    private static void tpCamera(ServerPlayer player, double x, double y, double z, float yaw, float pitch) {
        player.setGameMode(GameType.SPECTATOR);
        player.teleportTo(player.serverLevel(), x, y, z, yaw, pitch);
        player.setYHeadRot(yaw);
        player.setYBodyRot(yaw);
    }

    private static void hideGui(boolean hidden) {
        Minecraft.getInstance().execute(() -> Minecraft.getInstance().options.hideGui = hidden);
    }

    private static void grab(String filename) {
        Minecraft mc = Minecraft.getInstance();
        mc.execute(() -> {
            mc.options.hideGui = true;
            mc.execute(() -> Screenshot.grab(mc.gameDirectory, filename, mc.getMainRenderTarget(),
                    msg -> LOG.info("DEVSHOTS saved {}: {}", filename, msg.getString())));
        });
        wait = 30;
    }

    private static void buildIceCaveScene(ServerLevel level, BlockPos o) {
        Random r = new Random(264L);
        BlockState packedIce = Blocks.PACKED_ICE.defaultBlockState();
        BlockState blueIce = Blocks.BLUE_ICE.defaultBlockState();
        BlockState snow = Blocks.SNOW_BLOCK.defaultBlockState();
        BlockState iceBricks = state("packed_ice_bricks");
        BlockState chiseledIce = state("chiseled_packed_ice");
        BlockState brittleIce = state("brittle_ice");
        BlockState icicle = state("icicle");
        BlockState iceCrystal = state("ice_crystal");
        BlockState light11 = Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL, 11);

        // Carve natural arched cavern shell
        for (int x = -11; x <= 11; x++) {
            for (int z = -11; z <= 13; z++) {
                for (int y = -2; y <= 11; y++) {
                    BlockPos p = o.offset(x, y, z);
                    double dist = (x * x) / 100.0 + (z * z) / 130.0 + ((y - 3.5) * (y - 3.5)) / 36.0;
                    if (y == -2) {
                        level.setBlock(p, blueIce, 2);
                    } else if (y == -1) {
                        if (Math.abs(x) <= 3 && z >= -5 && z <= 5) {
                            level.setBlock(p, brittleIce, 2);
                        } else if (r.nextFloat() < 0.35F) {
                            level.setBlock(p, snow, 2);
                        } else {
                            level.setBlock(p, r.nextFloat() < 0.6F ? packedIce : blueIce, 2);
                        }
                    } else if (dist > 0.95) {
                        BlockState wall = r.nextFloat() < 0.55F ? packedIce : (r.nextFloat() < 0.5F ? blueIce : Blocks.DEEPSLATE.defaultBlockState());
                        level.setBlock(p, wall, 2);
                    } else {
                        level.setBlock(p, Blocks.CAVE_AIR.defaultBlockState(), 2);
                    }
                }
            }
        }

        // Ruined ice brick pillars & arch in background
        for (int side : new int[]{-5, 5}) {
            for (int y = 0; y <= 6; y++) {
                level.setBlock(o.offset(side, y, -4), y == 3 ? chiseledIce : iceBricks, 2);
                level.setBlock(o.offset(side, y, 2), y == 3 ? chiseledIce : iceBricks, 2);
            }
        }
        for (int x = -5; x <= 5; x++) {
            level.setBlock(o.offset(x, 6, -4), iceBricks, 2);
        }

        // Hanging icicles on ceiling & glowing ice crystals on floor/ledges
        for (int x = -8; x <= 8; x += 2) {
            for (int z = -7; z <= 7; z += 2) {
                if (r.nextFloat() < 0.55F) {
                    for (int y = 9; y >= 5; y--) {
                        if (!level.getBlockState(o.offset(x, y, z)).isAir() && level.getBlockState(o.offset(x, y - 1, z)).isAir()) {
                            level.setBlock(o.offset(x, y - 1, z), icicle, 2);
                            if (r.nextFloat() < 0.6F && level.getBlockState(o.offset(x, y - 2, z)).isAir()) {
                                level.setBlock(o.offset(x, y - 2, z), icicle, 2);
                            }
                            break;
                        }
                    }
                }
            }
        }

        int[][] crystals = {{-4, 0, 1}, {4, 0, 0}, {-2, 0, -5}, {2, 0, -5}, {-6, 1, -2}, {6, 1, -1}, {0, 0, -7}, {-3, 0, 4}, {3, 0, 4}};
        for (int[] c : crystals) {
            BlockPos cp = o.offset(c[0], c[1], c[2]);
            level.setBlock(cp.below(), blueIce, 2);
            level.setBlock(cp, iceCrystal, 2);
        }

        // Subtle atmospheric cave lighting
        level.setBlock(o.offset(0, 4, 2), light11, 2);
        level.setBlock(o.offset(-4, 3, -2), light11, 2);
        level.setBlock(o.offset(4, 3, -2), light11, 2);
        level.setBlock(o.offset(0, 3, 7), light11, 2);

        // Two Frostbites posed facing camera
        spawnPosed(level, ResourceLocation.fromNamespaceAndPath("twentysix", "frostbite"), o.getX() - 1.8, o.getY(), o.getZ() + 0.5, -15.0F);
        spawnPosed(level, ResourceLocation.fromNamespaceAndPath("twentysix", "frostbite"), o.getX() + 2.2, o.getY(), o.getZ() - 1.5, 18.0F);
    }

    private static void buildSulfurCaveScene(ServerLevel level, BlockPos o) {
        Random r = new Random(262L);
        BlockState sulfur = state("sulfur");
        BlockState cinnabar = state("cinnabar");
        BlockState sulfurBricks = state("sulfur_bricks");
        BlockState cinnabarBricks = state("cinnabar_bricks");
        BlockState chiseledSulfur = state("chiseled_sulfur");
        BlockState sulfurSpike = state("sulfur_spike");
        BlockState potentSulfur = state("potent_sulfur");
        BlockState light12 = Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL, 12);

        for (int x = -11; x <= 11; x++) {
            for (int z = -11; z <= 13; z++) {
                for (int y = -2; y <= 11; y++) {
                    BlockPos p = o.offset(x, y, z);
                    double dist = (x * x) / 100.0 + (z * z) / 130.0 + ((y - 3.5) * (y - 3.5)) / 36.0;
                    if (y == -2) {
                        level.setBlock(p, Blocks.MAGMA_BLOCK.defaultBlockState(), 2);
                    } else if (y == -1) {
                        float f = r.nextFloat();
                        if (f < 0.45F) level.setBlock(p, sulfur, 2);
                        else if (f < 0.72F) level.setBlock(p, cinnabar, 2);
                        else level.setBlock(p, Blocks.TUFF.defaultBlockState(), 2);
                    } else if (dist > 0.95) {
                        float f = r.nextFloat();
                        if (f < 0.35F) level.setBlock(p, sulfur, 2);
                        else if (f < 0.58F) level.setBlock(p, cinnabar, 2);
                        else level.setBlock(p, Blocks.DEEPSLATE.defaultBlockState(), 2);
                    } else {
                        level.setBlock(p, Blocks.CAVE_AIR.defaultBlockState(), 2);
                    }
                }
            }
        }

        // Potent sulfur geysers over magma
        int[][] geysers = {{-3, -1, -2}, {3, -1, 1}, {0, -1, -5}};
        for (int[] g : geysers) {
            level.setBlock(o.offset(g[0], g[1] - 1, g[2]), Blocks.LAVA.defaultBlockState(), 2);
            level.setBlock(o.offset(g[0], g[1], g[2]), potentSulfur, 2);
        }

        // Carved sulfur/cinnabar pillars
        for (int y = 0; y <= 5; y++) {
            level.setBlock(o.offset(-5, y, -3), y == 2 ? chiseledSulfur : sulfurBricks, 2);
            level.setBlock(o.offset(5, y, -3), y == 2 ? chiseledSulfur : cinnabarBricks, 2);
        }

        // Sulfur spikes on floor & ceiling
        int[][] spikes = {{-4, 0, 2}, {4, 0, 3}, {-6, 0, -1}, {6, 0, 0}, {-2, 0, -6}, {2, 0, -6}, {5, 0, -5}};
        for (int[] s : spikes) {
            BlockPos sp = o.offset(s[0], s[1], s[2]);
            level.setBlock(sp.below(), sulfur, 2);
            level.setBlock(sp, sulfurSpike, 2);
        }

        level.setBlock(o.offset(0, 4, 2), light12, 2);
        level.setBlock(o.offset(-4, 3, -2), light12, 2);
        level.setBlock(o.offset(4, 3, -2), light12, 2);
        level.setBlock(o.offset(0, 3, 7), light12, 2);

        // Sulfur Cubes posed
        spawnPosed(level, ResourceLocation.fromNamespaceAndPath("twentysix", "sulfur_cube"), o.getX() - 1.5, o.getY(), o.getZ() + 1.5, -20.0F);
        spawnPosed(level, ResourceLocation.fromNamespaceAndPath("twentysix", "sulfur_cube"), o.getX() + 2.0, o.getY(), o.getZ() - 1.0, 25.0F);
        spawnPosed(level, ResourceLocation.fromNamespaceAndPath("twentysix", "sulfur_cube"), o.getX() + 0.2, o.getY(), o.getZ() - 3.5, 5.0F);
    }

    private static void buildDappledForestCampScene(ServerLevel level, BlockPos o) {
        BlockState grass = Blocks.GRASS_BLOCK.defaultBlockState();
        BlockState coarse = Blocks.COARSE_DIRT.defaultBlockState();
        BlockState poplarLog = state("poplar_log");
        BlockState poplarPlanks = state("poplar_planks");
        BlockState poplarSlab = state("poplar_slab");
        BlockState poplarFence = state("poplar_fence");
        BlockState redLeaves = state("red_poplar_leaves");
        BlockState orangeLeaves = state("orange_poplar_leaves");
        BlockState yellowLeaves = state("yellow_poplar_leaves");
        BlockState redShrub = state("red_shrub");
        BlockState strawBed = state("straw_bed");

        // Flat cozy clearing surrounded by autumn poplar trees
        for (int x = -12; x <= 12; x++) {
            for (int z = -12; z <= 12; z++) {
                boolean inner = x * x + z * z <= 64;
                if (inner) {
                    level.setBlock(o.offset(x, -1, z), (x * x + z * z <= 18) ? coarse : grass, 2);
                    for (int y = 0; y <= 10; y++) {
                        level.setBlock(o.offset(x, y, z), Blocks.AIR.defaultBlockState(), 2);
                    }
                }
            }
        }

        // Build 12 vibrant autumn Poplar trees creating a lush Dappled Forest backdrop
        placePoplarTree(level, o.offset(-6, 0, -5), poplarLog, redLeaves, 6);
        placePoplarTree(level, o.offset(1, 0, -7), poplarLog, orangeLeaves, 7);
        placePoplarTree(level, o.offset(7, 0, -4), poplarLog, yellowLeaves, 6);
        placePoplarTree(level, o.offset(-7, 0, 3), poplarLog, orangeLeaves, 6);
        placePoplarTree(level, o.offset(-10, 0, -2), poplarLog, yellowLeaves, 7);
        placePoplarTree(level, o.offset(-11, 0, -9), poplarLog, redLeaves, 8);
        placePoplarTree(level, o.offset(-4, 0, -11), poplarLog, orangeLeaves, 7);
        placePoplarTree(level, o.offset(4, 0, -11), poplarLog, redLeaves, 8);
        placePoplarTree(level, o.offset(11, 0, -8), poplarLog, orangeLeaves, 7);
        placePoplarTree(level, o.offset(-3, 0, -8), poplarLog, yellowLeaves, 7);

        // Campfire in center + poplar log benches
        level.setBlock(o.offset(0, 0, 0), Blocks.CAMPFIRE.defaultBlockState(), 2);
        level.setBlock(o.offset(-2, 0, 1), poplarLog.setValue(BlockStateProperties.AXIS, Direction.Axis.Z), 2);
        level.setBlock(o.offset(-2, 0, 2), poplarLog.setValue(BlockStateProperties.AXIS, Direction.Axis.Z), 2);

        // Straw Bed (proper HEAD + FOOT pair)
        if (strawBed.hasProperty(BlockStateProperties.HORIZONTAL_FACING) && strawBed.hasProperty(BlockStateProperties.BED_PART)) {
            level.setBlock(o.offset(2, 0, -1), strawBed
                    .setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.NORTH)
                    .setValue(BlockStateProperties.BED_PART, BedPart.FOOT), 2);
            level.setBlock(o.offset(2, 0, -2), strawBed
                    .setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.NORTH)
                    .setValue(BlockStateProperties.BED_PART, BedPart.HEAD), 2);
        }

        // Small tent shelter over the straw bed
        for (int z = -3; z <= 0; z++) {
            level.setBlock(o.offset(1, 2, z), poplarSlab, 2);
            level.setBlock(o.offset(2, 3, z), poplarPlanks, 2);
            level.setBlock(o.offset(3, 2, z), poplarSlab, 2);
        }
        level.setBlock(o.offset(1, 0, 0), poplarFence, 2);
        level.setBlock(o.offset(1, 1, 0), poplarFence, 2);
        level.setBlock(o.offset(3, 0, 0), poplarFence, 2);
        level.setBlock(o.offset(3, 1, 0), poplarFence, 2);
        level.setBlock(o.offset(1, 0, -3), poplarFence, 2);
        level.setBlock(o.offset(1, 1, -3), poplarFence, 2);
        level.setBlock(o.offset(3, 0, -3), poplarFence, 2);
        level.setBlock(o.offset(3, 1, -3), poplarFence, 2);

        // Chest, lantern, red shrubs & golden dandelions
        level.setBlock(o.offset(-1, 0, -2), Blocks.CHEST.defaultBlockState(), 2);
        level.setBlock(o.offset(0, 0, -2), Blocks.LANTERN.defaultBlockState(), 2);
        for (int[] s : new int[][]{{-4, 0, -2}, {4, 0, 2}, {-3, 0, 4}, {5, 0, -2}, {-5, 0, 1}}) {
            level.setBlock(o.offset(s[0], s[1], s[2]), redShrub, 2);
        }
    }

    private static void placePoplarTree(ServerLevel level, BlockPos base, BlockState log, BlockState leaves, int height) {
        for (int y = 0; y < height; y++) {
            level.setBlock(base.above(y), log, 2);
        }
        for (int dy = height - 3; dy <= height; dy++) {
            int rad = (dy == height) ? 1 : 2;
            for (int dx = -rad; dx <= rad; dx++) {
                for (int dz = -rad; dz <= rad; dz++) {
                    if (Math.abs(dx) == rad && Math.abs(dz) == rad && dy >= height - 1) continue;
                    BlockPos lp = base.offset(dx, dy, dz);
                    if (level.getBlockState(lp).isAir()) {
                        level.setBlock(lp, leaves, 2);
                    }
                }
            }
        }
    }

    private static void buildTinyTakeoverScene(ServerLevel level, BlockPos o) {
        BlockState grass = Blocks.GRASS_BLOCK.defaultBlockState();
        BlockState dandelion = state("golden_dandelion");
        BlockState potted = state("potted_golden_dandelion");
        BlockState poplarFence = state("poplar_fence");
        BlockState poplarLog = state("poplar_log");
        BlockState yellowLeaves = state("yellow_poplar_leaves");

        for (int x = -9; x <= 9; x++) {
            for (int z = -9; z <= 9; z++) {
                level.setBlock(o.offset(x, -1, z), grass, 2);
                for (int y = 0; y <= 8; y++) {
                    level.setBlock(o.offset(x, y, z), Blocks.AIR.defaultBlockState(), 2);
                }
            }
        }

        // Background trees & flower fence
        placePoplarTree(level, o.offset(-6, 0, -6), poplarLog, yellowLeaves, 6);
        placePoplarTree(level, o.offset(6, 0, -6), poplarLog, yellowLeaves, 6);
        for (int x = -4; x <= 4; x++) {
            level.setBlock(o.offset(x, 0, -4), poplarFence, 2);
        }
        level.setBlock(o.offset(-4, 1, -4), potted, 2);
        level.setBlock(o.offset(0, 1, -4), potted, 2);
        level.setBlock(o.offset(4, 1, -4), potted, 2);

        // Golden dandelions around the clearing
        int[][] flowers = {{-3, 2}, {-1, 3}, {2, 3}, {3, 1}, {-4, -1}, {4, -1}, {0, -2}, {-2, -2}, {2, -2}};
        for (int[] f : flowers) {
            level.setBlock(o.offset(f[0], 0, f[1]), dandelion, 2);
        }

        // Trumpet Note Block on copper block
        level.setBlock(o.offset(4, -1, 1), Blocks.COPPER_BLOCK.defaultBlockState(), 2);
        level.setBlock(o.offset(4, 0, 1), Blocks.NOTE_BLOCK.defaultBlockState(), 2);

        // 6 cute baby mobs showcasing new 26.1 baby models
        spawnBaby(level, EntityType.WOLF, o.getX() - 2.2, o.getY(), o.getZ() + 0.5, -18.0F);
        spawnBaby(level, EntityType.FOX, o.getX() - 0.8, o.getY(), o.getZ() + 1.2, -5.0F);
        spawnBaby(level, EntityType.POLAR_BEAR, o.getX() + 0.8, o.getY(), o.getZ() + 0.4, 8.0F);
        spawnBaby(level, EntityType.PIG, o.getX() + 2.3, o.getY(), o.getZ() + 1.0, 20.0F);
        spawnBaby(level, EntityType.COW, o.getX() - 1.6, o.getY(), o.getZ() - 1.5, -10.0F);
        spawnBaby(level, EntityType.SHEEP, o.getX() + 1.8, o.getY(), o.getZ() - 1.5, 12.0F);
    }

    private static void buildShowcasePavilion(ServerLevel level, BlockPos o) {
        BlockState grass = Blocks.GRASS_BLOCK.defaultBlockState();
        BlockState polishedCalcite = state("polished_calcite");
        BlockState calciteBricks = state("polished_calcite_bricks");
        BlockState calcitePillar = state("calcite_pillar");
        BlockState packedIceBricks = state("packed_ice_bricks");
        BlockState chiseledIce = state("chiseled_packed_ice");
        BlockState chiseledSoulshale = state("chiseled_soulshale");
        BlockState sulfurBricks = state("sulfur_bricks");
        BlockState cinnabarBricks = state("cinnabar_bricks");
        BlockState poplarPlanks = state("poplar_planks");
        BlockState poplarLog = state("poplar_log");
        BlockState poplarDoor = state("poplar_door");

        for (int x = -12; x <= 12; x++) {
            for (int z = -10; z <= 14; z++) {
                level.setBlock(o.offset(x, -1, z), (Math.abs(x) <= 9 && z >= -6 && z <= 6) ? polishedCalcite : grass, 2);
                for (int y = 0; y <= 10; y++) {
                    level.setBlock(o.offset(x, y, z), Blocks.AIR.defaultBlockState(), 2);
                }
            }
        }

        // Center arch: Calcite & Ice Bricks + Jukebox pedestal
        for (int y = 0; y <= 5; y++) {
            level.setBlock(o.offset(-3, y, -4), calcitePillar, 2);
            level.setBlock(o.offset(3, y, -4), calcitePillar, 2);
        }
        for (int x = -3; x <= 3; x++) {
            level.setBlock(o.offset(x, 5, -4), calciteBricks, 2);
            level.setBlock(o.offset(x, 0, -4), x % 2 == 0 ? chiseledIce : packedIceBricks, 2);
        }
        level.setBlock(o.offset(0, 0, 0), chiseledSoulshale, 2);
        level.setBlock(o.offset(0, 1, 0), Blocks.JUKEBOX.defaultBlockState(), 2);

        // Left wing: Poplar wood showcase
        for (int x = -8; x <= -4; x++) {
            for (int y = 0; y <= 3; y++) {
                level.setBlock(o.offset(x, y, -2), (x == -8 || x == -4) ? poplarLog : poplarPlanks, 2);
            }
        }
        level.setBlock(o.offset(-6, 0, -2), Blocks.AIR.defaultBlockState(), 2);
        level.setBlock(o.offset(-6, 1, -2), Blocks.AIR.defaultBlockState(), 2);
        if (poplarDoor.hasProperty(BlockStateProperties.HORIZONTAL_FACING) && poplarDoor.hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF)) {
            level.setBlock(o.offset(-6, 0, -2), poplarDoor
                    .setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH)
                    .setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, net.minecraft.world.level.block.state.properties.DoubleBlockHalf.LOWER), 2);
            level.setBlock(o.offset(-6, 1, -2), poplarDoor
                    .setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH)
                    .setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, net.minecraft.world.level.block.state.properties.DoubleBlockHalf.UPPER), 2);
        }
        level.setBlock(o.offset(-7, 0, 1), state("poplar_stairs").setValue(StairBlock.FACING, Direction.NORTH), 2);
        level.setBlock(o.offset(-6, 0, 1), state("poplar_slab"), 2);
        level.setBlock(o.offset(-5, 0, 1), state("poplar_fence"), 2);

        // Right wing: Sulfur & Cinnabar pillars + Colorful Wool & Concrete stairs cascade
        for (int y = 0; y <= 4; y++) {
            level.setBlock(o.offset(5, y, -4), sulfurBricks, 2);
            level.setBlock(o.offset(7, y, -4), cinnabarBricks, 2);
        }
        level.setBlock(o.offset(6, 4, -4), state("chiseled_sulfur"), 2);
        placePoplarTree(level, o.offset(-10, 0, -7), poplarLog, state("red_poplar_leaves"), 6);
        placePoplarTree(level, o.offset(10, 0, -7), poplarLog, state("orange_poplar_leaves"), 6);
        String[] colors = {"red", "orange", "yellow", "lime", "cyan", "blue", "purple", "magenta"};
        for (int i = 0; i < colors.length; i++) {
            int cx = 4 + (i % 4);
            int cz = 0 + (i / 4) * 2;
            BlockState stair = state(colors[i] + "_wool_stairs");
            if (stair.hasProperty(StairBlock.FACING)) {
                stair = stair.setValue(StairBlock.FACING, Direction.NORTH).setValue(StairBlock.HALF, Half.BOTTOM);
            }
            level.setBlock(o.offset(cx, 0, cz), stair, 2);
            level.setBlock(o.offset(cx, 0, cz + 1), state(colors[i] + "_concrete_slab"), 2);
        }
    }

    private static void spawnPosed(ServerLevel level, ResourceLocation entityId, double x, double y, double z, float yaw) {
        EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.get(entityId);
        Entity e = type.create(level);
        if (e != null) {
            e.moveTo(x, y, z, yaw, 0.0F);
            e.setYHeadRot(yaw);
            if (e instanceof Mob mob) {
                mob.setNoAi(true);
                mob.setSilent(true);
                mob.yBodyRot = yaw;
                mob.yHeadRot = yaw;
            }
            level.addFreshEntity(e);
        }
    }

    private static void spawnBaby(ServerLevel level, EntityType<?> type, double x, double y, double z, float yaw) {
        Entity e = type.create(level);
        if (e != null) {
            if (e instanceof AgeableMob ageable) {
                ageable.setAge(-24000);
            }
            e.moveTo(x, y, z, yaw, 0.0F);
            e.setYHeadRot(yaw);
            if (e instanceof Mob mob) {
                mob.setBaby(true);
                mob.setNoAi(true);
                mob.setSilent(true);
                mob.yBodyRot = yaw;
                mob.yHeadRot = yaw;
            }
            level.addFreshEntity(e);
        }
    }
}
