package fr.frostbreker.twentysix.wildernessbound.init;

import fr.frostbreker.twentysix.TwentySixMod;
import net.minecraft.util.registry.Registry;
import net.minecraft.util.SoundEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import fr.frostbreker.twentysix.common.compat.DeferredHolder;
import fr.frostbreker.twentysix.common.compat.DeferredRegister;

/**
 * Sound events of Wilderness Bound (26.3, 01 §8). The 1.21.5 leaf litter sounds are not ported.
 */
public final class WBSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.SOUND_EVENTS, TwentySixMod.MOD_ID);

    public static final DeferredHolder<SoundEvent, SoundEvent> BLOCK_POPLAR_LEAVES_AMBIENT = register("block.poplar_leaves.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> BLOCK_POPLAR_LEAVES_BREAK = register("block.poplar_leaves.break");
    public static final DeferredHolder<SoundEvent, SoundEvent> BLOCK_POPLAR_LEAVES_FALL = register("block.poplar_leaves.fall");
    public static final DeferredHolder<SoundEvent, SoundEvent> BLOCK_POPLAR_LEAVES_HIT = register("block.poplar_leaves.hit");
    public static final DeferredHolder<SoundEvent, SoundEvent> BLOCK_POPLAR_LEAVES_PLACE = register("block.poplar_leaves.place");
    public static final DeferredHolder<SoundEvent, SoundEvent> BLOCK_POPLAR_LEAVES_STEP = register("block.poplar_leaves.step");
    public static final DeferredHolder<SoundEvent, SoundEvent> BLOCK_RED_SHRUB_BREAK = register("block.red_shrub.break");
    public static final DeferredHolder<SoundEvent, SoundEvent> BLOCK_RED_SHRUB_PLACE = register("block.red_shrub.place");
    public static final DeferredHolder<SoundEvent, SoundEvent> BLOCK_SHELF_MUSHROOM_BOUNCE = register("block.shelf_mushroom.bounce");
    public static final DeferredHolder<SoundEvent, SoundEvent> BLOCK_SHELF_MUSHROOM_BREAK = register("block.shelf_mushroom.break");
    public static final DeferredHolder<SoundEvent, SoundEvent> BLOCK_SHELF_MUSHROOM_FALL = register("block.shelf_mushroom.fall");
    public static final DeferredHolder<SoundEvent, SoundEvent> BLOCK_SHELF_MUSHROOM_PLACE = register("block.shelf_mushroom.place");
    public static final DeferredHolder<SoundEvent, SoundEvent> BLOCK_SHELF_MUSHROOM_STEP = register("block.shelf_mushroom.step");
    public static final DeferredHolder<SoundEvent, SoundEvent> BLOCK_STRAW_BED_BREAK = register("block.straw_bed.break");
    public static final DeferredHolder<SoundEvent, SoundEvent> BLOCK_STRAW_BED_BREAK_LEAVE = register("block.straw_bed.break_leave");
    public static final DeferredHolder<SoundEvent, SoundEvent> BLOCK_STRAW_BED_FALL = register("block.straw_bed.fall");
    public static final DeferredHolder<SoundEvent, SoundEvent> BLOCK_STRAW_BED_HIT = register("block.straw_bed.hit");
    public static final DeferredHolder<SoundEvent, SoundEvent> BLOCK_STRAW_BED_PLACE = register("block.straw_bed.place");
    public static final DeferredHolder<SoundEvent, SoundEvent> BLOCK_STRAW_BED_STEP = register("block.straw_bed.step");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_CUSHION_BREAK = register("entity.cushion.break");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_CUSHION_GET_UP = register("entity.cushion.get_up");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_CUSHION_PLACE = register("entity.cushion.place");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_CUSHION_SIT = register("entity.cushion.sit");

    private WBSounds() {
    }

    static DeferredHolder<SoundEvent, SoundEvent> register(String name) {
        return SOUNDS.register(name, () -> new SoundEvent(TwentySixMod.id(name)));
    }

    public static void register(IEventBus modEventBus) {
        SOUNDS.register(modEventBus);
    }
}
