package fr.frostbreker.twentysix.deepfreeze.init;

import fr.frostbreker.twentysix.common.compat.Props;
import fr.frostbreker.twentysix.TwentySixMod;
import fr.frostbreker.twentysix.deepfreeze.block.BrittleIceBlock;
import fr.frostbreker.twentysix.deepfreeze.block.IceCrystalBlock;
import fr.frostbreker.twentysix.deepfreeze.block.IcicleBlock;
import net.minecraft.entity.EntityType;
import net.minecraft.block.material.PushReaction;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.RotatedPillarBlock;
import net.minecraft.block.SlabBlock;
import net.minecraft.block.SoundType;
import net.minecraft.block.StairsBlock;
import net.minecraft.block.WallBlock;
import net.minecraft.block.AbstractBlock;
import net.minecraft.state.properties.NoteBlockInstrument;
import net.minecraft.block.material.MaterialColor;
import net.minecraftforge.eventbus.api.IEventBus;
import fr.frostbreker.twentysix.common.compat.DeferredBlock;
import fr.frostbreker.twentysix.common.compat.DeferredRegister;

import java.util.function.Supplier;

/**
 * Blocks of Deep Freeze. Properties follow vanilla 26.4.1 (Blocks.java); slabs, stairs and walls
 * copy their base block like registerSlab/registerStair/registerWall in 26.4 (legacy copy for slabs and walls, full copy for stairs).
 */
