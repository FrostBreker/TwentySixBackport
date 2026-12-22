package fr.frostbreker.twentysix.chaoscubed.init;

import fr.frostbreker.twentysix.TwentySixMod;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import fr.frostbreker.twentysix.chaoscubed.block.PotentSulfurBlock;
import fr.frostbreker.twentysix.chaoscubed.block.SulfurSpikeBlock;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.util.DeferredSoundType;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

/**
 * Blocks of Chaos Cubed. Properties follow Blocks of 26.4.1 (01 §1): derived blocks use a legacy copy of
 * their base block (walls are forceSolidOn), the stairs a full copy (registerSlab/Stair/Wall).
 */
public final class CCBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(TwentySixMod.MOD_ID);

    // Phase A: sulfur family
    public static final DeferredBlock<Block> SULFUR = BLOCKS.registerSimpleBlock("sulfur", stone(MapColor.COLOR_YELLOW, CCSoundTypes.SULFUR));
    public static final DeferredBlock<StairBlock> SULFUR_STAIRS = stairs("sulfur_stairs", SULFUR);
    public static final DeferredBlock<SlabBlock> SULFUR_SLAB = slab("sulfur_slab", SULFUR);
    public static final DeferredBlock<WallBlock> SULFUR_WALL = wall("sulfur_wall", SULFUR);
    public static final DeferredBlock<Block> POLISHED_SULFUR = copy("polished_sulfur", SULFUR);
    public static final DeferredBlock<StairBlock> POLISHED_SULFUR_STAIRS = stairs("polished_sulfur_stairs", POLISHED_SULFUR);
    public static final DeferredBlock<SlabBlock> POLISHED_SULFUR_SLAB = slab("polished_sulfur_slab", POLISHED_SULFUR);
    public static final DeferredBlock<WallBlock> POLISHED_SULFUR_WALL = wall("polished_sulfur_wall", POLISHED_SULFUR);
    public static final DeferredBlock<Block> SULFUR_BRICKS = copy("sulfur_bricks", SULFUR);
    public static final DeferredBlock<StairBlock> SULFUR_BRICK_STAIRS = stairs("sulfur_brick_stairs", SULFUR_BRICKS);
    public static final DeferredBlock<SlabBlock> SULFUR_BRICK_SLAB = slab("sulfur_brick_slab", SULFUR_BRICKS);
    public static final DeferredBlock<WallBlock> SULFUR_BRICK_WALL = wall("sulfur_brick_wall", SULFUR_BRICKS);
    public static final DeferredBlock<Block> CHISELED_SULFUR = copy("chiseled_sulfur", SULFUR);

    // Phase A: cinnabar family
    public static final DeferredBlock<Block> CINNABAR = BLOCKS.registerSimpleBlock("cinnabar", stone(MapColor.COLOR_RED, CCSoundTypes.CINNABAR));
    public static final DeferredBlock<StairBlock> CINNABAR_STAIRS = stairs("cinnabar_stairs", CINNABAR);
    public static final DeferredBlock<SlabBlock> CINNABAR_SLAB = slab("cinnabar_slab", CINNABAR);
    public static final DeferredBlock<WallBlock> CINNABAR_WALL = wall("cinnabar_wall", CINNABAR);
    public static final DeferredBlock<Block> POLISHED_CINNABAR = copy("polished_cinnabar", CINNABAR);
    public static final DeferredBlock<StairBlock> POLISHED_CINNABAR_STAIRS = stairs("polished_cinnabar_stairs", POLISHED_CINNABAR);
    public static final DeferredBlock<SlabBlock> POLISHED_CINNABAR_SLAB = slab("polished_cinnabar_slab", POLISHED_CINNABAR);
    public static final DeferredBlock<WallBlock> POLISHED_CINNABAR_WALL = wall("polished_cinnabar_wall", POLISHED_CINNABAR);
    public static final DeferredBlock<Block> CINNABAR_BRICKS = copy("cinnabar_bricks", CINNABAR);
    public static final DeferredBlock<StairBlock> CINNABAR_BRICK_STAIRS = stairs("cinnabar_brick_stairs", CINNABAR_BRICKS);
    public static final DeferredBlock<SlabBlock> CINNABAR_BRICK_SLAB = slab("cinnabar_brick_slab", CINNABAR_BRICKS);
    public static final DeferredBlock<WallBlock> CINNABAR_BRICK_WALL = wall("cinnabar_brick_wall", CINNABAR_BRICKS);
    public static final DeferredBlock<Block> CHISELED_CINNABAR = copy("chiseled_cinnabar", CINNABAR);

    // Phase B: sulfur spike (26.x PushReaction.POPPED does not exist in 1.21.1: DESTROY, like pointed dripstone)
    public static final DeferredBlock<SulfurSpikeBlock> SULFUR_SPIKE = BLOCKS.register("sulfur_spike", () -> new SulfurSpikeBlock(
            SULFUR.get().defaultBlockState(), BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_YELLOW).forceSolidOn()
            .instrument(NoteBlockInstrument.BASEDRUM).noOcclusion().sound(CCSoundTypes.SULFUR_SPIKE).randomTicks()
            .strength(1.5F, 3.0F).dynamicShape().offsetType(BlockBehaviour.OffsetType.XZ).pushReaction(PushReaction.DESTROY)
            .isRedstoneConductor((state, level, pos) -> false)));

    // Phase C: potent sulfur
    public static final DeferredBlock<PotentSulfurBlock> POTENT_SULFUR = BLOCKS.register("potent_sulfur", () -> new PotentSulfurBlock(
            BlockBehaviour.Properties.ofFullCopy(SULFUR.get()).sound(CCSoundTypes.POTENT_SULFUR).mapColor(MapColor.GOLD)));

    private CCBlocks() {
    }

    private static BlockBehaviour.Properties stone(MapColor color, DeferredSoundType sound) {
        return BlockBehaviour.Properties.of().mapColor(color).instrument(NoteBlockInstrument.BASEDRUM)
                .requiresCorrectToolForDrops().strength(1.5F, 6.0F).sound(sound);
    }

    private static DeferredBlock<Block> copy(String name, Supplier<? extends Block> base) {
        return BLOCKS.register(name, () -> new Block(BlockBehaviour.Properties.ofLegacyCopy(base.get())));
    }

    private static DeferredBlock<SlabBlock> slab(String name, Supplier<? extends Block> base) {
        return BLOCKS.register(name, () -> new SlabBlock(BlockBehaviour.Properties.ofLegacyCopy(base.get())));
    }

    private static DeferredBlock<StairBlock> stairs(String name, Supplier<? extends Block> base) {
        return BLOCKS.register(name, () -> new StairBlock(base.get().defaultBlockState(), BlockBehaviour.Properties.ofFullCopy(base.get())));
    }

    private static DeferredBlock<WallBlock> wall(String name, Supplier<? extends Block> base) {
        return BLOCKS.register(name, () -> new WallBlock(BlockBehaviour.Properties.ofLegacyCopy(base.get()).forceSolidOn()));
    }

    public static void register(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
    }
}
