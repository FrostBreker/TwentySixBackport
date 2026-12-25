package fr.frostbreker.twentysix.wildernessbound.init;

import fr.frostbreker.twentysix.TwentySixMod;
import fr.frostbreker.twentysix.common.compat.DeferredBlock;
import fr.frostbreker.twentysix.common.compat.DeferredHolder;
import fr.frostbreker.twentysix.common.compat.DeferredRegister;
import fr.frostbreker.twentysix.common.compat.Props;
import fr.frostbreker.twentysix.wildernessbound.block.PoplarLeavesBlock;
import fr.frostbreker.twentysix.wildernessbound.block.PoplarSaplingBlock;
import fr.frostbreker.twentysix.wildernessbound.block.RedShrubBlock;
import fr.frostbreker.twentysix.wildernessbound.block.ShelfMushroomBlock;
import fr.frostbreker.twentysix.wildernessbound.block.StrawBedBlock;
import fr.frostbreker.twentysix.wildernessbound.sign.CeilingHangingSignBlock;
import fr.frostbreker.twentysix.wildernessbound.sign.HangingSignBlockEntity;
import fr.frostbreker.twentysix.wildernessbound.sign.WallHangingSignBlock;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.AbstractButtonBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.FenceBlock;
import net.minecraft.block.FenceGateBlock;
import net.minecraft.block.FlowerPotBlock;
import net.minecraft.block.PressurePlateBlock;
import net.minecraft.block.RotatedPillarBlock;
import net.minecraft.block.SlabBlock;
import net.minecraft.block.SoundType;
import net.minecraft.block.StairsBlock;
import net.minecraft.block.StandingSignBlock;
import net.minecraft.block.TrapDoorBlock;
import net.minecraft.block.WallSignBlock;
import net.minecraft.block.WoodType;
import net.minecraft.block.material.MaterialColor;
import net.minecraft.block.material.PushReaction;
import net.minecraft.item.DyeColor;
import net.minecraft.state.properties.NoteBlockInstrument;
import net.minecraft.tileentity.TileEntityType;
import net.minecraft.util.Direction;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.registry.Registry;
import net.minecraftforge.eventbus.api.IEventBus;

import java.util.EnumMap;
import java.util.Map;

/**
 * Blocks of Wilderness Bound. Properties follow Blocks of 26.4.1 (01 §1).
 */