public final class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(TwentySixMod.MOD_ID);

    private static AbstractBlock.Properties calcite() {
        return Props.of().mapColor(MaterialColor.TERRACOTTA_WHITE).instrument(NoteBlockInstrument.BASEDRUM)
                .requiresCorrectToolForDrops().strength(0.75F).sound(SoundType.STONE);
    }

    /** Vanilla has calcite since 1.17: the mod brings it here, for the families below and the Ice Caves. */
    public static final DeferredBlock<Block> CALCITE = BLOCKS.registerSimpleBlock("calcite", calcite());

    // Phase A: calcite families
    public static final DeferredBlock<RotatedPillarBlock> CALCITE_PILLAR = BLOCKS.registerBlock("calcite_pillar",
            RotatedPillarBlock::new, calcite());
    public static final DeferredBlock<SlabBlock> CALCITE_SLAB = slab("calcite_slab", CALCITE);
    public static final DeferredBlock<StairsBlock> CALCITE_STAIRS = stairs("calcite_stairs", CALCITE);
    public static final DeferredBlock<WallBlock> CALCITE_WALL = wall("calcite_wall", CALCITE);

    public static final DeferredBlock<Block> POLISHED_CALCITE = BLOCKS.registerSimpleBlock("polished_calcite",
            calcite());
    public static final DeferredBlock<SlabBlock> POLISHED_CALCITE_SLAB = slab("polished_calcite_slab", POLISHED_CALCITE);
    public static final DeferredBlock<StairsBlock> POLISHED_CALCITE_STAIRS = stairs("polished_calcite_stairs", POLISHED_CALCITE);
    public static final DeferredBlock<WallBlock> POLISHED_CALCITE_WALL = wall("polished_calcite_wall", POLISHED_CALCITE);

    public static final DeferredBlock<Block> POLISHED_CALCITE_BRICKS = BLOCKS.registerSimpleBlock("polished_calcite_bricks",
            calcite());
    public static final DeferredBlock<SlabBlock> POLISHED_CALCITE_BRICK_SLAB = slab("polished_calcite_brick_slab", POLISHED_CALCITE_BRICKS);
    public static final DeferredBlock<StairsBlock> POLISHED_CALCITE_BRICK_STAIRS = stairs("polished_calcite_brick_stairs", POLISHED_CALCITE_BRICKS);
    public static final DeferredBlock<WallBlock> POLISHED_CALCITE_BRICK_WALL = wall("polished_calcite_brick_wall", POLISHED_CALCITE_BRICKS);

    // Phase A: packed ice bricks (they do not slip: friction 0.6)
    public static final DeferredBlock<Block> PACKED_ICE_BRICKS = BLOCKS.registerSimpleBlock("packed_ice_bricks",
            Props.of().mapColor(MaterialColor.ICE).instrument(NoteBlockInstrument.CHIME)
                    .requiresCorrectToolForDrops().friction(0.6F).strength(0.5F).sound(ModSoundTypes.PACKED_ICE));
    public static final DeferredBlock<SlabBlock> PACKED_ICE_BRICK_SLAB = slab("packed_ice_brick_slab", PACKED_ICE_BRICKS);
    public static final DeferredBlock<StairsBlock> PACKED_ICE_BRICK_STAIRS = stairs("packed_ice_brick_stairs", PACKED_ICE_BRICKS);
    public static final DeferredBlock<WallBlock> PACKED_ICE_BRICK_WALL = wall("packed_ice_brick_wall", PACKED_ICE_BRICKS);
    public static final DeferredBlock<Block> CHISELED_PACKED_ICE = BLOCKS.register("chiseled_packed_ice",
            () -> new Block(AbstractBlock.Properties.copy(PACKED_ICE_BRICKS.get())));

    // Phase A: snow bricks (shovel required)
    public static final DeferredBlock<Block> SNOW_BRICKS = BLOCKS.registerSimpleBlock("snow_bricks",
            Props.of().mapColor(MaterialColor.SNOW).friction(0.6F).requiresCorrectToolForDrops()
                    .strength(0.6F).sound(SoundType.SNOW));
    public static final DeferredBlock<SlabBlock> SNOW_BRICK_SLAB = slab("snow_brick_slab", SNOW_BRICKS);
    public static final DeferredBlock<StairsBlock> SNOW_BRICK_STAIRS = stairs("snow_brick_stairs", SNOW_BRICKS);
    public static final DeferredBlock<WallBlock> SNOW_BRICK_WALL = wall("snow_brick_wall", SNOW_BRICKS);

    // Phase A: chiseled soulshale (Ancient City loot only, no tool required)
    public static final DeferredBlock<Block> CHISELED_SOULSHALE = BLOCKS.registerSimpleBlock("chiseled_soulshale",
            Props.of().mapColor(MaterialColor.WARPED_STEM).strength(2.0F, 6.0F).sound(ModSoundTypes.CHISELED_SOULSHALE));

    // Phase B: ice blocks
    public static final DeferredBlock<BrittleIceBlock> BRITTLE_ICE = BLOCKS.registerBlock("brittle_ice", BrittleIceBlock::new,
            Props.of().mapColor(MaterialColor.ICE).friction(0.98F).strength(0.5F).sound(ModSoundTypes.BRITTLE_ICE)
                    .noOcclusion().instrument(NoteBlockInstrument.CHIME)
                    .isValidSpawn((state, level, pos, type) -> type == EntityType.POLAR_BEAR)
                    .isRedstoneConductor((state, level, pos) -> false).pushReaction(PushReaction.DESTROY));
    public static final DeferredBlock<IceCrystalBlock> ICE_CRYSTAL = BLOCKS.registerBlock("ice_crystal", IceCrystalBlock::new,
            Props.of().mapColor(MaterialColor.ICE).sound(ModSoundTypes.ICE_CRYSTAL).instrument(NoteBlockInstrument.CHIME)
                    .strength(1.5F, 1.5F).lightLevel(state -> 4).pushReaction(PushReaction.DESTROY)
                    .isRedstoneConductor((state, level, pos) -> false).noOcclusion());
    public static final DeferredBlock<IcicleBlock> ICICLE = BLOCKS.register("icicle", () -> new IcicleBlock(Blocks.PACKED_ICE.defaultBlockState(),
            Props.of().mapColor(MaterialColor.ICE).forceSolidOn().instrument(NoteBlockInstrument.CHIME).noOcclusion()
                    .sound(ModSoundTypes.ICICLE).randomTicks().strength(0.5F, 0.5F).dynamicShape().pushReaction(PushReaction.DESTROY)
                    .isRedstoneConductor((state, level, pos) -> false)));

    private ModBlocks() {
    }

    private static DeferredBlock<SlabBlock> slab(String name, Supplier<? extends Block> base) {
        return BLOCKS.register(name, () -> new SlabBlock(AbstractBlock.Properties.copy(base.get())));
    }

    private static DeferredBlock<StairsBlock> stairs(String name, Supplier<? extends Block> base) {
        return BLOCKS.register(name, () -> new StairsBlock(base.get().defaultBlockState(), AbstractBlock.Properties.copy(base.get())));
    }

    private static DeferredBlock<WallBlock> wall(String name, Supplier<? extends Block> base) {
        return BLOCKS.register(name, () -> new WallBlock(AbstractBlock.Properties.copy(base.get())));
    }

    public static void register(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
    }
}
