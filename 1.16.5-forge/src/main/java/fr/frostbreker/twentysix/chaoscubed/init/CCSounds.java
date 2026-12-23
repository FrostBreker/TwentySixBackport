package fr.frostbreker.twentysix.chaoscubed.init;

import fr.frostbreker.twentysix.TwentySixMod;
import net.minecraft.util.registry.Registry;
import net.minecraft.util.SoundEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import fr.frostbreker.twentysix.common.compat.DeferredHolder;
import fr.frostbreker.twentysix.common.compat.DeferredRegister;

/**
 * Sound events of Chaos Cubed (26.2, 01 §10).
 */
public final class CCSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.SOUND_EVENTS, TwentySixMod.MOD_ID);

    public static final DeferredHolder<SoundEvent, SoundEvent> BLOCK_SULFUR_BREAK = register("block.sulfur.break");
    public static final DeferredHolder<SoundEvent, SoundEvent> BLOCK_SULFUR_FALL = register("block.sulfur.fall");
    public static final DeferredHolder<SoundEvent, SoundEvent> BLOCK_SULFUR_HIT = register("block.sulfur.hit");
    public static final DeferredHolder<SoundEvent, SoundEvent> BLOCK_SULFUR_PLACE = register("block.sulfur.place");
    public static final DeferredHolder<SoundEvent, SoundEvent> BLOCK_SULFUR_STEP = register("block.sulfur.step");
    public static final DeferredHolder<SoundEvent, SoundEvent> BLOCK_CINNABAR_BREAK = register("block.cinnabar.break");
    public static final DeferredHolder<SoundEvent, SoundEvent> BLOCK_CINNABAR_FALL = register("block.cinnabar.fall");
    public static final DeferredHolder<SoundEvent, SoundEvent> BLOCK_CINNABAR_HIT = register("block.cinnabar.hit");
    public static final DeferredHolder<SoundEvent, SoundEvent> BLOCK_CINNABAR_PLACE = register("block.cinnabar.place");
    public static final DeferredHolder<SoundEvent, SoundEvent> BLOCK_CINNABAR_STEP = register("block.cinnabar.step");
    public static final DeferredHolder<SoundEvent, SoundEvent> BLOCK_POTENT_SULFUR_BREAK = register("block.potent_sulfur.break");
    public static final DeferredHolder<SoundEvent, SoundEvent> BLOCK_POTENT_SULFUR_FALL = register("block.potent_sulfur.fall");
    public static final DeferredHolder<SoundEvent, SoundEvent> BLOCK_POTENT_SULFUR_HIT = register("block.potent_sulfur.hit");
    public static final DeferredHolder<SoundEvent, SoundEvent> BLOCK_POTENT_SULFUR_PLACE = register("block.potent_sulfur.place");
    public static final DeferredHolder<SoundEvent, SoundEvent> BLOCK_POTENT_SULFUR_STEP = register("block.potent_sulfur.step");
    public static final DeferredHolder<SoundEvent, SoundEvent> BLOCK_POTENT_SULFUR_NOXIOUS_GAS = register("block.potent_sulfur.noxious_gas");
    public static final DeferredHolder<SoundEvent, SoundEvent> BLOCK_POTENT_SULFUR_GEYSER_ERUPTION = register("block.potent_sulfur.geyser_eruption");
    public static final DeferredHolder<SoundEvent, SoundEvent> BLOCK_POTENT_SULFUR_GEYSER_ERUPTION_ACTIVE = register("block.potent_sulfur.geyser_eruption_active");
    public static final DeferredHolder<SoundEvent, SoundEvent> BLOCK_POTENT_SULFUR_GEYSER_CONTINUOUS_ERUPTION = register("block.potent_sulfur.geyser_continuous_eruption");
    public static final DeferredHolder<SoundEvent, SoundEvent> BLOCK_POTENT_SULFUR_GEYSER_CONTINUOUS_ERUPTION_ACTIVE = register("block.potent_sulfur.geyser_continuous_eruption_active");
    public static final DeferredHolder<SoundEvent, SoundEvent> BLOCK_SULFUR_SPIKE_BREAK = register("block.sulfur_spike.break");
    public static final DeferredHolder<SoundEvent, SoundEvent> BLOCK_SULFUR_SPIKE_FALL = register("block.sulfur_spike.fall");
    public static final DeferredHolder<SoundEvent, SoundEvent> BLOCK_SULFUR_SPIKE_HIT = register("block.sulfur_spike.hit");
    public static final DeferredHolder<SoundEvent, SoundEvent> BLOCK_SULFUR_SPIKE_LAND = register("block.sulfur_spike.land");
    public static final DeferredHolder<SoundEvent, SoundEvent> BLOCK_SULFUR_SPIKE_PLACE = register("block.sulfur_spike.place");
    public static final DeferredHolder<SoundEvent, SoundEvent> BLOCK_SULFUR_SPIKE_STEP = register("block.sulfur_spike.step");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_SMALL_SULFUR_CUBE_DEATH = register("entity.small_sulfur_cube.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_SMALL_SULFUR_CUBE_EAT = register("entity.small_sulfur_cube.eat");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_SMALL_SULFUR_CUBE_HURT = register("entity.small_sulfur_cube.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_SMALL_SULFUR_CUBE_JUMP = register("entity.small_sulfur_cube.jump");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_SMALL_SULFUR_CUBE_SQUISH = register("entity.small_sulfur_cube.squish");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_SULFUR_CUBE_ABSORB = register("entity.sulfur_cube.absorb");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_SULFUR_CUBE_BOUNCE = register("entity.sulfur_cube.bounce");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_SULFUR_CUBE_DEATH = register("entity.sulfur_cube.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_SULFUR_CUBE_EJECT = register("entity.sulfur_cube.eject");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_SULFUR_CUBE_HURT = register("entity.sulfur_cube.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_SULFUR_CUBE_JUMP = register("entity.sulfur_cube.jump");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_SULFUR_CUBE_SQUISH = register("entity.sulfur_cube.squish");
    public static final DeferredHolder<SoundEvent, SoundEvent> MUSIC_OVERWORLD_SULFUR_CAVES = register("music.overworld.sulfur_caves");
    public static final DeferredHolder<SoundEvent, SoundEvent> MUSIC_DISC_BOUNCE = register("music_disc.bounce");
    public static final DeferredHolder<SoundEvent, SoundEvent> ITEM_BUCKET_FILL_SULFUR_CUBE = register("item.bucket.fill_sulfur_cube");
    public static final DeferredHolder<SoundEvent, SoundEvent> ITEM_BUCKET_EMPTY_SULFUR_CUBE = register("item.bucket.empty_sulfur_cube");

    /** entity.sulfur_cube.<archetype>.{hit,push}, by archetype name. */
    public static final java.util.Map<String, DeferredHolder<SoundEvent, SoundEvent>> ARCHETYPE_SOUNDS = new java.util.HashMap<>();

    static {
        for (String a : new String[]{"bouncy", "explosive", "fast_flat", "fast_sliding", "high_resistance", "hot", "light", "regular",
                "slow_bouncy", "slow_flat", "slow_sliding", "sticky"}) {
            ARCHETYPE_SOUNDS.put(a + ".hit", register("entity.sulfur_cube." + a + ".hit"));
            ARCHETYPE_SOUNDS.put(a + ".push", register("entity.sulfur_cube." + a + ".push"));
        }
    }

    private CCSounds() {
    }

    static DeferredHolder<SoundEvent, SoundEvent> register(String name) {
        return SOUNDS.register(name, () -> new SoundEvent(TwentySixMod.id(name)));
    }

    public static void register(IEventBus modEventBus) {
        SOUNDS.register(modEventBus);
    }
}
