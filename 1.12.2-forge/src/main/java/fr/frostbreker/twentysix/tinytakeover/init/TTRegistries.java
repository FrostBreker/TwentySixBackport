package fr.frostbreker.twentysix.tinytakeover.init;

import fr.frostbreker.twentysix.TwentySixMod;
import fr.frostbreker.twentysix.common.block.PlantBlock;
import fr.frostbreker.twentysix.common.block.PottedPlantBlock;
import fr.frostbreker.twentysix.common.compat.DeferredBlock;
import fr.frostbreker.twentysix.common.compat.DeferredItem;
import fr.frostbreker.twentysix.common.compat.DeferredRegister;
import fr.frostbreker.twentysix.common.compat.ParticleType;
import fr.frostbreker.twentysix.common.compat.Props;
import fr.frostbreker.twentysix.common.compat.Tag;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.item.Item;
import net.minecraft.util.math.AxisAlignedBB;

/** Blocks, items, particles and tags of Tiny Takeover. */
public final class TTRegistries {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(TwentySixMod.MOD_ID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(TwentySixMod.MOD_ID);
    public static final DeferredBlock<PlantBlock> GOLDEN_DANDELION = BLOCKS.register("golden_dandelion", () -> new PlantBlock(
            Props.of(Material.PLANTS).noCollission().instabreak().sound(SoundType.PLANT).offset(),
            new AxisAlignedBB(0.3125D, 0.0D, 0.3125D, 0.6875D, 0.625D, 0.6875D)));
    public static final DeferredBlock<PottedPlantBlock> POTTED_GOLDEN_DANDELION = BLOCKS.register("potted_golden_dandelion",
            () -> new PottedPlantBlock(GOLDEN_DANDELION));
    public static final DeferredItem<Item> GOLDEN_DANDELION_ITEM = ITEMS.registerSimpleBlockItem(GOLDEN_DANDELION);
    public static final ParticleType PAUSE_MOB_GROWTH = ParticleType.create("pause_mob_growth");
    public static final ParticleType RESET_MOB_GROWTH = ParticleType.create("reset_mob_growth");
    public static final Tag<Entity> CANNOT_BE_AGE_LOCKED = Tag.entity("cannot_be_age_locked");
    public static final Tag<Block> TRUMPET_UNAFFECTED = Tag.block("trumpet_unaffected");
    public static final Tag<Block> TRUMPET_EXPOSED = Tag.block("trumpet_exposed");
    public static final Tag<Block> TRUMPET_WEATHERED = Tag.block("trumpet_weathered");
    public static final Tag<Block> TRUMPET_OXIDIZED = Tag.block("trumpet_oxidized");

    private TTRegistries() {
    }

    public static void register() {
        BLOCKS.register();
        ITEMS.register();
        TTSounds.register();
    }
}
