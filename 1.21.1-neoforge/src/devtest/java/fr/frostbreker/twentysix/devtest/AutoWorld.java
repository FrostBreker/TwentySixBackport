package fr.frostbreker.twentysix.devtest;

import com.mojang.datafixers.util.Pair;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.slf4j.Logger;
import com.mojang.logging.LogUtils;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Dev-only smoke test (source set devtest, run with -Pautoworld): creates a new world, finds the mod biomes, teleports
 * there, places the mod features and runs a few commands. Results go to the log with the prefix "DEVTEST".
 */
@EventBusSubscriber(modid = "twentysix", value = Dist.CLIENT)
public final class AutoWorld {
    private static final Logger LOG = LogUtils.getLogger();
    private static boolean started;
    private static int ticks;
    private static final Deque<Runnable> STEPS = new ArrayDeque<>();
    private static int wait;

    private AutoWorld() {
    }

    @SubscribeEvent
    public static void onScreen(ScreenEvent.Init.Post event) {
        if (started || !(event.getScreen() instanceof TitleScreen) || !Boolean.getBoolean("twentysix.devtest.autoworld")) {
            return;
        }
        started = true;
        Minecraft mc = Minecraft.getInstance();
        String name = "devtest-" + System.currentTimeMillis();
        LevelSettings settings = new LevelSettings(name, GameType.CREATIVE, false, Difficulty.NORMAL, true, new GameRules(),
                WorldDataConfiguration.DEFAULT);
        LOG.info("DEVTEST creating world {}", name);
        mc.createWorldOpenFlows().createFreshLevel(name, settings, WorldOptions.defaultWithRandomSeed(),
                WorldPresets::createNormalWorldDimensions, new TitleScreen());
    }

    private static net.minecraft.world.entity.animal.Wolf babyWolf(ServerLevel level) {
        var wolf = net.minecraft.world.entity.EntityType.WOLF.create(level);
        wolf.setAge(-24000);
        return wolf;
    }

    private static net.minecraft.world.entity.Mob baby(ServerLevel level, net.minecraft.world.entity.EntityType<?> type) {
        var mob = (net.minecraft.world.entity.Mob) type.create(level);
        mob.setBaby(true);
        if (mob instanceof net.minecraft.world.entity.AgeableMob ageable) {
            ageable.setAge(-24000);
        }
        return mob;
    }

    private static void check(String name, boolean ok) {
        LOG.info("DEVTEST check {} {}", ok ? "PASS" : "FAIL", name);
    }

    /** The key on: the feature works; off: it stops; then back on. */
    private static void toggleCheck(String name, net.neoforged.neoforge.common.ModConfigSpec.BooleanValue key,
                                    java.util.function.Supplier<Boolean> feature) {
        boolean on = feature.get();
        key.set(false);
        boolean off = feature.get();
        key.set(true);
        check("config " + name + " switches its feature", on && !off && feature.get());
    }

    private static void run(ServerPlayer player, String command) {
        LOG.info("DEVTEST > /{}", command);
        player.server.getCommands().performPrefixedCommand(player.createCommandSourceStack().withPermission(4)
                .withCallback((ok, result) -> LOG.info("DEVTEST < /{} ok={} result={}", command, ok, result)), command);
    }

