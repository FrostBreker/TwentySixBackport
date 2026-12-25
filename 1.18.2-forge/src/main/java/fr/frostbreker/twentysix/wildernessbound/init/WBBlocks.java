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
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraft.world.level.block.PressurePlateBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.StandingSignBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.WallSignBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.level.material.MaterialColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraftforge.eventbus.api.IEventBus;

import java.util.EnumMap;
import java.util.Map;

/**
 * Blocks of Wilderness Bound. Properties follow Blocks of 26.4.1 (01 §1).
 */
public final class WBBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(TwentySixMod.MOD_ID);

    // Phase A (02 §1): wool and concrete stairs (full copy) and slabs (legacy copy), registered color by color.
    public static final Map<DyeColor, DeferredBlock<StairBlock>> WOOL_STAIRS = new EnumMap<>(DyeColor.class);
    public static final Map<DyeColor, DeferredBlock<SlabBlock>> WOOL_SLABS = new EnumMap<>(DyeColor.class);
    public static final Map<DyeColor, DeferredBlock<StairBlock>> CONCRETE_STAIRS = new EnumMap<>(DyeColor.class);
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
    public static final DeferredBlock<StairBlock> POPLAR_STAIRS = BLOCKS.register("poplar_stairs",
            () -> new StairBlock(POPLAR_PLANKS.get().defaultBlockState(), BlockBehaviour.Properties.copy(POPLAR_PLANKS.get())));
    public static final DeferredBlock<SlabBlock> POPLAR_SLAB = BLOCKS.register("poplar_slab",
            () -> new SlabBlock(BlockBehaviour.Properties.copy(POPLAR_PLANKS.get())));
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
    public static final DeferredBlock<ButtonBlock> POPLAR_BUTTON = BLOCKS.register("poplar_button", () -> new net.minecraft.world.level.block.WoodButtonBlock(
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

    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registry.BLOCK_ENTITY_TYPE_REGISTRY, TwentySixMod.MOD_ID);
    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<HangingSignBlockEntity>> HANGING_SIGN_ENTITY = BLOCK_ENTITIES.register("hanging_sign",
            () -> BlockEntityType.Builder.of(HangingSignBlockEntity::new, POPLAR_HANGING_SIGN.get(), POPLAR_WALL_HANGING_SIGN.get()).build(null));

    private WBBlocks() {
    }

    static Block vanilla(String name) {
        return Registry.BLOCK.get(new ResourceLocation(name));
    }

    public static net.minecraft.world.item.Item vanillaItem(String name) {
        return Registry.ITEM.get(new ResourceLocation(name));
    }

    private static DeferredBlock<StairBlock> stairs(String base) {
        return BLOCKS.register(base + "_stairs", () -> new StairBlock(vanilla(base).defaultBlockState(),
                BlockBehaviour.Properties.copy(vanilla(base))));
    }

    private static DeferredBlock<SlabBlock> slab(String base) {
        return BLOCKS.register(base + "_slab", () -> new SlabBlock(BlockBehaviour.Properties.copy(vanilla(base))));
    }

    private static BlockBehaviour.Properties log(MaterialColor top, MaterialColor side) {
        return Props.of().mapColor(state -> state.getValue(RotatedPillarBlock.AXIS) == Direction.Axis.Y ? top : side)
                .instrument(NoteBlockInstrument.BASS).strength(2.0F).sound(SoundType.WOOD).ignitedByLava();
    }

    private static BlockBehaviour.Properties wood(MaterialColor color) {
        return Props.of().mapColor(color).instrument(NoteBlockInstrument.BASS).strength(2.0F)
                .sound(SoundType.WOOD).ignitedByLava();
    }

    private static BlockBehaviour.Properties sign() {
        return Props.of().mapColor(MaterialColor.COLOR_LIGHT_GRAY).forceSolidOn().instrument(NoteBlockInstrument.BASS)
                .noCollission().strength(1.0F).ignitedByLava();
    }

    private static DeferredBlock<PoplarLeavesBlock> leaves(String name, MaterialColor color,
                                                           java.util.function.Supplier<? extends net.minecraft.core.particles.ParticleOptions> particle) {
        return BLOCKS.register(name, () -> new PoplarLeavesBlock(particle, Props.of().mapColor(color)
                .strength(0.2F).randomTicks().sound(WBSoundTypes.POPLAR_LEAVES).noOcclusion()
                .isValidSpawn((s, l, p, t) -> t == net.minecraft.world.entity.EntityType.OCELOT || t == net.minecraft.world.entity.EntityType.PARROT).isSuffocating((s, l, p) -> false).isViewBlocking((s, l, p) -> false)
                .ignitedByLava().pushReaction(PushReaction.DESTROY).isRedstoneConductor((s, l, p) -> false)));
    }

    public static void register(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
    }
}
