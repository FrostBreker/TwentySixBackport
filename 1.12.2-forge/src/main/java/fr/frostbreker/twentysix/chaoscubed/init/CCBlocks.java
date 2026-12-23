package fr.frostbreker.twentysix.chaoscubed.init;

import fr.frostbreker.twentysix.TwentySixMod;
import fr.frostbreker.twentysix.chaoscubed.block.PotentSulfurBlock;
import fr.frostbreker.twentysix.chaoscubed.block.SulfurSpikeBlock;
import fr.frostbreker.twentysix.common.block.ModBlock;
import fr.frostbreker.twentysix.common.block.ModSlab;
import fr.frostbreker.twentysix.common.block.ModStairs;
import fr.frostbreker.twentysix.common.block.ModWall;
import fr.frostbreker.twentysix.common.compat.DeferredBlock;
import fr.frostbreker.twentysix.common.compat.DeferredRegister;
import fr.frostbreker.twentysix.common.compat.Props;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.EnumPushReaction;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;

import java.util.function.Supplier;

/**
 * Blocks of Chaos Cubed. Properties follow Blocks of 26.4.1 (01 §1): derived blocks use a legacy copy of
 * their base block (walls are forceSolidOn), the stairs a full copy (registerSlab/Stair/Wall).
 */
public final class CCBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(TwentySixMod.MOD_ID);

    // Phase A: sulfur family
    public static final DeferredBlock<Block> SULFUR = BLOCKS.registerSimpleBlock("sulfur", stone(MapColor.YELLOW, CCSoundTypes.SULFUR));
    public static final DeferredBlock<ModStairs> SULFUR_STAIRS = stairs("sulfur_stairs", SULFUR);
    public static final DeferredBlock<ModSlab> SULFUR_SLAB = slab("sulfur_slab", SULFUR);
    public static final DeferredBlock<ModWall> SULFUR_WALL = wall("sulfur_wall", SULFUR);
    public static final DeferredBlock<Block> POLISHED_SULFUR = copy("polished_sulfur", SULFUR);
    public static final DeferredBlock<ModStairs> POLISHED_SULFUR_STAIRS = stairs("polished_sulfur_stairs", POLISHED_SULFUR);
    public static final DeferredBlock<ModSlab> POLISHED_SULFUR_SLAB = slab("polished_sulfur_slab", POLISHED_SULFUR);
    public static final DeferredBlock<ModWall> POLISHED_SULFUR_WALL = wall("polished_sulfur_wall", POLISHED_SULFUR);
    public static final DeferredBlock<Block> SULFUR_BRICKS = copy("sulfur_bricks", SULFUR);
    public static final DeferredBlock<ModStairs> SULFUR_BRICK_STAIRS = stairs("sulfur_brick_stairs", SULFUR_BRICKS);
    public static final DeferredBlock<ModSlab> SULFUR_BRICK_SLAB = slab("sulfur_brick_slab", SULFUR_BRICKS);
    public static final DeferredBlock<ModWall> SULFUR_BRICK_WALL = wall("sulfur_brick_wall", SULFUR_BRICKS);
    public static final DeferredBlock<Block> CHISELED_SULFUR = copy("chiseled_sulfur", SULFUR);

    // Phase A: cinnabar family
    public static final DeferredBlock<Block> CINNABAR = BLOCKS.registerSimpleBlock("cinnabar", stone(MapColor.RED, CCSoundTypes.CINNABAR));
    public static final DeferredBlock<ModStairs> CINNABAR_STAIRS = stairs("cinnabar_stairs", CINNABAR);
    public static final DeferredBlock<ModSlab> CINNABAR_SLAB = slab("cinnabar_slab", CINNABAR);
    public static final DeferredBlock<ModWall> CINNABAR_WALL = wall("cinnabar_wall", CINNABAR);
    public static final DeferredBlock<Block> POLISHED_CINNABAR = copy("polished_cinnabar", CINNABAR);
    public static final DeferredBlock<ModStairs> POLISHED_CINNABAR_STAIRS = stairs("polished_cinnabar_stairs", POLISHED_CINNABAR);
    public static final DeferredBlock<ModSlab> POLISHED_CINNABAR_SLAB = slab("polished_cinnabar_slab", POLISHED_CINNABAR);
    public static final DeferredBlock<ModWall> POLISHED_CINNABAR_WALL = wall("polished_cinnabar_wall", POLISHED_CINNABAR);
    public static final DeferredBlock<Block> CINNABAR_BRICKS = copy("cinnabar_bricks", CINNABAR);
    public static final DeferredBlock<ModStairs> CINNABAR_BRICK_STAIRS = stairs("cinnabar_brick_stairs", CINNABAR_BRICKS);
    public static final DeferredBlock<ModSlab> CINNABAR_BRICK_SLAB = slab("cinnabar_brick_slab", CINNABAR_BRICKS);
    public static final DeferredBlock<ModWall> CINNABAR_BRICK_WALL = wall("cinnabar_brick_wall", CINNABAR_BRICKS);
    public static final DeferredBlock<Block> CHISELED_CINNABAR = copy("chiseled_cinnabar", CINNABAR);

    // Phase B: sulfur spike (26.x EnumPushReaction.POPPED does not exist in 1.21.1: DESTROY, like pointed dripstone)
    public static final DeferredBlock<SulfurSpikeBlock> SULFUR_SPIKE = BLOCKS.register("sulfur_spike", () -> new SulfurSpikeBlock(
            SULFUR.get().getDefaultState(), Props.of(Material.CORAL).mapColor(MapColor.YELLOW).noOcclusion().sound(CCSoundTypes.SULFUR_SPIKE).randomTicks()
            .strength(1.5F, 3.0F).offset().pushReaction(EnumPushReaction.DESTROY)));

    // Phase C: potent sulfur
    public static final DeferredBlock<PotentSulfurBlock> POTENT_SULFUR = BLOCKS.register("potent_sulfur", () -> new PotentSulfurBlock(
            Props.of(Material.ROCK).mapColor(MapColor.GOLD).strength(1.5F, 6.0F).sound(CCSoundTypes.POTENT_SULFUR)));

    private CCBlocks() {
    }

    private static Props stone(MapColor color, SoundType sound) {
        return Props.of(Material.ROCK).mapColor(color).strength(1.5F, 6.0F).sound(sound);
    }

    private static DeferredBlock<Block> copy(String name, Supplier<? extends Block> base) {
        return BLOCKS.register(name, () -> new ModBlock(Props.copy(base.get())));
    }

    private static DeferredBlock<ModSlab> slab(String name, Supplier<? extends Block> base) {
        return BLOCKS.register(name, () -> new ModSlab(base.get()));
    }

    private static DeferredBlock<ModStairs> stairs(String name, Supplier<? extends Block> base) {
        return BLOCKS.register(name, () -> new ModStairs(base.get().getDefaultState()));
    }

    private static DeferredBlock<ModWall> wall(String name, Supplier<? extends Block> base) {
        return BLOCKS.register(name, () -> new ModWall(base.get()));
    }

    public static void register() {
        BLOCKS.register();
    }
}