    private static void visit(ServerPlayer player, String biome, String... features) {
        STEPS.add(() -> {
            ServerLevel level = player.serverLevel();
            ResourceLocation id = ResourceLocation.parse(biome);
            Pair<BlockPos, Holder<Biome>> found = level.findClosestBiome3d(h -> h.is(id), player.blockPosition(), 6400, 32, 64);
            LOG.info("DEVTEST biome {} at {}", biome, found == null ? "NOT FOUND" : found.getFirst());
            if (found != null) {
                BlockPos p = found.getFirst();
                run(player, "tp @s " + p.getX() + " " + p.getY() + " " + p.getZ());
                wait = 200;
                STEPS.addFirst(() -> {
                    LOG.info("DEVTEST biome at feet: {}", level.getBiome(player.blockPosition()).getRegisteredName());
                    java.util.Map<String, Integer> counts = new java.util.TreeMap<>();
                    BlockPos c = player.blockPosition();
                    for (BlockPos q : BlockPos.betweenClosed(c.offset(-40, -60, -40), c.offset(40, 60, 40))) {
                        if (!level.isLoaded(q)) {
                            continue;
                        }
                        String n = level.getBlockState(q).getBlock().builtInRegistryHolder().key().location().toString();
                        if (n.startsWith("twentysix:")) {
                            counts.merge(n, 1, Integer::sum);
                        }
                    }
                    LOG.info("DEVTEST natural mod blocks near {}: {}", c, counts);
                    for (String f : features) {
                        run(player, "place feature " + f + " ~ ~ ~");
                    }
                    wait = 60;
                });
            }
        });
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        if (!Boolean.getBoolean("twentysix.devtest.autoworld")) {
            return;
        }
        var players = event.getServer().getPlayerList().getPlayers();
        if (players.isEmpty()) {
            return;
        }
        ServerPlayer player = players.get(0);
        if (ticks++ == 100) {
            run(player, "loot give @s loot minecraft:chests/abandoned_mineshaft");
            run(player, "give @s twentysix:sulfur_cube_bucket");
            run(player, "summon twentysix:sulfur_cube ~ ~ ~2");
            run(player, "advancement grant @s only twentysix:husbandry/uh_oh");
            // Wilderness Bound B-E
            run(player, "give @s twentysix:poplar_sign 4");
            run(player, "give @s twentysix:red_cushion 4");
            run(player, "give @s twentysix:straw_bed");
            run(player, "give @s twentysix:poplar_boat");
            run(player, "fill ~3 ~-1 ~-3 ~8 ~-1 ~3 minecraft:stone");
            run(player, "setblock ~3 ~ ~ twentysix:poplar_sign");
            run(player, "data get block ~3 ~ ~");
            run(player, "setblock ~4 ~ ~ twentysix:poplar_hanging_sign");
            run(player, "data get block ~4 ~ ~");
            run(player, "setblock ~5 ~ ~ twentysix:straw_bed[facing=north,part=foot]");
            run(player, "setblock ~5 ~ ~-1 twentysix:straw_bed[facing=north,part=head]");
            run(player, "setblock ~6 ~ ~ twentysix:red_poplar_leaves[persistent=true]");
            run(player, "setblock ~7 ~ ~ twentysix:shelf_mushroom[facing=east]");
            run(player, "setblock ~7 ~ ~1 twentysix:potted_poplar_sapling");
            run(player, "summon twentysix:cushion ~3 ~ ~2");
            run(player, "summon minecraft:boat ~ ~ ~-4 {Type:\"twentysix:poplar\"}");
            run(player, "data get entity @e[type=minecraft:boat,limit=1] Type");
            run(player, "kill @e[type=twentysix:cushion]");
            visit(player, "twentysix:dappled_forest", "twentysix:red_poplar", "twentysix:fallen_poplar_tree",
                    "twentysix:trees_dappled_forest", "twentysix:patch_red_shrub");
            STEPS.add(() -> {
                // Tiny Takeover A-C
                ServerLevel level = player.serverLevel();
                net.minecraft.core.BlockPos base = player.blockPosition().offset(0, 0, 6);
                run(player, "fill ~-2 ~-1 ~4 ~6 ~-1 ~8 minecraft:stone");
                run(player, "recipe give @s twentysix:name_tag");
                run(player, "loot give @s loot minecraft:chests/woodland_mansion");
                run(player, "loot give @s loot minecraft:chests/woodland_mansion");
                run(player, "setblock ~ ~ ~6 twentysix:golden_dandelion");
                run(player, "setblock ~1 ~ ~6 twentysix:potted_golden_dandelion");
                var pig = net.minecraft.world.entity.EntityType.PIG.create(level);
                pig.moveTo(base.getX() + 3, base.getY(), base.getZ());
                pig.setAge(-24000);
                level.addFreshEntity(pig);
                var stack = new net.minecraft.world.item.ItemStack(fr.frostbreker.twentysix.tinytakeover.init.TTRegistries.GOLDEN_DANDELION_ITEM.get(), 2);
                LOG.info("DEVTEST tt canUse={}", fr.frostbreker.twentysix.tinytakeover.AgeLock.canUse(stack, pig));
                fr.frostbreker.twentysix.tinytakeover.AgeLock.toggle(pig, player, stack);
                pig.ageUp(200, true);
                for (int i = 0; i < 100; i++) {
                    pig.setAge(pig.getAge() + 1);
                }
                LOG.info("DEVTEST tt locked={} age={} stack={} data={}", fr.frostbreker.twentysix.tinytakeover.AgeLock.isLocked(pig),
                        pig.getAge(), stack.getCount(), pig.getPersistentData());
                java.util.Map<String, Integer> variants = new java.util.TreeMap<>();
                for (int i = 0; i < 12; i++) {
                    for (var type : java.util.List.of(net.minecraft.world.entity.EntityType.PIG, net.minecraft.world.entity.EntityType.COW,
                            net.minecraft.world.entity.EntityType.CHICKEN, net.minecraft.world.entity.EntityType.CAT)) {
                        var e = type.create(level);
                        e.moveTo(base.getX() - 1, base.getY(), base.getZ() + 1);
                        level.addFreshEntity(e);
                        variants.merge(type.toShortString() + ":" + e.getPersistentData().getString("twentysix:sound_variant"), 1, Integer::sum);
                    }
                }
                LOG.info("DEVTEST tt variants {}", variants);
                var babyPig = net.minecraft.world.entity.EntityType.PIG.create(level);
                babyPig.setAge(-24000);
                LOG.info("DEVTEST tt remap baby pig ambient={} baby wolf hurt={}",
                        fr.frostbreker.twentysix.common.sound.SoundRemapper.remap(babyPig, net.minecraft.sounds.SoundEvents.PIG_AMBIENT).getLocation(),
                        fr.frostbreker.twentysix.common.sound.SoundRemapper.remap(babyWolf(level), net.minecraft.sounds.SoundEvents.WOLF_HURT).getLocation());
                net.minecraft.core.BlockPos note = base.offset(5, 0, 0);
                level.setBlockAndUpdate(note.below(), net.minecraft.world.level.block.Blocks.WEATHERED_CUT_COPPER.defaultBlockState());
                level.setBlockAndUpdate(note, net.minecraft.world.level.block.Blocks.NOTE_BLOCK.defaultBlockState());
                level.blockEvent(note, net.minecraft.world.level.block.Blocks.NOTE_BLOCK, 0, 0);
                LOG.info("DEVTEST tt note block on {}", level.getBlockState(note.below()));
                LOG.info("DEVTEST tt inventory: {}", player.getInventory().items.stream().filter(st -> !st.isEmpty())
                        .map(st -> st.getCount() + "x" + st.getItem()).toList());
                wait = 40;
            });
            STEPS.add(() -> {
                var recipes = player.server.getRecipeManager();
                java.util.function.Function<String, Boolean> has = id -> recipes.byKey(ResourceLocation.parse(id)).isPresent();
                LOG.info("DEVTEST tt recipes golden_dandelion={} name_tag={} stonecutting={} block registered={}",
                        has.apply("twentysix:golden_dandelion"), has.apply("twentysix:name_tag"),
                        has.apply("twentysix:deepslate_bricks_from_deepslate_stonecutting"),
                        net.minecraft.core.registries.BuiltInRegistries.BLOCK.containsKey(ResourceLocation.parse("twentysix:golden_dandelion")));
            });
            STEPS.add(() -> {
                // Tiny Takeover: lock persistence, unlock, refusals, config switches
                ServerLevel level = player.serverLevel();
                var dandelion = new net.minecraft.world.item.ItemStack(fr.frostbreker.twentysix.tinytakeover.init.TTRegistries.GOLDEN_DANDELION_ITEM.get(), 4);
                var pig = baby(level, net.minecraft.world.entity.EntityType.PIG);
                fr.frostbreker.twentysix.tinytakeover.AgeLock.toggle(pig, player, dandelion);
                var tag = pig.saveWithoutId(new net.minecraft.nbt.CompoundTag());
                var loaded = net.minecraft.world.entity.EntityType.PIG.create(level);
                loaded.load(tag);
                loaded.setAge(loaded.getAge() + 500);
                loaded.ageUp(600, true);
                check("lock survives save/load", fr.frostbreker.twentysix.tinytakeover.AgeLock.isLocked(loaded) && loaded.getAge() == -24000);
                fr.frostbreker.twentysix.tinytakeover.AgeLock.toggle(loaded, player, dandelion);
                loaded.setAge(loaded.getAge() + 500);
                check("unlocked baby grows", !fr.frostbreker.twentysix.tinytakeover.AgeLock.isLocked(loaded) && loaded.getAge() == -23500);
                var adult = net.minecraft.world.entity.EntityType.PIG.create(level);
                check("refused: adult pig", !fr.frostbreker.twentysix.tinytakeover.AgeLock.canUse(dandelion, adult));
                for (var t : java.util.List.of(net.minecraft.world.entity.EntityType.ZOMBIE, net.minecraft.world.entity.EntityType.VILLAGER,
                        net.minecraft.world.entity.EntityType.SKELETON_HORSE)) {
                    check("refused: baby " + t.toShortString(), !fr.frostbreker.twentysix.tinytakeover.AgeLock.canUse(dandelion, baby(level, t)));
                }
                for (var t : java.util.List.of(net.minecraft.world.entity.EntityType.HOGLIN, net.minecraft.world.entity.EntityType.TADPOLE,
                        net.minecraft.world.entity.EntityType.HORSE, net.minecraft.world.entity.EntityType.PANDA, net.minecraft.world.entity.EntityType.CAMEL)) {
                    check("accepted: baby " + t.toShortString(), fr.frostbreker.twentysix.tinytakeover.AgeLock.canUse(dandelion, baby(level, t)));
                }
                var tadpole = baby(level, net.minecraft.world.entity.EntityType.TADPOLE);
                fr.frostbreker.twentysix.tinytakeover.AgeLock.toggle(tadpole, player, dandelion);
                tadpole.moveTo(player.getX(), player.getY(), player.getZ());
                for (int i = 0; i < 100; i++) {
                    tadpole.aiStep();
                }
                check("locked tadpole keeps age", tadpole.saveWithoutId(new net.minecraft.nbt.CompoundTag()).getInt("Age") == 0);
                var skel = (net.minecraft.world.entity.AgeableMob) baby(level, net.minecraft.world.entity.EntityType.SKELETON_HORSE);
                skel.setAge(skel.getAge() + 500);
                check("baby skeleton horse never grows", skel.getAge() == -24000);
                // config switches (runtime keys)
                var babyPig = baby(level, net.minecraft.world.entity.EntityType.PIG);
                var babyCow = baby(level, net.minecraft.world.entity.EntityType.COW);
                var miniPig = net.minecraft.world.entity.EntityType.PIG.create(level);
                miniPig.getPersistentData().putString("twentysix:sound_variant", "mini");
                java.util.function.Supplier<Boolean> babySound = () -> fr.frostbreker.twentysix.common.sound.SoundRemapper.remap(babyPig,
                        net.minecraft.sounds.SoundEvents.PIG_AMBIENT) != net.minecraft.sounds.SoundEvents.PIG_AMBIENT;
                java.util.function.Supplier<Boolean> variantSound = () -> fr.frostbreker.twentysix.common.sound.SoundRemapper.remap(miniPig,
                        net.minecraft.sounds.SoundEvents.PIG_AMBIENT) != net.minecraft.sounds.SoundEvents.PIG_AMBIENT;
                java.util.function.Supplier<Boolean> lockOn = () -> fr.frostbreker.twentysix.tinytakeover.AgeLock.enabled();
                java.util.function.Supplier<Boolean> models = () -> fr.frostbreker.twentysix.tinytakeover.client.baby.BabyModels.active(babyPig);
                java.util.function.Supplier<Boolean> behaviour = () -> fr.frostbreker.twentysix.tinytakeover.AgeLock.behaviourChanges();
                java.util.function.Supplier<Boolean> nameTag = () -> fr.frostbreker.twentysix.common.loot.RemoveItemsModifier.enabled.getAsBoolean();
                check("defaults on", babySound.get() && variantSound.get() && lockOn.get() && models.get() && behaviour.get() && nameTag.get());
                toggleCheck("enableBabySounds", fr.frostbreker.twentysix.common.TwentySixConfig.TT_ENABLE_BABY_SOUNDS, babySound);
                toggleCheck("enableSoundVariants", fr.frostbreker.twentysix.common.TwentySixConfig.TT_ENABLE_SOUND_VARIANTS, variantSound);
                toggleCheck("enableGoldenDandelion", fr.frostbreker.twentysix.common.TwentySixConfig.TT_ENABLE_GOLDEN_DANDELION, lockOn);
                toggleCheck("enableBabyModels", fr.frostbreker.twentysix.common.TwentySixConfig.TT_ENABLE_BABY_MODELS, models);
                toggleCheck("enableMobBehaviourChanges", fr.frostbreker.twentysix.common.TwentySixConfig.TT_ENABLE_MOB_BEHAVIOUR_CHANGES, behaviour);
                toggleCheck("enableNameTagChanges", fr.frostbreker.twentysix.common.TwentySixConfig.TT_ENABLE_NAME_TAG_CHANGES, nameTag);
                for (var sup : java.util.List.of(babySound, variantSound, lockOn, models, behaviour, nameTag)) {
                    toggleCheck("enabled (module)", fr.frostbreker.twentysix.common.TwentySixConfig.TT_ENABLED, sup);
                }
                fr.frostbreker.twentysix.common.TwentySixConfig.TT_BABY_MODEL_BLACKLIST.set(java.util.List.of("minecraft:pig"));
                check("blacklist pig: pig old model, cow new", !models.get()
                        && fr.frostbreker.twentysix.tinytakeover.client.baby.BabyModels.active(babyCow));
                fr.frostbreker.twentysix.common.TwentySixConfig.TT_BABY_MODEL_BLACKLIST.set(java.util.List.of());
                check("blacklist cleared", models.get());
                wait = 20;
            });
            java.util.List<net.minecraft.world.entity.EntityType<?>> babies = new java.util.ArrayList<>(
                    fr.frostbreker.twentysix.tinytakeover.client.baby.BabyModels.types());
            babies.sort(java.util.Comparator.comparing(t -> net.minecraft.world.entity.EntityType.getKey(t).getPath()));
            for (int group = 0; group < babies.size(); group += 10) {
                java.util.List<net.minecraft.world.entity.EntityType<?>> part = babies.subList(group, Math.min(babies.size(), group + 10));
                int index = group / 10;
                STEPS.add(() -> {
                    // Tiny Takeover D: babies in front of the player, then a screenshot of the client
                    ServerLevel level = player.serverLevel();
                    run(player, "kill @e[type=!player,distance=..40]");
                    run(player, "fill ~-10 ~-1 ~-2 ~10 ~-1 ~12 minecraft:grass_block");
                    run(player, "fill ~-10 ~ ~-2 ~10 ~6 ~12 minecraft:air");
                    run(player, "time set noon");
                    run(player, "weather clear");
                    player.connection.teleport(player.getX(), player.getY(), player.getZ(), 0.0F, 25.0F);
                    StringBuilder names = new StringBuilder();
                    for (int i = 0; i < part.size(); i++) {
                        var entity = part.get(i).create(level);
                        if (!(entity instanceof net.minecraft.world.entity.Mob mob)) {
                            continue;
                        }
                        mob.moveTo(player.getX(), player.getY(), player.getZ());
                        mob.finalizeSpawn(level, level.getCurrentDifficultyAt(player.blockPosition()),
                                net.minecraft.world.entity.MobSpawnType.COMMAND, null);
                        mob.setBaby(true);
                        if (mob instanceof net.minecraft.world.entity.TamableAnimal tamable) {
                            tamable.tame(player);
                        }
                        if (mob instanceof net.minecraft.world.entity.AgeableMob ageable) {
                            ageable.setAge(-24000);
                        }
                        mob.setNoAi(true);
                        mob.setNoGravity(false);
                        double x = player.getX() - 4.5 + (i % 5) * 2.25;
                        double z = player.getZ() + 4.0 + (i / 5) * 2.5;
                        mob.moveTo(x, player.getY(), z, 180.0F, 0.0F);
                        mob.setYHeadRot(180.0F);
                        mob.yBodyRot = 180.0F;
                        level.addFreshEntity(mob);
                        names.append(i).append('=').append(net.minecraft.world.entity.EntityType.getKey(part.get(i)).getPath()).append(' ');
                    }
                    LOG.info("DEVTEST babies {}: {}", index, names);
                    Minecraft.getInstance().execute(() -> Minecraft.getInstance().options.hideGui = true);
                    wait = 60;
                    STEPS.addFirst(() -> {
                        Minecraft mc = Minecraft.getInstance();
                        mc.execute(() -> {
                            mc.options.hideGui = true;
                            mc.execute(() -> net.minecraft.client.Screenshot.grab(mc.gameDirectory, "devtest-babies-" + index + ".png",
                                    mc.getMainRenderTarget(), msg -> LOG.info("DEVTEST screenshot {}", msg.getString())));
                        });
                        LOG.info("DEVTEST baby models {}", fr.frostbreker.twentysix.tinytakeover.client.baby.BabyModels.describe());
                        wait = 20;
                    });
                });
            }
            STEPS.add(() -> {
                run(player, "locate structure #twentysix:abandoned_camp");
                run(player, "place structure twentysix:abandoned_camp_dappled_forest ~ ~ ~");
                run(player, "place structure twentysix:abandoned_camp_snowy_taiga ~60 ~ ~");
                run(player, "loot give @s loot twentysix:chests/abandoned_camp_common_chest");
                run(player, "loot give @s loot twentysix:chests/abandoned_camp_secret_chest");
                run(player, "loot give @s loot twentysix:barrels/abandoned_camp_barrel");
                wait = 100;
                STEPS.addFirst(() -> {
                    ServerLevel level = player.serverLevel();
                    int cushions = level.getEntitiesOfClass(fr.frostbreker.twentysix.wildernessbound.entity.Cushion.class,
                            player.getBoundingBox().inflate(120)).size();
                    LOG.info("DEVTEST camp cushions near player: {}", cushions);
                    LOG.info("DEVTEST inventory: {}", player.getInventory().items.stream().filter(st -> !st.isEmpty())
                            .map(st -> st.getCount() + "x" + st.getItem() + (st.has(net.minecraft.core.component.DataComponents.ITEM_NAME)
                                    ? "(" + st.getHoverName().getString() + ")" : "")).toList());
                    wait = 20;
                });
            });
            visit(player, "twentysix:sulfur_caves", "twentysix:sulfur_spike_cluster", "twentysix:sulfur_pool",
                    "twentysix:sulfur_spike", "twentysix:sulfur_spring", "twentysix:rooted_sulfur_spring");
            visit(player, "twentysix:ice_caves");
            STEPS.add(() -> LOG.info("DEVTEST DONE"));
            wait = 20;
        }
        if (ticks > 100 && !STEPS.isEmpty() && --wait <= 0) {
            STEPS.poll().run();
        }
    }
}
