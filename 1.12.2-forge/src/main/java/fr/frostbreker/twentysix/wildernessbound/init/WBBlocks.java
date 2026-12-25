package fr.frostbreker.twentysix.wildernessbound.init;

import fr.frostbreker.twentysix.TwentySixMod;
import fr.frostbreker.twentysix.common.block.ModBlock;
import fr.frostbreker.twentysix.common.block.ModButton;
import fr.frostbreker.twentysix.common.block.ModDoor;
import fr.frostbreker.twentysix.common.block.ModFence;
import fr.frostbreker.twentysix.common.block.ModFenceGate;
import fr.frostbreker.twentysix.common.block.ModPillar;
import fr.frostbreker.twentysix.common.block.ModPressurePlate;
import fr.frostbreker.twentysix.common.block.ModSlab;
import fr.frostbreker.twentysix.common.block.ModStairs;
import fr.frostbreker.twentysix.common.block.ModTrapDoor;
import fr.frostbreker.twentysix.common.block.PottedPlantBlock;
import fr.frostbreker.twentysix.common.compat.DeferredBlock;
import fr.frostbreker.twentysix.common.compat.DeferredRegister;
import fr.frostbreker.twentysix.common.compat.ParticleType;
import fr.frostbreker.twentysix.common.compat.Props;
import fr.frostbreker.twentysix.wildernessbound.block.PoplarHangingSignBlock;
import fr.frostbreker.twentysix.wildernessbound.block.PoplarLeavesBlock;
import fr.frostbreker.twentysix.wildernessbound.block.PoplarSaplingBlock;
import fr.frostbreker.twentysix.wildernessbound.block.PoplarSignBlock;
import fr.frostbreker.twentysix.wildernessbound.block.RedShrubBlock;
import fr.frostbreker.twentysix.wildernessbound.block.ShelfMushroomBlock;
import fr.frostbreker.twentysix.wildernessbound.block.StrawBedBlock;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.EnumPushReaction;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.item.EnumDyeColor;

import java.util.EnumMap;
import java.util.Map;

/**
 * Blocks of Wilderness Bound. Properties follow Blocks of 26.4.1 (01 §1).
 */