public final class WBBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(TwentySixMod.MOD_ID);

    // Phase A (02 §1): wool and concrete stairs (full copy) and slabs (legacy copy), registered color by color.
    public static final Map<DyeColor, DeferredBlock<StairsBlock>> WOOL_STAIRS = new EnumMap<>(DyeColor.class);
    public static final Map<DyeColor, DeferredBlock<SlabBlock>> WOOL_SLABS = new EnumMap<>(DyeColor.class);
    public static final Map<DyeColor, DeferredBlock<StairsBlock>> CONCRETE_STAIRS = new EnumMap<>(DyeColor.class);
    public static final Map<DyeColor, DeferredBlock<SlabBlock>> CONCRETE_SLABS = new EnumMap<>(DyeColor.class);

    static {
        for (DyeColor color : DyeColor.values()) {
            WOOL_STAIRS.put(color, stairs(color + "_wool"));
            WOOL_SLABS.put(color, slab(color + "_wool"));
        }
        for (DyeColor color : DyeColor.values()) {
            CONCRETE_STAIRS.put(color, stairs(color + "_concrete"));
            CONCRETE_SLABS.put(color, slab(color + "_concrete"));
        }
    }

    // Phase B (02 §2): poplar family. Door, trapdoor, button and pressure plate use the oak block set (26.4.1 DEFAULT_WOOD).
    public static final WoodType POPLAR_WOOD_TYPE = WoodType.register(WoodType.create("twentysix:poplar"));
    public static final DeferredBlock<PoplarSaplingBlock> POPLAR_SAPLING = BLOCKS.register("poplar_sapling", () -> new PoplarSaplingBlock(
            Props.of().mapColor(MaterialColor.METAL).noCollission().randomTicks().instabreak().sound(SoundType.GRASS)
                    .pushReaction(PushReaction.DESTROY)));
    public static final DeferredBlock<FlowerPotBlock> POTTED_POPLAR_SAPLING = BLOCKS.register("potted_poplar_sapling",
            () -> new FlowerPotBlock(() -> (FlowerPotBlock) Blocks.FLOWER_POT, POPLAR_SAPLING,
                    Props.of().instabreak().noOcclusion().pushReaction(PushReaction.DESTROY)));
    public static final DeferredBlock<RotatedPillarBlock> POPLAR_LOG = BLOCKS.register("poplar_log",
            () -> new RotatedPillarBlock(log(MaterialColor.COLOR_LIGHT_GRAY, MaterialColor.PODZOL)));
    public static final DeferredBlock<RotatedPillarBlock> STRIPPED_POPLAR_LOG = BLOCKS.register("stripped_poplar_log",
            () -> new RotatedPillarBlock(log(MaterialColor.COLOR_LIGHT_GRAY, MaterialColor.COLOR_LIGHT_GRAY)));
    public static final DeferredBlock<RotatedPillarBlock> POPLAR_WOOD = BLOCKS.register("poplar_wood",
            () -> new RotatedPillarBlock(wood(MaterialColor.PODZOL)));
    public static final DeferredBlock<RotatedPillarBlock> STRIPPED_POPLAR_WOOD = BLOCKS.register("stripped_poplar_wood",
            () -> new RotatedPillarBlock(wood(MaterialColor.COLOR_LIGHT_GRAY)));
    public static final DeferredBlock<Block> POPLAR_PLANKS = BLOCKS.register("poplar_planks", () -> new Block(
            Props.of().mapColor(MaterialColor.COLOR_LIGHT_GRAY).instrument(NoteBlockInstrument.BASS)
                    .strength(2.0F, 3.0F).sound(SoundType.WOOD).ignitedByLava()));
    public static final DeferredBlock<StairsBlock> POPLAR_STAIRS = BLOCKS.register("poplar_stairs",
            () -> new StairsBlock(POPLAR_PLANKS.get().defaultBlockState(), AbstractBlock.Properties.copy(POPLAR_PLANKS.get())));
    public static final DeferredBlock<SlabBlock> POPLAR_SLAB = BLOCKS.register("poplar_slab",
            () -> new SlabBlock(AbstractBlock.Properties.copy(POPLAR_PLANKS.get())));
    public static final DeferredBlock<FenceBlock> POPLAR_FENCE = BLOCKS.register("poplar_fence", () -> new FenceBlock(
            Props.of().mapColor(MaterialColor.COLOR_LIGHT_GRAY).forceSolidOn().instrument(NoteBlockInstrument.BASS)
                    .strength(2.0F, 3.0F).sound(SoundType.WOOD).ignitedByLava()));
    public static final DeferredBlock<FenceGateBlock> POPLAR_FENCE_GATE = BLOCKS.register("poplar_fence_gate", () -> new FenceGateBlock(
            Props.of().mapColor(MaterialColor.COLOR_LIGHT_GRAY).forceSolidOn()
                    .instrument(NoteBlockInstrument.BASS).strength(2.0F, 3.0F).ignitedByLava()));
    public static final DeferredBlock<DoorBlock> POPLAR_DOOR = BLOCKS.register("poplar_door", () -> new DoorBlock(
            Props.of().mapColor(MaterialColor.COLOR_LIGHT_GRAY).instrument(NoteBlockInstrument.BASS).strength(3.0F)
                    .noOcclusion().ignitedByLava().pushReaction(PushReaction.DESTROY)));
    public static final DeferredBlock<TrapDoorBlock> POPLAR_TRAPDOOR = BLOCKS.register("poplar_trapdoor", () -> new TrapDoorBlock(
            Props.of().mapColor(MaterialColor.COLOR_LIGHT_GRAY).instrument(NoteBlockInstrument.BASS)
                    .strength(3.0F).noOcclusion().isValidSpawn((state, level, pos, type) -> false).ignitedByLava()));
    public static final DeferredBlock<PressurePlateBlock> POPLAR_PRESSURE_PLATE = BLOCKS.register("poplar_pressure_plate",
            () -> new PressurePlateBlock(PressurePlateBlock.Sensitivity.EVERYTHING, Props.of().mapColor(MaterialColor.COLOR_LIGHT_GRAY)
                    .forceSolidOn().instrument(NoteBlockInstrument.BASS).noCollission().strength(0.5F).ignitedByLava()
                    .pushReaction(PushReaction.DESTROY)));
    public static final DeferredBlock<AbstractButtonBlock> POPLAR_BUTTON = BLOCKS.register("poplar_button", () -> new net.minecraft.block.WoodButtonBlock(
            Props.of().noCollission().strength(0.5F).pushReaction(PushReaction.DESTROY)));
    public static final DeferredBlock<StandingSignBlock> POPLAR_SIGN = BLOCKS.register("poplar_sign", () -> new StandingSignBlock(
            sign(), POPLAR_WOOD_TYPE));
    public static final DeferredBlock<WallSignBlock> POPLAR_WALL_SIGN = BLOCKS.register("poplar_wall_sign", () -> new WallSignBlock(
            sign().lootFrom(POPLAR_SIGN), POPLAR_WOOD_TYPE));
    public static final DeferredBlock<CeilingHangingSignBlock> POPLAR_HANGING_SIGN = BLOCKS.register("poplar_hanging_sign",
            () -> new CeilingHangingSignBlock(sign(), POPLAR_WOOD_TYPE));
    public static final DeferredBlock<WallHangingSignBlock> POPLAR_WALL_HANGING_SIGN = BLOCKS.register("poplar_wall_hanging_sign",
            () -> new WallHangingSignBlock(sign().lootFrom(POPLAR_HANGING_SIGN), POPLAR_WOOD_TYPE));
    public static final DeferredBlock<PoplarLeavesBlock> RED_POPLAR_LEAVES = leaves("red_poplar_leaves", MaterialColor.COLOR_RED,
            WBParticles.RED_POPLAR_LEAVES);
    public static final DeferredBlock<PoplarLeavesBlock> ORANGE_POPLAR_LEAVES = leaves("orange_poplar_leaves", MaterialColor.COLOR_ORANGE,
            WBParticles.ORANGE_POPLAR_LEAVES);
    public static final DeferredBlock<PoplarLeavesBlock> YELLOW_POPLAR_LEAVES = leaves("yellow_poplar_leaves", MaterialColor.COLOR_YELLOW,
            WBParticles.YELLOW_POPLAR_LEAVES);

    // Phase C (02 §3–4): red shrub, shelf mushroom.
    public static final DeferredBlock<RedShrubBlock> RED_SHRUB = BLOCKS.register("red_shrub", () -> new RedShrubBlock(
            Props.of().mapColor(MaterialColor.CRIMSON_NYLIUM).replaceable().noCollission().instabreak()
                    .sound(WBSoundTypes.RED_SHRUB).ignitedByLava().pushReaction(PushReaction.DESTROY)));
    public static final DeferredBlock<ShelfMushroomBlock> SHELF_MUSHROOM = BLOCKS.register("shelf_mushroom", () -> new ShelfMushroomBlock(
            Props.of().mapColor(MaterialColor.TERRACOTTA_YELLOW).sound(WBSoundTypes.SHELF_MUSHROOM).noOcclusion()
                    .pushReaction(PushReaction.DESTROY)));

    // Phase D (02 §5). 26.x PushReaction.POPPED does not exist in 1.21.1: DESTROY, as the vanilla beds.
    public static final DeferredBlock<StrawBedBlock> STRAW_BED = BLOCKS.register("straw_bed", () -> new StrawBedBlock(
            Props.of().mapColor(MaterialColor.COLOR_YELLOW).sound(WBSoundTypes.STRAW_BED).strength(0.2F)
                    .noOcclusion().ignitedByLava().pushReaction(PushReaction.DESTROY)));

    public static final DeferredRegister<TileEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.TILE_ENTITIES, TwentySixMod.MOD_ID);
    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<TileEntityType<?>, TileEntityType<HangingSignBlockEntity>> HANGING_SIGN_ENTITY = BLOCK_ENTITIES.register("hanging_sign",
            () -> TileEntityType.Builder.of(HangingSignBlockEntity::new, POPLAR_HANGING_SIGN.get(), POPLAR_WALL_HANGING_SIGN.get()).build(null));

    private WBBlocks() {
    }

    static Block vanilla(String name) {
        return Registry.BLOCK.get(new ResourceLocation(name));
    }

    public static net.minecraft.item.Item vanillaItem(String name) {
        return Registry.ITEM.get(new ResourceLocation(name));
    }

    private static DeferredBlock<StairsBlock> stairs(String base) {
        return BLOCKS.register(base + "_stairs", () -> new StairsBlock(vanilla(base).defaultBlockState(),
                AbstractBlock.Properties.copy(vanilla(base))));
    }

    private static DeferredBlock<SlabBlock> slab(String base) {
        return BLOCKS.register(base + "_slab", () -> new SlabBlock(AbstractBlock.Properties.copy(vanilla(base))));
    }

    private static AbstractBlock.Properties log(MaterialColor top, MaterialColor side) {
        return Props.of().mapColor(state -> state.getValue(RotatedPillarBlock.AXIS) == Direction.Axis.Y ? top : side)
                .instrument(NoteBlockInstrument.BASS).strength(2.0F).sound(SoundType.WOOD).ignitedByLava();
    }

    private static AbstractBlock.Properties wood(MaterialColor color) {
        return Props.of().mapColor(color).instrument(NoteBlockInstrument.BASS).strength(2.0F)
                .sound(SoundType.WOOD).ignitedByLava();
    }

    private static AbstractBlock.Properties sign() {
        return Props.of().mapColor(MaterialColor.COLOR_LIGHT_GRAY).forceSolidOn().instrument(NoteBlockInstrument.BASS)
                .noCollission().strength(1.0F).ignitedByLava();
    }

    private static DeferredBlock<PoplarLeavesBlock> leaves(String name, MaterialColor color,
                                                           java.util.function.Supplier<? extends net.minecraft.particles.IParticleData> particle) {
        return BLOCKS.register(name, () -> new PoplarLeavesBlock(particle, Props.of().mapColor(color)
                .strength(0.2F).randomTicks().sound(WBSoundTypes.POPLAR_LEAVES).noOcclusion()
                .isValidSpawn((s, l, p, t) -> t == net.minecraft.entity.EntityType.OCELOT || t == net.minecraft.entity.EntityType.PARROT).isSuffocating((s, l, p) -> false).isViewBlocking((s, l, p) -> false)
                .ignitedByLava().pushReaction(PushReaction.DESTROY).isRedstoneConductor((s, l, p) -> false)));
    }

    public static void register(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
    }
}