public final class WBBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(TwentySixMod.MOD_ID);

    // Phase A (02 §1): wool and concrete stairs (full copy) and slabs (legacy copy), registered color by color.
    public static final Map<EnumDyeColor, DeferredBlock<ModStairs>> WOOL_STAIRS = new EnumMap<>(EnumDyeColor.class);
    public static final Map<EnumDyeColor, DeferredBlock<ModSlab>> WOOL_SLABS = new EnumMap<>(EnumDyeColor.class);
    public static final Map<EnumDyeColor, DeferredBlock<ModStairs>> CONCRETE_STAIRS = new EnumMap<>(EnumDyeColor.class);
    public static final Map<EnumDyeColor, DeferredBlock<ModSlab>> CONCRETE_SLABS = new EnumMap<>(EnumDyeColor.class);

    static {
        for (EnumDyeColor color : EnumDyeColor.values()) {
            WOOL_STAIRS.put(color, coloredStairs(name(color) + "_wool", Blocks.WOOL, color));
            WOOL_SLABS.put(color, coloredSlab(name(color) + "_wool", Blocks.WOOL, color));
        }
        for (EnumDyeColor color : EnumDyeColor.values()) {
            CONCRETE_STAIRS.put(color, coloredStairs(name(color) + "_concrete", Blocks.CONCRETE, color));
            CONCRETE_SLABS.put(color, coloredSlab(name(color) + "_concrete", Blocks.CONCRETE, color));
        }
    }

    // Phase B (02 §2): poplar family.
    public static final DeferredBlock<PoplarSaplingBlock> POPLAR_SAPLING = BLOCKS.register("poplar_sapling", () -> new PoplarSaplingBlock(
            Props.of(Material.PLANTS).noCollission().randomTicks().instabreak().sound(SoundType.PLANT)));
    public static final DeferredBlock<PottedPlantBlock> POTTED_POPLAR_SAPLING = BLOCKS.register("potted_poplar_sapling", () -> new PottedPlantBlock(POPLAR_SAPLING));
    public static final DeferredBlock<ModPillar> POPLAR_LOG = BLOCKS.register("poplar_log", () -> new ModPillar(wood(MapColor.OBSIDIAN), MapColor.SILVER, true));
    public static final DeferredBlock<ModPillar> STRIPPED_POPLAR_LOG = BLOCKS.register("stripped_poplar_log", () -> new ModPillar(wood(MapColor.SILVER), MapColor.SILVER, true));
    public static final DeferredBlock<ModPillar> POPLAR_WOOD = BLOCKS.register("poplar_wood", () -> new ModPillar(wood(MapColor.OBSIDIAN), MapColor.OBSIDIAN, true));
    public static final DeferredBlock<ModPillar> STRIPPED_POPLAR_WOOD = BLOCKS.register("stripped_poplar_wood", () -> new ModPillar(wood(MapColor.SILVER), MapColor.SILVER, true));
    public static final DeferredBlock<Block> POPLAR_PLANKS = BLOCKS.register("poplar_planks", () -> new ModBlock(planks()));
    public static final DeferredBlock<ModStairs> POPLAR_STAIRS = BLOCKS.register("poplar_stairs", () -> new ModStairs(POPLAR_PLANKS.get().getDefaultState()));
    public static final DeferredBlock<ModSlab> POPLAR_SLAB = BLOCKS.register("poplar_slab", () -> new ModSlab(POPLAR_PLANKS.get()));
    public static final DeferredBlock<ModFence> POPLAR_FENCE = BLOCKS.register("poplar_fence", () -> new ModFence(planks()));
    public static final DeferredBlock<ModFenceGate> POPLAR_FENCE_GATE = BLOCKS.register("poplar_fence_gate", () -> new ModFenceGate(planks()));
    public static final DeferredBlock<ModDoor> POPLAR_DOOR = BLOCKS.register("poplar_door", () -> new ModDoor(MapColor.SILVER));
    public static final DeferredBlock<ModTrapDoor> POPLAR_TRAPDOOR = BLOCKS.register("poplar_trapdoor", () -> new ModTrapDoor());
    public static final DeferredBlock<ModPressurePlate> POPLAR_PRESSURE_PLATE = BLOCKS.register("poplar_pressure_plate", () -> new ModPressurePlate());
    public static final DeferredBlock<ModButton> POPLAR_BUTTON = BLOCKS.register("poplar_button", () -> new ModButton());
    public static final DeferredBlock<PoplarSignBlock.Standing> POPLAR_SIGN = BLOCKS.register("poplar_sign", () -> new PoplarSignBlock.Standing());
    public static final DeferredBlock<PoplarSignBlock.Wall> POPLAR_WALL_SIGN = BLOCKS.register("poplar_wall_sign", () -> new PoplarSignBlock.Wall());
    public static final DeferredBlock<PoplarHangingSignBlock.Ceiling> POPLAR_HANGING_SIGN = BLOCKS.register("poplar_hanging_sign", () -> new PoplarHangingSignBlock.Ceiling());
    public static final DeferredBlock<PoplarHangingSignBlock.Wall> POPLAR_WALL_HANGING_SIGN = BLOCKS.register("poplar_wall_hanging_sign", () -> new PoplarHangingSignBlock.Wall());
    public static final DeferredBlock<PoplarLeavesBlock> RED_POPLAR_LEAVES = leaves("red_poplar_leaves", MapColor.RED,
            WBParticles.RED_POPLAR_LEAVES);
    public static final DeferredBlock<PoplarLeavesBlock> ORANGE_POPLAR_LEAVES = leaves("orange_poplar_leaves", MapColor.ADOBE,
            WBParticles.ORANGE_POPLAR_LEAVES);
    public static final DeferredBlock<PoplarLeavesBlock> YELLOW_POPLAR_LEAVES = leaves("yellow_poplar_leaves", MapColor.YELLOW,
            WBParticles.YELLOW_POPLAR_LEAVES);

    // Phase C (02 §3–4): red shrub, shelf mushroom.
    public static final DeferredBlock<RedShrubBlock> RED_SHRUB = BLOCKS.register("red_shrub", () -> new RedShrubBlock(
            Props.of(Material.VINE).mapColor(MapColor.RED).noCollission().instabreak().sound(WBSoundTypes.RED_SHRUB)));
    public static final DeferredBlock<ShelfMushroomBlock> SHELF_MUSHROOM = BLOCKS.register("shelf_mushroom", () -> new ShelfMushroomBlock(
            Props.of(Material.GOURD).mapColor(MapColor.YELLOW_STAINED_HARDENED_CLAY).sound(WBSoundTypes.SHELF_MUSHROOM).noOcclusion()
                    .pushReaction(EnumPushReaction.DESTROY)));

    // Phase D (02 §5). 26.x EnumPushReaction.POPPED does not exist in 1.21.1: DESTROY, as the vanilla beds.
    public static final DeferredBlock<StrawBedBlock> STRAW_BED = BLOCKS.register("straw_bed", () -> new StrawBedBlock(
            Props.of(Material.CLOTH).mapColor(MapColor.YELLOW).sound(WBSoundTypes.STRAW_BED).strength(0.2F)));

    private WBBlocks() {
    }

    /** The name of a color in the ids of the later versions. */
    public static String name(EnumDyeColor color) {
        return color == EnumDyeColor.SILVER ? "light_gray" : color.getName();
    }

    private static DeferredBlock<ModStairs> coloredStairs(String base, Block block, EnumDyeColor color) {
        return BLOCKS.register(base + "_stairs", () -> new ModStairs(block.getStateFromMeta(color.getMetadata())));
    }

    private static DeferredBlock<ModSlab> coloredSlab(String base, Block block, EnumDyeColor color) {
        return BLOCKS.register(base + "_slab", () -> new ModSlab(Props.copy(block).mapColor(MapColor.getBlockColor(color))));
    }

    private static Props planks() {
        return Props.of(Material.WOOD).mapColor(MapColor.SILVER).strength(2.0F, 3.0F).sound(SoundType.WOOD);
    }

    private static Props wood(MapColor color) {
        return Props.of(Material.WOOD).mapColor(color).strength(2.0F).sound(SoundType.WOOD);
    }

    private static DeferredBlock<PoplarLeavesBlock> leaves(String name, MapColor color, ParticleType particle) {
        return BLOCKS.register(name, () -> new PoplarLeavesBlock(particle, Props.of(Material.LEAVES).mapColor(color).strength(0.2F).randomTicks()
                .sound(WBSoundTypes.POPLAR_LEAVES)));
    }

    public static void register() {
        BLOCKS.register();
    }
}
